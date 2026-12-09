package org.wpy.controller.admin;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.wpy.annotation.AdminLog;
import org.wpy.service.PlatformAdminService;
import org.wpy.util.Result;
import org.wpy.vo.UserAdminVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 平台管理员：用户管理（/api/admin/user/**）
 */
@Tag(name = "管理端-用户管理", description = "顾客与商家账号的查询与启禁")
@RestController
@RequestMapping("/admin/user")
@RequiredArgsConstructor
public class AdminUserController {

    private final PlatformAdminService platformAdminService;

    @Operation(summary = "用户分页（可按角色 / 关键词 / 状态筛选）")
    @GetMapping("/page")
    public Result<IPage<UserAdminVO>> page(@RequestParam(defaultValue = "1") int page,
                                           @RequestParam(defaultValue = "10") int size,
                                           @RequestParam(required = false) String keyword,
                                           @RequestParam(required = false) String role,
                                           @RequestParam(required = false) Integer status) {
        return Result.success(platformAdminService.pageUsers(page, size, keyword, role, status));
    }

    /** 启用/禁用账号（管理员账号不可禁用） */
    @AdminLog(module = "用户管理", action = "调整用户状态")
    @Operation(summary = "启用或禁用账号（管理员不可禁用）")
    @PutMapping("/{id}/status")
    public Result<Void> changeStatus(@PathVariable Long id, @RequestParam Integer status) {
        platformAdminService.changeUserStatus(id, status);
        return Result.success(status == 1 ? "账号已启用" : "账号已禁用", null);
    }
}
