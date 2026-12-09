package org.wpy.util;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.wpy.constant.RoleEnum;
import org.wpy.exception.BusinessException;
import org.wpy.security.LoginUser;

/**
 * 从 SecurityContext 取当前登录用户，业务层统一入口
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static LoginUser currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof LoginUser user)) {
            throw new BusinessException(401, "未登录或登录已失效");
        }
        return user;
    }

    public static Long currentUserId() {
        return currentUser().getUserId();
    }

    public static String currentRole() {
        return currentUser().getRole();
    }

    /** 商家 id，非商家角色直接抛 403，防止业务代码误用 */
    public static Long currentMerchantId() {
        LoginUser user = currentUser();
        if (!RoleEnum.MERCHANT.getCode().equals(user.getRole()) || user.getMerchantId() == null) {
            throw new BusinessException(403, "当前账号不是商家账号");
        }
        return user.getMerchantId();
    }

    public static boolean isAdmin() {
        return RoleEnum.ADMIN.getCode().equals(currentRole());
    }

    public static boolean isMerchant() {
        return RoleEnum.MERCHANT.getCode().equals(currentRole());
    }
}
