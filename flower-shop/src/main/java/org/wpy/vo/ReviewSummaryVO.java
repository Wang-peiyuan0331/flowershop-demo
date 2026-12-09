package org.wpy.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;
import io.swagger.v3.oas.annotations.media.Schema;

/** 商品评价汇总（商品详情页展示「4.8 分 · 126 条评价」） */
@Data
@Schema(description = "商品评价汇总")
public class ReviewSummaryVO {

    @Schema(description = "商品 ID")
    private Long spuId;

    @Schema(description = "评价总数")
    private Long reviewCount;

    /** 平均分，保留两位 */
    @Schema(description = "平均分（1-5，保留一位小数）")
    private BigDecimal avgRating;

    /** 好评率（4-5 星占比，%，保留两位） */
    @Schema(description = "好评率（百分比数值，如 96.5 表示 96.5%）")
    private BigDecimal goodRate;

    /** 星级分布：key=1..5，value=条数（无评价的星级补 0） */
    @Schema(description = "星级分布：key 为星级 1-5，value 为数量")
    private Map<Integer, Long> ratingDist;
}
