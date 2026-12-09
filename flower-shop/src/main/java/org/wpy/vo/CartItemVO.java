package org.wpy.vo;

import lombok.Data;

import java.math.BigDecimal;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 购物车行视图：一次查询带出商品与店铺信息，前端无需二次请求
 */
@Data
@Schema(description = "购物车行（含商品与店铺信息）")
public class CartItemVO {

    /** 购物车行 id */
    @Schema(description = "购物车行 ID")
    private Long id;

    /** 购买数量 */
    @Schema(description = "购买数量")
    private Integer count;

    @Schema(description = "规格（SKU）ID")
    private Long skuId;

    @Schema(description = "规格名称")
    private String specName;

    @Schema(description = "单价（元）")
    private BigDecimal price;

    @Schema(description = "当前库存")
    private Integer stock;

    @Schema(description = "规格图片")
    private String skuImage;

    @Schema(description = "商品（SPU）ID")
    private Long spuId;

    @Schema(description = "商品名称")
    private String spuName;

    @Schema(description = "商品主图")
    private String mainImage;

    /** 商品状态：0 下架，1 上架 */
    @Schema(description = "商品状态：1 上架，0 下架")
    private Integer spuStatus;

    @Schema(description = "商家 ID")
    private Long merchantId;

    @Schema(description = "店铺名称")
    private String shopName;

    /** 小计 = price * count（服务层计算） */
    @Schema(description = "小计金额（单价 × 数量）")
    private BigDecimal subtotal;

    /** 是否可结算：商品在售且库存充足 */
    @Schema(description = "是否可结算（商品下架或库存不足时为 false）")
    private Boolean available;
}
