package org.wpy.vo;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 平台看板：分类在售商品数量
 */
@Data
@Schema(description = "分类维度的商品统计")
public class CategoryStatVO {

    @Schema(description = "分类 ID")
    private Long categoryId;

    @Schema(description = "分类名称")
    private String name;

    @Schema(description = "该分类商品数（SPU）")
    private Long productCount;

    /** 在售 SKU 规格数量 */
    @Schema(description = "该分类规格数（SKU）")
    private Long skuCount;
}
