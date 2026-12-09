package org.wpy.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.wpy.constant.OrderStatusEnum;
import org.wpy.dto.OrderCreateDTO;
import org.wpy.dto.OrderItemDTO;
import org.wpy.entity.*;
import org.wpy.exception.BusinessException;
import org.wpy.mapper.*;
import org.wpy.service.OrderService;
import org.wpy.util.SecurityUtils;
import org.wpy.vo.OrderItemVO;
import org.wpy.vo.OrderVO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private static final Integer STATUS_ON_SALE = 1;
    private static final DateTimeFormatter ORDER_NO_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final ProductSkuMapper skuMapper;
    private final ProductSpuMapper spuMapper;
    private final CartMapper cartMapper;
    private final AddressMapper addressMapper;
    private final AfterSaleMapper afterSaleMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<OrderVO> create(OrderCreateDTO dto) {
        Long userId = SecurityUtils.currentUserId();
        List<OrderItemDTO> lines = resolveLines(dto);
        if (lines.isEmpty()) {
            throw BusinessException.badRequest("请选择要购买的商品");
        }
        Receiver receiver = resolveReceiver(dto, userId);

        // 1. 校验商品与库存，并按商家分组（跨店自动拆单）
        Map<Long, ProductSpu> spuCache = new HashMap<>();
        Map<Long, List<BuyLine>> byMerchant = new LinkedHashMap<>();

        for (OrderItemDTO line : lines) {
            ProductSku sku = skuMapper.selectById(line.getSkuId());
            if (sku == null) {
                throw BusinessException.badRequest("商品规格不存在或已删除");
            }
            ProductSpu spu = spuCache.computeIfAbsent(sku.getSpuId(), spuMapper::selectById);
            if (spu == null || !STATUS_ON_SALE.equals(spu.getStatus())) {
                throw BusinessException.badRequest("商品已下架，无法下单");
            }
            if (line.getCount() == null || line.getCount() <= 0) {
                throw BusinessException.badRequest("购买数量必须大于 0");
            }

            // 2. 扣库存：SQL 条件更新（stock >= count），返回 0 说明库存不足，事务内自动回滚
            int affected = skuMapper.deductStock(sku.getId(), line.getCount());
            if (affected == 0) {
                throw BusinessException.badRequest("商品「" + spu.getName() + "」库存不足");
            }

            byMerchant.computeIfAbsent(spu.getMerchantId(), k -> new ArrayList<>())
                    .add(new BuyLine(spu, sku, line.getCount()));
        }

        // 3. 每个商家生成一个订单
        List<OrderVO> created = new ArrayList<>();
        for (Map.Entry<Long, List<BuyLine>> entry : byMerchant.entrySet()) {
            List<BuyLine> merchantLines = entry.getValue();
            BigDecimal total = merchantLines.stream()
                    .map(l -> l.sku.getPrice().multiply(BigDecimal.valueOf(l.count)))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            Order order = new Order();
            order.setOrderNo(generateOrderNo());
            order.setUserId(userId);
            order.setTotalAmount(total);
            order.setReceiverName(receiver.name());
            order.setReceiverPhone(receiver.phone());
            order.setReceiverAddress(receiver.address());
            order.setStatus(OrderStatusEnum.PAY_WAIT.getCode());
            order.setIsDeleted(0);
            orderMapper.insert(order);

            for (BuyLine line : merchantLines) {
                OrderItem item = new OrderItem();
                item.setOrderId(order.getId());
                item.setOrderNo(order.getOrderNo());
                item.setMerchantId(entry.getKey());
                item.setSpuId(line.spu.getId());
                item.setSkuId(line.sku.getId());
                // 下单快照，后续商品改价改规格不影响历史订单
                item.setSkuSpecName(line.sku.getSpecName());
                item.setSkuPrice(line.sku.getPrice());
                item.setCount(line.count);
                item.setIsDeleted(0);
                orderItemMapper.insert(item);
            }

            created.add(buildVO(order));
        }

        // 4. 清理已下单的购物车行（立即购买的 SKU 若不在购物车则无影响）
        List<Long> usedSkuIds = lines.stream().map(OrderItemDTO::getSkuId).distinct().toList();
        cartMapper.delete(Wrappers.<Cart>lambdaQuery()
                .eq(Cart::getUserId, userId)
                .in(Cart::getSkuId, usedSkuIds));

        log.info("顾客 {} 下单成功，共 {} 个订单", userId, created.size());
        return created;
    }

    @Override
    public IPage<Order> pageByUser(int page, int size, String status) {
        return orderMapper.selectPageByUser(new Page<>(page, size), SecurityUtils.currentUserId(), trimToNull(status));
    }

    @Override
    public OrderVO detailForUser(Long orderId) {
        return buildVO(requireUserOrder(orderId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void pay(Long orderId) {
        Order order = requireUserOrder(orderId);
        transit(order, OrderStatusEnum.PAID);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long orderId) {
        Order order = requireUserOrder(orderId);
        Long pendingAfterSale = afterSaleMapper.countPendingByOrder(orderId);
        if (pendingAfterSale != null && pendingAfterSale > 0) {
            throw BusinessException.badRequest("该订单有待处理的售后申请，请先撤销售后再取消订单");
        }
        OrderStatusEnum from = OrderStatusEnum.of(order.getStatus());
        if (from == null || !from.canTransferTo(OrderStatusEnum.CANCEL)) {
            throw BusinessException.badRequest("当前订单状态不允许取消");
        }
        // 回滚库存
        for (OrderItem item : orderItemMapper.selectByOrderId(orderId)) {
            skuMapper.restoreStock(item.getSkuId(), item.getCount());
        }
        transit(order, OrderStatusEnum.CANCEL);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirm(Long orderId) {
        Order order = requireUserOrder(orderId);
        transit(order, OrderStatusEnum.FINISHED);
    }

    @Override
    public IPage<Order> pageByMerchant(int page, int size, String status) {
        return orderMapper.selectPageByMerchant(new Page<>(page, size),
                SecurityUtils.currentMerchantId(), trimToNull(status));
    }

    @Override
    public OrderVO detailForMerchant(Long orderId) {
        return buildVO(requireMerchantOrder(orderId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void ship(Long orderId) {
        Order order = requireMerchantOrder(orderId);
        transit(order, OrderStatusEnum.SHIPPED);
    }

    @Override
    public IPage<Order> pageAll(int page, int size, String status, String orderNo) {
        return orderMapper.selectPageAll(new Page<>(page, size), trimToNull(status), trimToNull(orderNo));
    }

    @Override
    public OrderVO detailForAdmin(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw BusinessException.badRequest("订单不存在");
        }
        return buildVO(order);
    }

    // ================= 内部方法 =================

    /**
     * 收货信息解析：优先用地址簿（校验归属），否则用请求里手填的三项并校验非空
     */
    private Receiver resolveReceiver(OrderCreateDTO dto, Long userId) {
        if (dto.getAddressId() != null) {
            Address address = addressMapper.selectById(dto.getAddressId());
            if (address == null) {
                throw BusinessException.badRequest("收货地址不存在或已删除");
            }
            if (!Objects.equals(address.getUserId(), userId)) {
                throw BusinessException.forbidden("无权使用他人的收货地址");
            }
            return new Receiver(address.getReceiverName(), address.getReceiverPhone(), address.fullAddress());
        }
        if (isBlank(dto.getReceiverName()) || isBlank(dto.getReceiverPhone()) || isBlank(dto.getReceiverAddress())) {
            throw BusinessException.badRequest("请选择收货地址，或填写收货人、电话与详细地址");
        }
        return new Receiver(dto.getReceiverName().trim(), dto.getReceiverPhone().trim(),
                dto.getReceiverAddress().trim());
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    /** 收货信息三件套 */
    private record Receiver(String name, String phone, String address) {
    }

    /** 把两种入参统一成「sku + 数量」行 */
    private List<OrderItemDTO> resolveLines(OrderCreateDTO dto) {
        if (dto.getItems() != null && !dto.getItems().isEmpty()) {
            return dto.getItems();
        }
        if (dto.getCartIds() == null || dto.getCartIds().isEmpty()) {
            throw BusinessException.badRequest("请选择购物车商品或购买规格");
        }
        Long userId = SecurityUtils.currentUserId();
        List<OrderItemDTO> lines = new ArrayList<>();
        for (Long cartId : dto.getCartIds()) {
            Cart cart = cartMapper.selectById(cartId);
            if (cart == null) {
                throw BusinessException.badRequest("购物车商品不存在或已被删除");
            }
            if (!Objects.equals(cart.getUserId(), userId)) {
                throw BusinessException.forbidden("无权结算他人的购物车");
            }
            OrderItemDTO line = new OrderItemDTO();
            line.setSkuId(cart.getSkuId());
            line.setCount(cart.getCount());
            lines.add(line);
        }
        return lines;
    }

    private Order requireUserOrder(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw BusinessException.badRequest("订单不存在");
        }
        if (!Objects.equals(order.getUserId(), SecurityUtils.currentUserId())) {
            throw BusinessException.forbidden("无权操作该订单");
        }
        return order;
    }

    private Order requireMerchantOrder(Long orderId) {
        Long merchantId = SecurityUtils.currentMerchantId();
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw BusinessException.badRequest("订单不存在");
        }
        Long count = orderItemMapper.countByOrderAndMerchant(orderId, merchantId);
        if (count == null || count == 0) {
            throw BusinessException.forbidden("该订单不包含本店商品");
        }
        return order;
    }

    /** 状态机流转：非法流转直接拒绝，并写入对应时间戳 */
    private void transit(Order order, OrderStatusEnum target) {
        OrderStatusEnum from = OrderStatusEnum.of(order.getStatus());
        if (from == null) {
            throw BusinessException.badRequest("订单状态异常");
        }
        if (!from.canTransferTo(target)) {
            throw BusinessException.badRequest("订单状态不允许从「" + from.getDesc() + "」变更为「" + target.getDesc() + "」");
        }
        LocalDateTime now = LocalDateTime.now();
        order.setStatus(target.getCode());
        switch (target) {
            case PAID -> order.setPayTime(now);
            case SHIPPED -> order.setShipTime(now);
            case FINISHED -> order.setFinishTime(now);
            case CANCEL -> order.setCancelTime(now);
            default -> {
            }
        }
        orderMapper.updateById(order);
    }

    private String generateOrderNo() {
        return "FL" + LocalDateTime.now().format(ORDER_NO_FORMATTER)
                + String.format("%06d", ThreadLocalRandom.current().nextInt(1_000_000));
    }

    private OrderVO buildVO(Order order) {
        OrderVO vo = new OrderVO();
        vo.setId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setStatus(order.getStatus());
        OrderStatusEnum statusEnum = OrderStatusEnum.of(order.getStatus());
        vo.setStatusDesc(statusEnum == null ? order.getStatus() : statusEnum.getDesc());
        vo.setTotalAmount(order.getTotalAmount());
        vo.setReceiverName(order.getReceiverName());
        vo.setReceiverPhone(order.getReceiverPhone());
        vo.setReceiverAddress(order.getReceiverAddress());
        vo.setCreateTime(order.getCreateTime());
        vo.setPayTime(order.getPayTime());
        vo.setShipTime(order.getShipTime());
        vo.setFinishTime(order.getFinishTime());
        vo.setCancelTime(order.getCancelTime());

        List<OrderItemVO> items = orderItemMapper.selectDetailByOrderId(order.getId());
        for (OrderItemVO item : items) {
            item.setSubtotal(item.getPrice().multiply(BigDecimal.valueOf(item.getCount())));
        }
        vo.setItems(items);
        return vo;
    }

    private String trimToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    /** 下单过程中的临时行对象 */
    private static class BuyLine {
        private final ProductSpu spu;
        private final ProductSku sku;
        private final Integer count;

        private BuyLine(ProductSpu spu, ProductSku sku, Integer count) {
            this.spu = spu;
            this.sku = sku;
            this.count = count;
        }
    }
}
