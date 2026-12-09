package org.wpy.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 购物车：一名顾客 + 一个 SKU 唯一一条记录（uk_user_sku）
 */
@Data
@TableName("cart")
@Schema(description = "购物车行")
public class Cart implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "购物车行 ID")
    private Long id;

    @Schema(description = "所属顾客 ID")
    private Long userId;

    @Schema(description = "商品规格 ID")
    private Long skuId;

    /** 购买数量 */
    @Schema(description = "购买数量")
    private Integer count;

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
