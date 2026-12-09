package org.wpy.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 修改登录密码（顾客 / 商家 / 管理员共用）
 * 需校验原密码，新密码 6-32 位
 */
@Data
@Schema(description = "修改登录密码入参")
public class PasswordUpdateDTO {

    @NotBlank(message = "请填写原密码")
    @Schema(description = "原密码")
    private String oldPassword;

    @NotBlank(message = "请填写新密码")
    @Size(min = 6, max = 32, message = "新密码长度需在 6-32 位之间")
    @Schema(description = "新密码，6-32 位")
    private String newPassword;
}
