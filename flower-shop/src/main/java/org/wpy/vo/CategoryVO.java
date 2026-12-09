package org.wpy.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 分类树节点（后台管理 / 前台分类导航共用）
 */
@Data
@Schema(description = "分类节点（支持树形结构）")
public class CategoryVO {

    @Schema(description = "分类 ID")
    private Long id;

    @Schema(description = "父分类 ID，0 为一级分类")
    private Long parentId;

    @Schema(description = "分类名称")
    private String name;

    @Schema(description = "排序值，越小越靠前")
    private Integer sort;

    @Schema(description = "状态：1 启用，0 停用")
    private Integer status;

    /** 子分类，无子节点为空列表 */
    @Schema(description = "子分类列表")
    private List<CategoryVO> children = new ArrayList<>();
}
