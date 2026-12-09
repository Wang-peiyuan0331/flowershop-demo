package org.wpy.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.wpy.vo.AdminDashboardVO;
import org.wpy.vo.MerchantAdminVO;
import org.wpy.vo.MerchantDashboardVO;
import org.wpy.vo.UserAdminVO;

/**
 * 平台后台管理（用户 / 商家 / 看板）
 */
public interface PlatformAdminService {

    IPage<UserAdminVO> pageUsers(int page, int size, String keyword, String role, Integer status);

    /** 启用/禁用用户（不允许禁用 ADMIN 角色） */
    void changeUserStatus(Long userId, Integer status);

    IPage<MerchantAdminVO> pageMerchants(int page, int size, String keyword, Integer status);

    /** 启用/停用店铺 */
    void changeMerchantStatus(Long merchantId, Integer status);

    /** 管理员看板 */
    AdminDashboardVO adminDashboard();

    /** 商家看板（数据全部按本店隔离） */
    MerchantDashboardVO merchantDashboard();
}
