package org.wpy.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 订单主表。注意表名 order 是 MySQL 保留字，@TableName 必须带反引号。
 * 状态流转见 OrderStatusEnum，禁止在业务代码里直接改状态字符串。
 */
@Data
@TableName("`order`")
@Schema(description = "订单主表")
public class Order implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "订单 ID")
    private Long id;

    /** 业务订单号，唯一，建议「FL + yyyyMMddHHmmss + 随机数」 */
    @Schema(description = "业务订单号，唯一（FL + yyyyMMddHHmmss + 随机数）")
    private String orderNo;

    /** 下单顾客 id */
    @Schema(description = "下单顾客 ID")
    private Long userId;

    @Schema(description = "订单总额（元）")
    private BigDecimal totalAmount;

    @Schema(description = "收货人")
    private String receiverName;

    @Schema(description = "收货人手机号")
    private String receiverPhone;

    @Schema(description = "收货地址")
    private String receiverAddress;

    /** 订单状态：PAY_WAIT / PAID / SHIPPED / FINISHED / CANCEL */
    @Schema(description = "订单状态：PAY_WAIT 待支付，PAID 待发货，SHIPPED 待收货，FINISHED 已完成，CANCEL 已取消")
    private String status;

    @Schema(description = "支付时间")
    private LocalDateTime payTime;

    @Schema(description = "发货时间")
    private LocalDateTime shipTime;

    @Schema(description = "完成时间")
    private LocalDateTime finishTime;

    @Schema(description = "取消时间")
    private LocalDateTime cancelTime;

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
