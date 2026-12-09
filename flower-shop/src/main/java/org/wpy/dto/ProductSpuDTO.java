package org.wpy.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 商品 SPU + SKU 一起提交（商家新增/编辑商品）
 */
@Data
@Schema(description = "商品新增 / 编辑入参（SPU + SKU 一起提交）")
public class ProductSpuDTO {

    /** 更新时必传 */
    @Schema(description = "商品 ID（编辑时必传）")
    private Long id;

    @NotNull(message = "请选择商品分类")
    @Schema(description = "分类 ID")
    private Long categoryId;

    @NotBlank(message = "商品名称不能为空")
    @Size(max = 100, message = "商品名称不能超过 100 字")
    @Schema(description = "商品名称")
    private String name;

    @NotBlank(message = "商品主图不能为空")
    @Schema(description = "主图地址")
    private String mainImage;

    /** 详情图，逗号分隔 */
    @Schema(description = "详情图，多个用英文逗号分隔的 URL")
    private String images;

    @Schema(description = "商品描述")
    private String description;

    /** 0 下架，1 上架；不传默认上架 */
    @Schema(description = "状态：1 上架，0 下架")
    private Integer status;

    @Valid
    @NotEmpty(message = "至少需要一个商品规格")
    @Schema(description = "规格列表，至少一条")
    private List<ProductSkuDTO> skus;
}
