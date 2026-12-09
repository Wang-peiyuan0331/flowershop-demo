package org.wpy.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@Schema(description = "商品规格（SKU）入参")
public class ProductSkuDTO {

    /** 更新时已有规格传 id；新增规格不传 */
    @Schema(description = "SKU ID（编辑已有规格时传）")
    private Long id;

    @NotBlank(message = "规格名称不能为空")
    @Size(max = 100, message = "规格名称不能超过 100 字")
    @Schema(description = "规格名称，如「11 支 / 束」")
    private String specName;

    @NotNull(message = "规格价格不能为空")
    @DecimalMin(value = "0.01", message = "规格价格必须大于 0")
    @Schema(description = "价格（元）")
    private BigDecimal price;

    @NotNull(message = "规格库存不能为空")
    @Min(value = 0, message = "库存不能为负数")
    @Schema(description = "库存")
    private Integer stock;

    @Size(max = 255, message = "规格图片地址过长")
    @Schema(description = "规格图片地址")
    private String image;
}
