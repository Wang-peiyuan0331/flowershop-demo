package org.wpy.controller.admin;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.wpy.annotation.AdminLog;
import org.wpy.service.PlatformAdminService;
import org.wpy.util.Result;
import org.wpy.vo.MerchantAdminVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 平台管理员：商家管理（/api/admin/merchant/**）
 */
@Tag(name = "管理端-商家管理", description = "商家店铺的查询与启停")
@RestController
@RequestMapping("/admin/merchant")
@RequiredArgsConstructor
public class AdminMerchantController {

    private final PlatformAdminService platformAdminService;

    @Operation(summary = "商家分页列表")
    @GetMapping("/page")
    public Result<IPage<MerchantAdminVO>> page(@RequestParam(defaultValue = "1") int page,
                                               @RequestParam(defaultValue = "10") int size,
                                               @RequestParam(required = false) String keyword,
                                               @RequestParam(required = false) Integer status) {
        return Result.success(platformAdminService.pageMerchants(page, size, keyword, status));
    }

    /** 启用/停用店铺：停用后该商家无法登录，商品前台仍按上下架状态展示 */
    @AdminLog(module = "商家管理", action = "调整店铺状态")
    @Operation(summary = "启用或停用店铺（停用后商家无法登录）")
    @PutMapping("/{id}/status")
    public Result<Void> changeStatus(@PathVariable Long id, @RequestParam Integer status) {
        platformAdminService.changeMerchantStatus(id, status);
        return Result.success(status == 1 ? "店铺已启用" : "店铺已停用", null);
    }
}
