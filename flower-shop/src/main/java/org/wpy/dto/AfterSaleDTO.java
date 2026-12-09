package org.wpy.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import io.swagger.v3.oas.annotations.media.Schema;

/** 顾客提交售后申请 */
@Data
@Schema(description = "顾客发起退款 / 售后申请入参")
public class AfterSaleDTO {

    @NotNull(message = "订单 id 不能为空")
    @Schema(description = "订单 ID")
    private Long orderId;

    /** REFUND_ONLY 仅退款 / RETURN_REFUND 退货退款 */
    @NotBlank(message = "请选择售后类型")
    @Schema(description = "售后类型：REFUND_ONLY 仅退款，RETURN_REFUND 退货退款")
    private String type;

    @NotBlank(message = "请选择申请原因")
    @Size(max = 50, message = "申请原因最多 50 字")
    @Schema(description = "申请原因（简短标题）")
    private String reason;

    @Size(max = 500, message = "问题描述最多 500 字")
    @Schema(description = "问题描述")
    private String description;

    /** 凭证图地址，逗号分隔 */
    @Size(max = 500, message = "凭证图过多")
    @Schema(description = "凭证图片，多个用英文逗号分隔的 URL")
    private String images;

    @NotNull(message = "退款金额不能为空")
    @DecimalMin(value = "0.01", message = "退款金额必须大于 0")
    @Schema(description = "申请退款金额（元）")
    private BigDecimal refundAmount;
}
