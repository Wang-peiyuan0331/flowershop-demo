package org.wpy.vo;

import lombok.Builder;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 当前登录用户信息（/auth/info），前端刷新页面后校验登录态用
 */
@Data
@Builder
@Schema(description = "当前登录用户信息")
public class UserInfoVO {

    @Schema(description = "用户 ID")
    private Long userId;

    @Schema(description = "登录账号")
    private String username;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "头像地址")
    private String avatar;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "角色编码")
    private String role;

    @Schema(description = "角色中文描述")
    private String roleDesc;

    @Schema(description = "商家 ID（仅商家有值）")
    private Long merchantId;

    @Schema(description = "店铺名称（仅商家有值）")
    private String shopName;

    @Schema(description = "店铺 Logo（仅商家有值）")
    private String shopLogo;
}
