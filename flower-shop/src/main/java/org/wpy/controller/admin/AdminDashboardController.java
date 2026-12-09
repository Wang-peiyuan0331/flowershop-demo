package org.wpy.controller.admin;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.wpy.service.PlatformAdminService;
import org.wpy.util.Result;
import org.wpy.vo.AdminDashboardVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 平台管理员：数据看板（/api/admin/dashboard）
 */
@Tag(name = "管理端-数据看板", description = "平台维度的用户、商品、订单、销售额与图表数据")
@RestController
@RequestMapping("/admin/dashboard")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final PlatformAdminService platformAdminService;

    @Operation(summary = "平台数据看板（用户/商品/订单/销售额/趋势/品类/价格带/商家销售）")
    @GetMapping
    public Result<AdminDashboardVO> dashboard() {
        return Result.success(platformAdminService.adminDashboard());
    }
}
