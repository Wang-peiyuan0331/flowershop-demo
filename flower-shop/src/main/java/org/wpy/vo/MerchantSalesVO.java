package org.wpy.vo;

import lombok.Data;

import java.math.BigDecimal;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 平台看板：商家销售额排行
 */
@Data
@Schema(description = "商家销售额排行项")
public class MerchantSalesVO {

    @Schema(description = "商家 ID")
    private Long merchantId;

    @Schema(description = "店铺名称")
    private String shopName;

    /** 已支付及之后状态的商品成交额 */
    @Schema(description = "销售额（元）")
    private BigDecimal salesAmount;

    @Schema(description = "订单数")
    private Long orderCount;
}
