package org.wpy.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/** 商家处理售后申请：同意 / 驳回 / 完成退款时的备注 */
@Data
@Schema(description = "商家处理售后入参")
public class AfterSaleHandleDTO {

    @Size(max = 500, message = "处理备注最多 500 字")
    @Schema(description = "处理备注（会展示给顾客）")
    private String remark;
}
