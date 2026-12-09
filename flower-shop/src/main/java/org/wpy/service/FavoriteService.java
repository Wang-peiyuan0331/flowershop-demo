package org.wpy.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.wpy.vo.FavoriteItemVO;
import org.wpy.vo.ShopFavoriteVO;

/**
 * 收藏服务：商品（SPU）与店铺（SHOP）两类对象共用一张 favorite 表
 */
public interface FavoriteService {

    /** 我收藏的商品分页 */
    IPage<FavoriteItemVO> pageSpu(int page, int size);

    /** 我收藏的店铺分页 */
    IPage<ShopFavoriteVO> pageShop(int page, int size);

    /** 收藏商品（重复收藏幂等） */
    void addSpu(Long spuId);

    /** 取消收藏商品 */
    void cancelSpu(Long spuId);

    /** 是否已收藏该商品 */
    boolean existsSpu(Long spuId);

    /** 收藏店铺（重复收藏幂等） */
    void addShop(Long merchantId);

    /** 取消收藏店铺 */
    void cancelShop(Long merchantId);

    /** 是否已收藏该店铺 */
    boolean existsShop(Long merchantId);
}
