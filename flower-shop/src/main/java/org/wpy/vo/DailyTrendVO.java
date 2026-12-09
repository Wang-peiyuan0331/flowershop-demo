package org.wpy.vo;

import lombok.Data;

import java.math.BigDecimal;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 平台看板：单日订单趋势
 */
@Data
@Schema(description = "每日趋势数据点")
public class DailyTrendVO {

    /** yyyy-MM-dd */
    @Schema(description = "日期，格式 yyyy-MM-dd")
    private String date;

    @Schema(description = "当日订单数")
    private Long orderCount;

    @Schema(description = "当日销售额（元）")
    private BigDecimal salesAmount;
}
