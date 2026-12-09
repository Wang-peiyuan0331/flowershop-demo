package org.wpy.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@Schema(description = "售后单（顾客 / 商家 / 管理端共用）")
public class AfterSaleVO {

    @Schema(description = "售后单 ID")
    private Long id;

    @Schema(description = "售后单号")
    private String afterSaleNo;

    @Schema(description = "订单 ID")
    private Long orderId;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "商家 ID")
    private Long merchantId;

    @Schema(description = "店铺名称")
    private String shopName;

    @Schema(description = "买家昵称")
    private String buyerNickname;

    @Schema(description = "收货人")
    private String receiverName;

    @Schema(description = "收货人手机号")
    private String receiverPhone;

    @Schema(description = "收货地址")
    private String receiverAddress;

    /** 订单内商品名汇总，如「洋桔梗花束 15 支、白紫」 */
    @Schema(description = "商品摘要（如「红玫瑰 11 支 等 2 件」）")
    private String productSummary;

    @Schema(description = "售后类型：REFUND_ONLY 仅退款，RETURN_REFUND 退货退款")
    private String type;

    @Schema(description = "售后类型中文描述")
    private String typeDesc;

    @Schema(description = "申请原因")
    private String reason;

    @Schema(description = "问题描述")
    private String description;

    @Schema(description = "凭证图片，逗号分隔的 URL 字符串")
    private String images;

    @Schema(description = "凭证图片数组（前端直接遍历）")
    private List<String> imageList;

    @Schema(description = "申请退款金额（元）")
    private BigDecimal refundAmount;

    @Schema(description = "订单金额（元）")
    private BigDecimal orderAmount;

    @Schema(description = "状态：PENDING 待处理，APPROVED 已同意，REJECTED 已驳回，CANCELLED 已撤销，COMPLETED 已退款")
    private String status;

    @Schema(description = "状态中文描述")
    private String statusDesc;

    @Schema(description = "商家处理备注")
    private String handleRemark;

    @Schema(description = "处理时间")
    private LocalDateTime handleTime;

    @Schema(description = "申请时间")
    private LocalDateTime createTime;
}
