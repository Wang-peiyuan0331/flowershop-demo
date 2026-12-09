package org.wpy.vo;

import lombok.Data;

import java.math.BigDecimal;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 订单明细行：规格与单价取 order_item 的下单快照，商品名/主图/店铺名实时带出
 */
@Data
@Schema(description = "订单明细项")
public class OrderItemVO {

    @Schema(description = "明细 ID")
    private Long id;

    @Schema(description = "订单 ID")
    private Long orderId;

    @Schema(description = "商品 ID")
    private Long spuId;

    @Schema(description = "规格 ID")
    private Long skuId;

    @Schema(description = "商品名称")
    private String spuName;

    @Schema(description = "规格名称")
    private String specName;

    /** 下单时单价 */
    @Schema(description = "成交单价（元）")
    private BigDecimal price;

    @Schema(description = "数量")
    private Integer count;

    /** 小计 */
    @Schema(description = "小计（元）")
    private BigDecimal subtotal;

    @Schema(description = "商品主图")
    private String mainImage;

    @Schema(description = "商家 ID")
    private Long merchantId;

    @Schema(description = "店铺名称")
    private String shopName;
}
