package org.wpy.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 售后申请单。当前阶段只做顾客发起申请与撤销，
 * 商家/平台审核通过后再进入退款流程（状态位已预留）。
 * 一单同一时刻只允许存在一条 PENDING 申请，由业务层校验。
 */
@Data
@TableName("after_sale")
@Schema(description = "售后单（退款 / 退货）")
public class AfterSale implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "售后单 ID")
    private Long id;

    /** 售后单号 AS + yyyyMMddHHmmss + 随机数 */
    @Schema(description = "售后单号：AS + yyyyMMddHHmmss + 随机数")
    private String afterSaleNo;

    @Schema(description = "订单 ID")
    private Long orderId;

    /** 订单号快照，列表展示不用再联表 */
    @Schema(description = "订单号快照（列表展示无需联表）")
    private String orderNo;

    @Schema(description = "申请顾客 ID")
    private Long userId;

    @Schema(description = "商家 ID")
    private Long merchantId;

    /** REFUND_ONLY 仅退款 / RETURN_REFUND 退货退款 */
    @Schema(description = "售后类型：REFUND_ONLY 仅退款，RETURN_REFUND 退货退款")
    private String type;

    @Schema(description = "申请原因")
    private String reason;

    @Schema(description = "问题描述")
    private String description;

    /** 凭证图，逗号分隔 */
    @Schema(description = "凭证图，多个用英文逗号分隔")
    private String images;

    @Schema(description = "申请退款金额（元）")
    private BigDecimal refundAmount;

    /** PENDING 待处理 / APPROVED 已同意 / REJECTED 已驳回 / CANCELLED 已撤销 / COMPLETED 已退款 */
    @Schema(description = "状态：PENDING 待处理，APPROVED 已同意，REJECTED 已驳回，CANCELLED 已撤销，COMPLETED 已退款")
    private String status;

    @Schema(description = "商家处理备注")
    private String handleRemark;

    @Schema(description = "商家处理时间")
    private LocalDateTime handleTime;

    @TableField(fill = FieldFill.INSERT)
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @TableLogic
    @TableField("is_deleted")
    @Schema(description = "逻辑删除标记：0 未删除，1 已删除（查询时自动过滤）")
    private Integer isDeleted;
}
