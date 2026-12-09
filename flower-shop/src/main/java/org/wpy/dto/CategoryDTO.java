package org.wpy.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@Schema(description = "分类新增 / 修改入参")
public class CategoryDTO {

    /** 更新时必传 */
    @Schema(description = "分类 ID（编辑时必传）")
    private Long id;

    /** 父分类 id，0 表示一级分类；不传按 0 处理 */
    @Schema(description = "父分类 ID，0 表示一级分类")
    private Long parentId;

    @NotBlank(message = "分类名称不能为空")
    @Size(max = 50, message = "分类名称不能超过 50 字")
    @Schema(description = "分类名称")
    private String name;

    @Schema(description = "排序值，越小越靠前")
    private Integer sort;

    /** 0 禁用，1 启用，默认启用 */
    @Schema(description = "状态：1 启用，0 停用")
    private Integer status;
}
