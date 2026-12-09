package org.wpy.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/** 提交评价 */
@Data
@Schema(description = "提交评论入参")
public class ReviewDTO {

    @NotNull(message = "订单 id 不能为空")
    @Schema(description = "订单 ID")
    private Long orderId;

    @NotNull(message = "订单明细 id 不能为空")
    @Schema(description = "订单明细 ID")
    private Long orderItemId;

    @NotNull(message = "评分不能为空")
    @Min(value = 1, message = "评分最低 1 星")
    @Max(value = 5, message = "评分最高 5 星")
    @Schema(description = "评分，1-5 星")
    private Integer rating;

    @Size(max = 500, message = "评价内容最多 500 字")
    @Schema(description = "评价内容")
    private String content;

    /** 晒图地址，逗号分隔，最多 9 张 */
    @Size(max = 500, message = "晒图过多")
    @Schema(description = "晒图，多个用英文逗号分隔的 URL")
    private String images;

    /** 0 实名，1 匿名 */
    @Schema(description = "是否匿名：1 是，0 否")
    private Integer isAnonymous;
}
