package org.wpy.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 平台管理员数据看板
 */
@Data
@Schema(description = "平台数据看板（管理端首页图表数据）")
public class AdminDashboardVO {

    /** 用户总数（顾客 + 商家 + 管理员） */
    @Schema(description = "用户总数（含顾客与商家）")
    private Long userCount;

    @Schema(description = "顾客数")
    private Long customerCount;

    @Schema(description = "商家数")
    private Long merchantCount;

    @Schema(description = "商品总数（SPU）")
    private Long productCount;

    @Schema(description = "订单总数")
    private Long orderCount;

    @Schema(description = "今日新增订单数")
    private Long todayOrderCount;

    /** 平台总销售额（已支付及之后状态） */
    @Schema(description = "累计销售额（元，仅统计已支付及之后状态）")
    private BigDecimal totalSales;

    /** 各状态订单数量：key 为状态编码 */
    @Schema(description = "各订单状态数量：key 为状态编码，value 为数量")
    private Map<String, Long> statusCounts;

    /** 近 7 日订单趋势 */
    @Schema(description = "近 N 天订单与销售额趋势")
    private List<DailyTrendVO> dailyTrend;

    /** 分类在售商品分布 */
    @Schema(description = "分类维度商品统计")
    private List<CategoryStatVO> categoryStats;

    /** 商家销售额 Top 5 */
    @Schema(description = "商家销售额排行")
    private List<MerchantSalesVO> merchantSales;

    /** 在售商品按最低售价的价格带分布 */
    @Schema(description = "商品价格带分布")
    private List<PriceBandVO> priceBands;
}
