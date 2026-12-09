package org.wpy.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.wpy.entity.Merchant;
import org.wpy.exception.BusinessException;
import org.wpy.mapper.MerchantMapper;
import org.wpy.mapper.ProductSpuMapper;
import org.wpy.service.ShopService;
import org.wpy.vo.ShopDetailVO;

@Service
@RequiredArgsConstructor
public class ShopServiceImpl implements ShopService {

    private final MerchantMapper merchantMapper;
    private final ProductSpuMapper spuMapper;

    @Override
    public ShopDetailVO detail(Long merchantId) {
        Merchant merchant = merchantMapper.selectById(merchantId);
        if (merchant == null) {
            throw BusinessException.badRequest("店铺不存在");
        }
        ShopDetailVO vo = new ShopDetailVO();
        vo.setId(merchant.getId());
        vo.setShopName(merchant.getShopName());
        vo.setShopLogo(merchant.getShopLogo());
        vo.setShopDesc(merchant.getShopDesc());
        vo.setStatus(merchant.getStatus());
        vo.setOnSaleCount(spuMapper.countByMerchantAndStatus(merchantId, 1));
        vo.setTotalCount(spuMapper.countByMerchant(merchantId));
        vo.setCreateTime(merchant.getCreateTime());
        return vo;
    }
}
