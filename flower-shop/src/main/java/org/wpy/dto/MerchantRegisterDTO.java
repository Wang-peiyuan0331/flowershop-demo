package org.wpy.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 商家入驻注册：同时创建 MERCHANT 角色账号与 merchant 店铺记录
 */
@Data
@Schema(description = "商家入驻入参（同时创建账号与店铺）")
public class MerchantRegisterDTO {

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

    @NotBlank(message = "店铺名称不能为空")
    @Size(max = 100, message = "店铺名称过长")
    @Schema(description = "店铺名称")
    private String shopName;

    @Schema(description = "店铺 Logo 地址，可留空")
    private String shopLogo;

    @Size(max = 500, message = "店铺简介过长")
    @Schema(description = "店铺简介，可留空")
    private String shopDesc;
}
