package org.wpy.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.wpy.dto.CartAddDTO;
import org.wpy.dto.CartUpdateDTO;
import org.wpy.entity.Cart;
import org.wpy.entity.ProductSku;
import org.wpy.entity.ProductSpu;
import org.wpy.exception.BusinessException;
import org.wpy.mapper.CartMapper;
import org.wpy.mapper.ProductSkuMapper;
import org.wpy.mapper.ProductSpuMapper;
import org.wpy.service.CartService;
import org.wpy.util.SecurityUtils;
import org.wpy.vo.CartItemVO;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private static final Integer STATUS_ON_SALE = 1;

    private final CartMapper cartMapper;
    private final ProductSkuMapper skuMapper;
    private final ProductSpuMapper spuMapper;

    @Override
    public List<CartItemVO> list() {
        Long userId = SecurityUtils.currentUserId();
        List<CartItemVO> items = cartMapper.selectItemList(userId);
        for (CartItemVO item : items) {
            item.setSubtotal(item.getPrice().multiply(BigDecimal.valueOf(item.getCount())));
            item.setAvailable(STATUS_ON_SALE.equals(item.getSpuStatus())
                    && item.getStock() != null
                    && item.getStock() >= item.getCount());
        }
        return items;
    }

    @Override
    public void add(CartAddDTO dto) {
        Long userId = SecurityUtils.currentUserId();
        ProductSku sku = skuMapper.selectById(dto.getSkuId());
        if (sku == null) {
            throw BusinessException.badRequest("商品规格不存在");
        }
        ProductSpu spu = spuMapper.selectById(sku.getSpuId());
        if (spu == null || !STATUS_ON_SALE.equals(spu.getStatus())) {
            throw BusinessException.badRequest("商品已下架，无法加入购物车");
        }
        if (sku.getStock() == null || sku.getStock() <= 0) {
            throw BusinessException.badRequest("该规格已售罄");
        }

        Cart exist = cartMapper.selectRawByUserAndSku(userId, sku.getId());
        if (exist != null && Objects.equals(exist.getIsDeleted(), 0)) {
            int newCount = exist.getCount() + dto.getCount();
            checkStock(newCount, sku);
            exist.setCount(newCount);
            cartMapper.updateById(exist);
            return;
        }

        checkStock(dto.getCount(), sku);
        if (exist != null) {
            // 该 SKU 之前被删过：唯一索引还占着位置，只能恢复旧行
            cartMapper.restoreAndUpdateCount(exist.getId(), dto.getCount());
            return;
        }

        Cart cart = new Cart();
        cart.setUserId(userId);
        cart.setSkuId(sku.getId());
        cart.setCount(dto.getCount());
        cart.setIsDeleted(0);
        cartMapper.insert(cart);
    }

    @Override
    public void updateCount(CartUpdateDTO dto) {
        Long userId = SecurityUtils.currentUserId();
        Cart cart = requireOwnCart(dto.getId(), userId);

        ProductSku sku = skuMapper.selectById(cart.getSkuId());
        if (sku == null) {
            throw BusinessException.badRequest("商品规格已被删除，请从购物车移除");
        }
        checkStock(dto.getCount(), sku);

        cart.setCount(dto.getCount());
        cartMapper.updateById(cart);
    }

    @Override
    public void remove(Long id) {
        Long userId = SecurityUtils.currentUserId();
        Cart cart = requireOwnCart(id, userId);
        cartMapper.deleteById(cart.getId());
    }

    @Override
    public void clear() {
        cartMapper.clearByUserId(SecurityUtils.currentUserId());
    }

    @Override
    public Integer count() {
        Integer total = cartMapper.sumCountByUserId(SecurityUtils.currentUserId());
        return total == null ? 0 : total;
    }

    private Cart requireOwnCart(Long id, Long userId) {
        Cart cart = cartMapper.selectById(id);
        if (cart == null) {
            throw BusinessException.badRequest("购物车记录不存在");
        }
        if (!Objects.equals(cart.getUserId(), userId)) {
            throw BusinessException.forbidden("无权操作他人的购物车");
        }
        return cart;
    }

    private void checkStock(int count, ProductSku sku) {
        if (count > sku.getStock()) {
            throw BusinessException.badRequest("库存不足，当前仅剩 " + sku.getStock() + " 件");
        }
    }
}
