package org.wpy.vo;

import lombok.Builder;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 登录/注册成功返回：前端拿 token 存本地，role 决定加载哪套动态路由
 */
@Data
@Builder
@Schema(description = "登录成功返回（前端据此分流工作台）")
public class LoginVO {

    @Schema(description = "JWT，后续请求放在 Authorization: Bearer 后面")
    private String token;

    /** 固定 "Bearer"，前端拼接 Authorization: Bearer {token} */
    @Schema(description = "令牌类型，固定 Bearer")
    private String tokenType;

    @Schema(description = "用户 ID")
    private Long userId;

    @Schema(description = "登录账号")
    private String username;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "头像地址")
    private String avatar;

    /** CUSTOMER / MERCHANT / ADMIN */
    @Schema(description = "角色编码：CUSTOMER / MERCHANT / ADMIN")
    private String role;

    @Schema(description = "角色中文描述")
    private String roleDesc;

    /** 商家 id，仅商家角色有值 */
    @Schema(description = "商家 ID（仅商家角色有值）")
    private Long merchantId;

    /** 店铺名称，仅商家角色有值 */
    @Schema(description = "店铺名称（仅商家角色有值）")
    private String shopName;
}
