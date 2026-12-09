package org.wpy.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 收藏表：一条记录同时承载「商品收藏」和「店铺收藏」，
 * 用 targetType + targetId 区分对象，唯一键 uk_user_target 防止重复收藏。
 * 注意：该表只有 create_time，没有 update_time
 */
@Data
@TableName("favorite")
@Schema(description = "收藏记录（商品 / 店铺）")
public class Favorite implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 收藏对象类型：商品 */
    public static final String TYPE_SPU = "SPU";
    /** 收藏对象类型：店铺 */
    public static final String TYPE_SHOP = "SHOP";

    @TableId(type = IdType.AUTO)
    @Schema(description = "收藏记录 ID")
    private Long id;

    @Schema(description = "顾客用户 ID")
    private Long userId;

    @Schema(description = "收藏对象类型：SPU 商品，SHOP 店铺")
    private String targetType;

    @Schema(description = "收藏对象 ID：SPU 时为商品 ID，SHOP 时为店铺 ID")
    private Long targetId;

    @TableField(fill = FieldFill.INSERT)
    @Schema(description = "收藏时间")
    private LocalDateTime createTime;

    @TableLogic
    @TableField("is_deleted")
    @Schema(description = "逻辑删除标记：0 未删除，1 已删除（查询时自动过滤）")
    private Integer isDeleted;
}
