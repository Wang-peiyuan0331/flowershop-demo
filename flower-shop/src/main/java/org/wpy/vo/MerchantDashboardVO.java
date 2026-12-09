package org.wpy.vo;

import lombok.Data;

import java.math.BigDecimal;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 商家数据看板：只统计本店数据
 */
@Data
@Schema(description = "商家数据看板（自动按本店统计）")
public class MerchantDashboardVO {

    @Schema(description = "店铺名称")
    private String shopName;

    /** 商品总数 */
    @Schema(description = "商品总数")
    private Long productCount;

    /** 在售商品数 */
    @Schema(description = "上架商品数")
    private Long onSaleProductCount;

    /** 本店订单总数 */
    @Schema(description = "订单总数")
    private Long orderCount;

    /** 待发货订单数（已支付未发货） */
    @Schema(description = "待发货订单数")
    private Long pendingShipCount;

    /** 本店销售额 */
    @Schema(description = "累计销售额（元）")
    private BigDecimal totalSales;
}
