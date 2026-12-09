package org.wpy.vo;

import lombok.Data;

import java.math.BigDecimal;
import io.swagger.v3.oas.annotations.media.Schema;

/** 商家商品导出的一行（SPU 维度，带规格数与库存汇总） */
@Data
@Schema(description = "商品导出 Excel 的一行")
public class ProductExportVO {

    @Schema(description = "商品 ID")
    private Long id;

    @Schema(description = "商品名称")
    private String name;

    @Schema(description = "分类名称")
    private String categoryName;

    @Schema(description = "规格数")
    private Long skuCount;

    @Schema(description = "最低价（元）")
    private BigDecimal minPrice;

    @Schema(description = "最高价（元）")
    private BigDecimal maxPrice;

    @Schema(description = "总库存")
    private Long totalStock;

    /** 0 下架，1 上架 */
    @Schema(description = "状态：1 上架，0 下架")
    private Integer status;

    @Schema(description = "创建时间")
    private String createTime;
}
