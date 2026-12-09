package org.wpy.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 首页轮播图（平台管理员维护）
 */
@Data
@TableName("banner")
@Schema(description = "首页轮播图")
public class Banner implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "轮播图 ID")
    private Long id;

    @Schema(description = "轮播标题（展示在图片下方，可为空）")
    private String title;

    @Schema(description = "图片地址")
    private String image;

    /** 跳转链接，一般为商品 id 或活动页地址 */
    @Schema(description = "跳转链接（商品 ID 或活动页地址）")
    private String link;

    @Schema(description = "排序值，越小越靠前")
    private Integer sort;

    /** 状态：0 停用，1 启用 */
    @Schema(description = "状态：0 停用，1 启用")
    private Integer status;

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
