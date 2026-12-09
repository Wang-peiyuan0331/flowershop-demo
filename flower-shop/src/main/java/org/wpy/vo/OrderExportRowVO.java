package org.wpy.vo;

import lombok.Data;

import java.math.BigDecimal;
import io.swagger.v3.oas.annotations.media.Schema;

/** 商家订单导出的明细行（订单 + 商品行拍平，一个订单可能多行） */
@Data
@Schema(description = "订单导出 Excel 的一行（按明细拍平）")
public class OrderExportRowVO {

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "下单时间")
    private String createTime;

    @Schema(description = "订单状态描述")
    private String statusDesc;

    @Schema(description = "商品名称")
    private String spuName;

    @Schema(description = "规格名称")
    private String specName;

    @Schema(description = "单价（元）")
    private BigDecimal price;

    @Schema(description = "数量")
    private Integer count;

    @Schema(description = "小计（元）")
    private BigDecimal subtotal;

    @Schema(description = "收货人")
    private String receiverName;

    @Schema(description = "收货人手机号")
    private String receiverPhone;

    @Schema(description = "收货地址")
    private String receiverAddress;
}
