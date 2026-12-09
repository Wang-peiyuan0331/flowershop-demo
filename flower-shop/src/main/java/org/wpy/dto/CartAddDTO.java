package org.wpy.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@Schema(description = "加入购物车入参")
public class CartAddDTO {

    @NotNull(message = "规格不能为空")
    @Schema(description = "商品规格（SKU）ID")
    private Long skuId;

    /** 默认加 1 件 */
    @Min(value = 1, message = "数量至少为 1")
    @Max(value = 999, message = "单次加购数量不能超过 999")
    private Integer count = 1;
}
