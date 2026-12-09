package org.wpy.vo;

import lombok.Data;

import java.math.BigDecimal;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@Schema(description = "商品规格（SKU）")
public class ProductSkuVO {

    @Schema(description = "规格 ID")
    private Long id;

    @Schema(description = "规格名称")
    private String specName;

    @Schema(description = "价格（元）")
    private BigDecimal price;

    @Schema(description = "库存")
    private Integer stock;

    @Schema(description = "规格图片")
    private String image;
}
