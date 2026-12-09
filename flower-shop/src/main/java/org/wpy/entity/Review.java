package org.wpy.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 商品评价：一条订单明细只能评价一次（uk_order_item）
 * spu_id / sku_id / merchant_id 冗余存储，便于商品详情、商家后台、平台后台直接查询
 */
@Data
@TableName("review")
@Schema(description = "商品评价")
public class Review implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "评价 ID")
    private Long id;

    @Schema(description = "订单 ID")
    private Long orderId;

    @Schema(description = "订单明细 ID")
    private Long orderItemId;

    @Schema(description = "评价人用户 ID")
    private Long userId;

    @Schema(description = "商家 ID")
    private Long merchantId;

    @Schema(description = "商品 ID")
    private Long spuId;

    @Schema(description = "规格 ID")
    private Long skuId;

    /** 1-5 星 */
    @Schema(description = "评分，1-5 星")
    private Integer rating;

    @Schema(description = "评价内容")
    private String content;

    /** 晒图地址，逗号分隔 */
    @Schema(description = "晒图地址，多个用英文逗号分隔")
    private String images;

    /** 0 实名，1 匿名 */
    @Schema(description = "是否匿名：0 实名，1 匿名")
    private Integer isAnonymous;

    /** 商家回复 */
    @Schema(description = "商家回复内容")
    private String reply;

    @Schema(description = "商家回复时间")
    private LocalDateTime replyTime;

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
