package org.wpy.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 用户表（顾客 / 商家账号 / 管理员共用，靠 role 区分）
 */
@Data
@TableName("`user`")
@Schema(description = "用户（顾客 / 商家账号 / 管理员共用）")
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "用户 ID")
    private Long id;

    /** 登录账号，唯一 */
    @Schema(description = "登录账号（唯一）")
    private String username;

    /** BCrypt 加密后的密码，禁止明文落库 */
    @Schema(description = "BCrypt 加密后的密码，不在接口中返回", hidden = true)
    private String password;

    /** 登录令牌版本：改密后 +1，旧 JWT 立即失效 */
    @Schema(description = "登录令牌版本：改密后 +1，旧 JWT 立即失效")
    private Integer tokenVersion;

    /** 手机号，唯一 */
    @Schema(description = "手机号（唯一）")
    private String phone;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "头像地址")
    private String avatar;

    /** 角色：CUSTOMER 顾客 / MERCHANT 商家 / ADMIN 平台管理员，见 RoleEnum */
    @Schema(description = "角色：CUSTOMER 顾客 / MERCHANT 商家 / ADMIN 平台管理员")
    private String role;

    /** 状态：0 禁用，1 启用 */
    @Schema(description = "状态：0 禁用，1 启用")
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    /** 逻辑删除：0 未删除，1 已删除 */
    @TableLogic
    @TableField("is_deleted")
    @Schema(description = "逻辑删除标记：0 未删除，1 已删除（查询时自动过滤）")
    private Integer isDeleted;
}
