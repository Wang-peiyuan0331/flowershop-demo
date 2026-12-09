package org.wpy.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@Schema(description = "立即购买的商品明细")
public class OrderItemDTO {

    @NotNull(message = "规格不能为空")
    @Schema(description = "商品规格 ID")
    private Long skuId;

    @NotNull(message = "购买数量不能为空")
    @Min(value = 1, message = "购买数量至少为 1")
    @Schema(description = "购买数量")
    private Integer count;
}
