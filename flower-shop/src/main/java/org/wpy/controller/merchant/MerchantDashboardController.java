package org.wpy.controller.merchant;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.wpy.service.PlatformAdminService;
import org.wpy.util.Result;
import org.wpy.vo.MerchantDashboardVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 商家：数据看板（/api/merchant/dashboard），数据自动按本店隔离
 */
@Tag(name = "商家-数据看板", description = "本店经营数据（自动按店铺隔离）")
@RestController
@RequestMapping("/merchant/dashboard")
@RequiredArgsConstructor
public class MerchantDashboardController {

    private final PlatformAdminService platformAdminService;

    @Operation(summary = "本店数据看板")
    @GetMapping
    public Result<MerchantDashboardVO> dashboard() {
        return Result.success(platformAdminService.merchantDashboard());
    }
}
