package org.wpy.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.wpy.dto.ProductSpuDTO;
import org.wpy.entity.ProductSpu;
import org.wpy.vo.ProductDetailVO;

public interface ProductService {

    /** 商家新增商品（SPU + SKU 一次性提交） */
    ProductDetailVO createByMerchant(ProductSpuDTO dto);

    /** 商家编辑商品（校验归属，同步 SKU 增删改） */
    ProductDetailVO updateByMerchant(ProductSpuDTO dto);

    /** 商家：我的商品分页 */
    IPage<ProductSpu> pageByMerchant(int page, int size, String keyword, Integer status);

    /** 商家：商品详情（含 SKU） */
    ProductDetailVO detailForMerchant(Long id);

    /** 商家：上架/下架 */
    void changeStatus(Long id, Integer status);

    /** 商家：删除商品（连同 SKU 逻辑删除） */
    void deleteByMerchant(Long id);

    /**
     * 前台：上架商品分页（可按分类、店铺、关键词、价格区间，支持价格升降序）
     *
     * @param merchantId 店铺 ID，用于店铺主页只展示该店商品
     * @param sort       默认综合排序；price_asc 价格升序；price_desc 价格降序
     */
    IPage<ProductSpu> pageOnSale(int page, int size, Long categoryId, Long merchantId, String keyword,
                                 java.math.BigDecimal minPrice, java.math.BigDecimal maxPrice, String sort);

    /** 前台：商品详情（只允许查上架商品） */
    ProductDetailVO detailPublic(Long id);

    /** 管理员：全量商品分页 */
    IPage<ProductSpu> pageAllForAdmin(int page, int size, Long merchantId, String keyword, Integer status);
}
