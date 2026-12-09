package org.wpy.vo;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 平台看板：商品价格带分布
 */
@Data
@Schema(description = "商品价格带分布项")
public class PriceBandVO {

    /** 价格带名称，如「100-199元」 */
    @Schema(description = "价格带名称，如「99 元以下」")
    private String name;

    /** 该价格带内的在售 SPU 数量 */
    @Schema(description = "该价格带商品数")
    private Long productCount;
}
