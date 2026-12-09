package org.wpy.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 顾客注册
 */
@Data
@Schema(description = "顾客注册入参")
public class CustomerRegisterDTO {

    @NotBlank(message = "账号不能为空")
    @Size(min = 4, max = 20, message = "账号长度需在 4-20 位")
    @Schema(description = "登录账号")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度需在 6-20 位")
    @Schema(description = "登录密码，6-32 位")
    private String password;

    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    @Schema(description = "手机号")
    private String phone;

    @Size(max = 50, message = "昵称过长")
    @Schema(description = "昵称，留空默认取登录账号")
    private String nickname;

    @Schema(description = "头像地址，可留空")
    private String avatar;
}
