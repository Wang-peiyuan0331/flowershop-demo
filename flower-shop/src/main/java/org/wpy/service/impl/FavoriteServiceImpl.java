package org.wpy.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.wpy.entity.Favorite;
import org.wpy.entity.Merchant;
import org.wpy.entity.ProductSpu;
import org.wpy.exception.BusinessException;
import org.wpy.mapper.FavoriteMapper;
import org.wpy.mapper.MerchantMapper;
import org.wpy.mapper.ProductSpuMapper;
import org.wpy.service.FavoriteService;
import org.wpy.util.SecurityUtils;
import org.wpy.vo.FavoriteItemVO;
import org.wpy.vo.ShopFavoriteVO;

import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class FavoriteServiceImpl implements FavoriteService {

    private final FavoriteMapper favoriteMapper;
    private final ProductSpuMapper spuMapper;
    private final MerchantMapper merchantMapper;

    @Override
    public IPage<FavoriteItemVO> pageSpu(int page, int size) {
        Long userId = SecurityUtils.currentUserId();
        return favoriteMapper.selectPageWithProduct(new Page<>(page, size), userId);
    }

    @Override
    public IPage<ShopFavoriteVO> pageShop(int page, int size) {
        Long userId = SecurityUtils.currentUserId();
        return favoriteMapper.selectPageWithShop(new Page<>(page, size), userId);
    }

    @Override
    public void addSpu(Long spuId) {
        ProductSpu spu = spuMapper.selectById(spuId);
        if (spu == null) {
            throw BusinessException.badRequest("商品不存在或已下架");
        }
        doAdd(Favorite.TYPE_SPU, spuId);
    }

    @Override
    public void cancelSpu(Long spuId) {
        doCancel(Favorite.TYPE_SPU, spuId);
    }

    @Override
    public boolean existsSpu(Long spuId) {
        return doExists(Favorite.TYPE_SPU, spuId);
    }

    @Override
    public void addShop(Long merchantId) {
        Merchant merchant = merchantMapper.selectById(merchantId);
        if (merchant == null) {
            throw BusinessException.badRequest("店铺不存在");
        }
        if (!Objects.equals(merchant.getStatus(), 1)) {
            throw BusinessException.badRequest("店铺已停用，暂时不能收藏");
        }
        doAdd(Favorite.TYPE_SHOP, merchantId);
    }

    @Override
    public void cancelShop(Long merchantId) {
        doCancel(Favorite.TYPE_SHOP, merchantId);
    }

    @Override
    public boolean existsShop(Long merchantId) {
        return doExists(Favorite.TYPE_SHOP, merchantId);
    }

    /** 幂等收藏：已收藏直接返回；曾是取消状态则恢复，避免唯一键冲突 */
    private void doAdd(String targetType, Long targetId) {
        Long userId = SecurityUtils.currentUserId();
        Favorite exist = favoriteMapper.selectRaw(userId, targetType, targetId);
        if (exist != null && Objects.equals(exist.getIsDeleted(), 0)) {
            return;
        }
        if (exist != null) {
            favoriteMapper.restore(exist.getId());
            return;
        }

        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setTargetType(targetType);
        favorite.setTargetId(targetId);
        favorite.setIsDeleted(0);
        favoriteMapper.insert(favorite);
    }

    private void doCancel(String targetType, Long targetId) {
        Long userId = SecurityUtils.currentUserId();
        favoriteMapper.cancel(userId, targetType, targetId);
    }

    private boolean doExists(String targetType, Long targetId) {
        Long userId = SecurityUtils.currentUserId();
        Long count = favoriteMapper.count(userId, targetType, targetId);
        return count != null && count > 0;
    }
}
