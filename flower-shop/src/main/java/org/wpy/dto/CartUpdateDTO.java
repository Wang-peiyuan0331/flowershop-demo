package org.wpy.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@Schema(description = "修改购物车数量入参")
public class CartUpdateDTO {

    @NotNull(message = "购物车 id 不能为空")
    @Schema(description = "购物车行 ID")
    private Long id;

    @NotNull(message = "数量不能为空")
    @Min(value = 1, message = "数量至少为 1")
    @Max(value = 999, message = "数量不能超过 999")
    @Schema(description = "购买数量")
    private Integer count;
}
