package org.wpy.constant;

import lombok.Getter;

/**
 * 角色枚举，对应 user.role 字段（varchar），JWT 中 role 声明取值与此一致
 */
@Getter
public enum RoleEnum {

    CUSTOMER("CUSTOMER", "顾客"),
    MERCHANT("MERCHANT", "商家"),
    ADMIN("ADMIN", "平台管理员");

    private final String code;
    private final String desc;

    RoleEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /** 根据 code 取枚举，找不到返回 null */
    public static RoleEnum of(String code) {
        for (RoleEnum role : values()) {
            if (role.code.equals(code)) {
                return role;
            }
        }
        return null;
    }

    /** 是否为合法角色编码 */
    public static boolean isValid(String code) {
        return of(code) != null;
    }
}
