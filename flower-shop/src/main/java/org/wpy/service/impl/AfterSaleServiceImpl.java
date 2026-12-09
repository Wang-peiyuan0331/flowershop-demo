package org.wpy.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.wpy.constant.OrderStatusEnum;
import org.wpy.dto.AfterSaleDTO;
import org.wpy.entity.AfterSale;
import org.wpy.entity.Order;
import org.wpy.entity.OrderItem;
import org.wpy.exception.BusinessException;
import org.wpy.mapper.AfterSaleMapper;
import org.wpy.mapper.OrderItemMapper;
import org.wpy.mapper.OrderMapper;
import org.wpy.service.AfterSaleService;
import org.wpy.util.SecurityUtils;
import org.wpy.vo.AfterSaleVO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AfterSaleServiceImpl implements AfterSaleService {

    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_CANCELLED = "CANCELLED";
    private static final String TYPE_REFUND_ONLY = "REFUND_ONLY";
    private static final String TYPE_RETURN_REFUND = "RETURN_REFUND";
    private static final Set<String> ELIGIBLE_ORDER_STATUS = Set.of(
            OrderStatusEnum.PAID.getCode(),
            OrderStatusEnum.SHIPPED.getCode(),
            OrderStatusEnum.FINISHED.getCode()
    );
    private static final Map<String, String> TYPE_DESC = Map.of(
            TYPE_REFUND_ONLY, "仅退款",
            TYPE_RETURN_REFUND, "退货退款"
    );
    private static final Map<String, String> STATUS_DESC = Map.of(
            STATUS_PENDING, "待商家处理",
            "APPROVED", "商家已同意",
            "REJECTED", "商家已驳回",
            STATUS_CANCELLED, "已撤销",
            "COMPLETED", "已退款"
    );

    private final AfterSaleMapper afterSaleMapper;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AfterSaleVO create(AfterSaleDTO dto) {
        Long userId = SecurityUtils.currentUserId();

        Order order = orderMapper.selectById(dto.getOrderId());
        if (order == null) {
            throw BusinessException.badRequest("订单不存在");
        }
        if (!Objects.equals(order.getUserId(), userId)) {
            throw BusinessException.forbidden("无权为他人订单申请售后");
        }
        if (!ELIGIBLE_ORDER_STATUS.contains(order.getStatus())) {
            throw BusinessException.badRequest("当前订单状态不支持申请售后（待支付请直接取消，已取消订单不可申请）");
        }
        Long pending = afterSaleMapper.countPendingByOrder(order.getId());
        if (pending != null && pending > 0) {
            throw BusinessException.badRequest("该订单已有待处理的售后申请，请等待商家处理");
        }

        String type = dto.getType().trim().toUpperCase(Locale.ROOT);
        if (!TYPE_DESC.containsKey(type)) {
            throw BusinessException.badRequest("售后类型不正确");
        }

        BigDecimal amount = dto.getRefundAmount();
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw BusinessException.badRequest("退款金额必须大于 0");
        }
        if (amount.compareTo(order.getTotalAmount()) > 0) {
            throw BusinessException.badRequest("退款金额不能超过订单金额");
        }
        amount = amount.setScale(2, java.math.RoundingMode.HALF_UP);

        List<OrderItem> items = orderItemMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<OrderItem>()
                        .eq(OrderItem::getOrderId, order.getId())
                        .orderByAsc(OrderItem::getId));
        if (items.isEmpty()) {
            throw BusinessException.badRequest("订单没有商品明细，无法申请售后");
        }

        AfterSale payload = new AfterSale();
        payload.setAfterSaleNo(generateNo());
        payload.setOrderId(order.getId());
        payload.setOrderNo(order.getOrderNo());
        payload.setUserId(userId);
        payload.setMerchantId(items.get(0).getMerchantId());
        payload.setType(type);
        payload.setReason(dto.getReason().trim());
        payload.setDescription(trimToNull(dto.getDescription()));
        payload.setImages(trimToNull(dto.getImages()));
        payload.setRefundAmount(amount);
        payload.setStatus(STATUS_PENDING);
        payload.setIsDeleted(0);
        afterSaleMapper.insert(payload);

        log.info("顾客 {} 对订单 {} 提交售后申请 {}，类型 {}，金额 {}",
                userId, order.getId(), payload.getAfterSaleNo(), type, amount);
        return toVO(payload.getId());
    }

    @Override
    public IPage<AfterSaleVO> pageMine(int page, int size) {
        IPage<AfterSaleVO> result = afterSaleMapper.selectPageByUser(new Page<>(page, size),
                SecurityUtils.currentUserId());
        result.getRecords().forEach(this::fillDerived);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelMine(Long id) {
        AfterSale record = afterSaleMapper.selectById(id);
        if (record == null) {
            throw BusinessException.badRequest("售后申请不存在");
        }
        if (!Objects.equals(record.getUserId(), SecurityUtils.currentUserId())) {
            throw BusinessException.forbidden("无权撤销他人的售后申请");
        }
        if (!STATUS_PENDING.equals(record.getStatus())) {
            throw BusinessException.badRequest("只有待处理的申请可以撤销");
        }
        record.setStatus(STATUS_CANCELLED);
        record.setHandleRemark("顾客主动撤销申请");
        record.setHandleTime(LocalDateTime.now());
        afterSaleMapper.updateById(record);
    }

    @Override
    public IPage<AfterSaleVO> pageByMerchant(int page, int size, String status) {
        String statusFilter = trimToNull(status);
        IPage<AfterSaleVO> result = afterSaleMapper.selectPageByMerchant(new Page<>(page, size),
                SecurityUtils.currentMerchantId(), statusFilter);
        result.getRecords().forEach(this::fillDerived);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(Long id, String remark) {
        AfterSale record = requireMerchantRecord(id);
        if (!STATUS_PENDING.equals(record.getStatus())) {
            throw BusinessException.badRequest("只有待处理的售后申请可以同意");
        }
        record.setStatus("APPROVED");
        record.setHandleRemark(defaultRemark(remark, "商家已同意售后申请，退款将在售后流程完成后原路退回"));
        record.setHandleTime(LocalDateTime.now());
        afterSaleMapper.updateById(record);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reject(Long id, String remark) {
        AfterSale record = requireMerchantRecord(id);
        if (!STATUS_PENDING.equals(record.getStatus())) {
            throw BusinessException.badRequest("只有待处理的售后申请可以驳回");
        }
        String text = trimToNull(remark);
        if (text == null) {
            throw BusinessException.badRequest("驳回时请填写驳回原因，顾客会看到这条说明");
        }
        record.setStatus("REJECTED");
        record.setHandleRemark(text);
        record.setHandleTime(LocalDateTime.now());
        afterSaleMapper.updateById(record);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeRefund(Long id, String remark) {
        AfterSale record = requireMerchantRecord(id);
        if (!"APPROVED".equals(record.getStatus())) {
            throw BusinessException.badRequest("只有已同意的售后申请可以完成退款");
        }
        record.setStatus("COMPLETED");
        record.setHandleRemark(defaultRemark(remark, "退款已完成，款项原路退回（模拟），请注意查收"));
        record.setHandleTime(LocalDateTime.now());
        afterSaleMapper.updateById(record);
    }

    // ================= 内部方法 =================

    private AfterSale requireMerchantRecord(Long id) {
        AfterSale record = afterSaleMapper.selectById(id);
        if (record == null) {
            throw BusinessException.badRequest("售后申请不存在");
        }
        if (!Objects.equals(record.getMerchantId(), SecurityUtils.currentMerchantId())) {
            throw BusinessException.forbidden("只能处理本店订单的售后申请");
        }
        return record;
    }

    private String defaultRemark(String remark, String fallback) {
        String text = trimToNull(remark);
        return text == null ? fallback : text;
    }

    private AfterSaleVO toVO(Long id) {
        AfterSaleVO vo = afterSaleMapper.selectVoById(id);
        fillDerived(vo);
        return vo;
    }

    private void fillDerived(AfterSaleVO vo) {
        vo.setTypeDesc(TYPE_DESC.getOrDefault(vo.getType(), vo.getType()));
        vo.setStatusDesc(STATUS_DESC.getOrDefault(vo.getStatus(), vo.getStatus()));
        vo.setImageList(splitImages(vo.getImages()));
    }

    private List<String> splitImages(String images) {
        if (images == null || images.isBlank()) {
            return List.of();
        }
        return Arrays.stream(images.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    private String trimToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    private String generateNo() {
        return "AS" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%04d", ThreadLocalRandom.current().nextInt(10000));
    }
}
