package org.wpy.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 个人资料修改（顾客 / 商家 / 管理员共用）
 * 只允许修改昵称、手机号、头像，账号与角色不可改
 */
@Data
@Schema(description = "个人资料修改入参（三种角色共用）")
public class ProfileUpdateDTO {

    @Size(max = 50, message = "昵称最多 50 个字符")
    @Schema(description = "昵称，留空则回落为登录账号")
    private String nickname;

    /** 允许清空（传空串），传值时必须是 11 位手机号 */
    @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "手机号格式不正确")
    @Schema(description = "手机号，可留空")
    private String phone;

    /** 头像地址：上传接口返回的相对路径或完整 URL，最多 500 字符 */
    @Size(max = 500, message = "头像地址过长")
    @Schema(description = "头像地址，留空恢复默认首字头像")
    private String avatar;
}
