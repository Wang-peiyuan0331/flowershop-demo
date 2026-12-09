package org.wpy.security;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 登录用户上下文对象，由 JWT 解析后放入 SecurityContext，
 * 业务层通过 SecurityUtils 获取，避免到处解析 token。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginUser implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long userId;

    private String username;

    /** CUSTOMER / MERCHANT / ADMIN */
    private String role;

    /** 商家 id，仅商家角色有值 */
    private Long merchantId;
}
