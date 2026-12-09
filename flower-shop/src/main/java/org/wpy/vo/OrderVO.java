package org.wpy.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@Schema(description = "订单详情")
public class OrderVO {

    @Schema(description = "订单 ID")
    private Long id;

    @Schema(description = "订单号")
    private String orderNo;

    /** PAY_WAIT / PAID / SHIPPED / FINISHED / CANCEL */
    @Schema(description = "状态：PAY_WAIT 待支付，PAID 待发货，SHIPPED 待收货，FINISHED 已完成，CANCEL 已取消")
    private String status;

    /** 状态中文描述，前端直接展示 */
    @Schema(description = "状态中文描述")
    private String statusDesc;

    @Schema(description = "订单总额（元）")
    private BigDecimal totalAmount;

    @Schema(description = "收货人")
    private String receiverName;

    @Schema(description = "收货人手机号")
    private String receiverPhone;

    @Schema(description = "收货地址")
    private String receiverAddress;

    @Schema(description = "下单时间")
    private LocalDateTime createTime;

    @Schema(description = "支付时间")
    private LocalDateTime payTime;

    @Schema(description = "发货时间")
    private LocalDateTime shipTime;

    @Schema(description = "完成时间")
    private LocalDateTime finishTime;

    @Schema(description = "取消时间")
    private LocalDateTime cancelTime;

    @Schema(description = "订单明细列表")
    private List<OrderItemVO> items;
}
