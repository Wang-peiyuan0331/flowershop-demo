package org.wpy.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 商品详情：SPU + 全部 SKU（前台详情页与商家编辑页共用）
 */
@Data
@Schema(description = "商品详情（SPU + SKU + 评价统计）")
public class ProductDetailVO {

    @Schema(description = "商品 ID")
    private Long id;

    @Schema(description = "商家 ID")
    private Long merchantId;

    @Schema(description = "店铺名称")
    private String shopName;

    @Schema(description = "分类 ID")
    private Long categoryId;

    @Schema(description = "分类名称")
    private String categoryName;

    @Schema(description = "商品名称")
    private String name;

    @Schema(description = "主图地址")
    private String mainImage;

    /** 详情图列表 */
    @Schema(description = "详情图 URL 列表")
    private List<String> images;

    @Schema(description = "商品描述")
    private String description;

    @Schema(description = "状态：1 上架，0 下架")
    private Integer status;

    @Schema(description = "最低规格价（元）")
    private BigDecimal minPrice;

    @Schema(description = "最高规格价（元）")
    private BigDecimal maxPrice;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    /** 评价数（详情页「xx 条评价」） */
    @Schema(description = "评价数量")
    private Long reviewCount;

    /** 平均评分（保留两位，无评价为 0） */
    @Schema(description = "平均评分（1-5）")
    private BigDecimal avgRating;

    @Schema(description = "规格列表")
    private List<ProductSkuVO> skus;
}
