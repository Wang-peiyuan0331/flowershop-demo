package org.wpy.vo;

import lombok.Data;

import java.time.LocalDateTime;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 管理员用户列表行：不含密码
 */
@Data
@Schema(description = "管理端用户列表项")
public class UserAdminVO {

    @Schema(description = "用户 ID")
    private Long id;

    @Schema(description = "登录账号")
    private String username;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "头像地址")
    private String avatar;

    @Schema(description = "角色：CUSTOMER / MERCHANT / ADMIN")
    private String role;

    @Schema(description = "状态：1 启用，0 禁用")
    private Integer status;

    @Schema(description = "注册时间")
    private LocalDateTime createTime;
}
