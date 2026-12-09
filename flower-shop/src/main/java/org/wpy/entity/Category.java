package org.wpy.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 鲜花分类（树形，parentId = 0 表示一级分类；由平台管理员统一维护）
 */
@Data
@TableName("category")
@Schema(description = "商品分类")
public class Category implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "分类 ID")
    private Long id;

    /** 父分类 id，0 表示一级分类 */
    @Schema(description = "父分类 ID，0 表示一级分类")
    private Long parentId;

    @Schema(description = "分类名称")
    private String name;

    /** 排序号，越大越靠前 */
    @Schema(description = "排序值，越大越靠前")
    private Integer sort;

    /** 状态：0 禁用，1 启用 */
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
