package org.wpy.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 订单明细：一条记录对应一份「某商家的某 SKU」
 * merchantId 是商家后台数据隔离的关键字段（商家只能看到自己的明细并发货）
 * skuSpecName / skuPrice 为下单时快照，商品后续改价改规格不影响历史订单
 */
@Data
@TableName("order_item")
@Schema(description = "订单明细（含商品与价格快照）")
public class OrderItem implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "明细 ID")
    private Long id;

    @Schema(description = "订单 ID")
    private Long orderId;

    /** 订单号冗余，便于按单号查询明细 */
    @Schema(description = "订单号冗余（便于按单号查明细）")
    private String orderNo;

    /** 商品所属商家 id */
    @Schema(description = "商品所属商家 ID")
    private Long merchantId;

    @Schema(description = "商品 ID")
    private Long spuId;

    @Schema(description = "规格 ID")
    private Long skuId;

    /** 下单时规格快照 */
    @Schema(description = "下单时规格名称快照")
    private String skuSpecName;

    /** 下单时单价快照 */
    @Schema(description = "下单时单价快照（元）")
    private BigDecimal skuPrice;

    @Schema(description = "购买数量")
    private Integer count;

    @TableField(fill = FieldFill.INSERT)
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @TableLogic
    @TableField("is_deleted")
    @Schema(description = "逻辑删除标记：0 未删除，1 已删除（查询时自动过滤）")
    private Integer isDeleted;
}
