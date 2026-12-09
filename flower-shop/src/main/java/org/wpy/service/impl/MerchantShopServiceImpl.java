package org.wpy.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.wpy.dto.ShopProfileDTO;
import org.wpy.entity.Merchant;
import org.wpy.entity.User;
import org.wpy.exception.BusinessException;
import org.wpy.mapper.MerchantMapper;
import org.wpy.mapper.UserMapper;
import org.wpy.service.MerchantShopService;
import org.wpy.util.SecurityUtils;
import org.wpy.vo.ShopProfileVO;

import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class MerchantShopServiceImpl implements MerchantShopService {

    private final MerchantMapper merchantMapper;
    private final UserMapper userMapper;

    @Override
    public ShopProfileVO getProfile() {
        return buildVO(loadMerchant(), loadUser());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ShopProfileVO updateShop(ShopProfileDTO dto) {
        Merchant merchant = loadMerchant();

        merchant.setShopName(dto.getShopName().trim());
        merchant.setShopLogo(blankToNull(dto.getShopLogo()));
        merchant.setShopDesc(blankToNull(dto.getShopDesc()));
        merchantMapper.updateById(merchant);

        log.info("店铺资料更新成功：merchantId={}, shopName={}", merchant.getId(), merchant.getShopName());
        return buildVO(merchant, loadUser());
    }

    private Merchant loadMerchant() {
        Long merchantId = SecurityUtils.currentMerchantId();
        Merchant merchant = merchantMapper.selectById(merchantId);
        if (merchant == null || Objects.equals(merchant.getIsDeleted(), 1)) {
            throw BusinessException.badRequest("店铺不存在或已注销");
        }
        return merchant;
    }

    private User loadUser() {
        User user = userMapper.selectById(SecurityUtils.currentUserId());
        if (user == null || Objects.equals(user.getIsDeleted(), 1)) {
            throw BusinessException.badRequest("账号不存在或已注销");
        }
        return user;
    }

    private ShopProfileVO buildVO(Merchant merchant, User user) {
        return ShopProfileVO.builder()
                .merchantId(merchant.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .phone(user.getPhone())
                .shopName(merchant.getShopName())
                .shopLogo(merchant.getShopLogo())
                .shopDesc(merchant.getShopDesc())
                .status(merchant.getStatus())
                .build();
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
