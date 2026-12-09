package org.wpy.controller.common;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.wpy.service.ShopService;
import org.wpy.util.Result;
import org.wpy.vo.ShopDetailVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 前台公开接口：店铺主页（无需登录）
 */
@Tag(name = "公共-店铺", description = "前台店铺主页信息（免登录）")
@RestController
@RequestMapping("/common/shop")
@RequiredArgsConstructor
public class ShopController {

    private final ShopService shopService;

    @Operation(summary = "店铺主页信息")
    @GetMapping("/{merchantId}")
    public Result<ShopDetailVO> detail(
            @Parameter(description = "店铺 ID（merchant.id，可从商品详情 merchantId 获得）")
            @PathVariable Long merchantId) {
        return Result.success(shopService.detail(merchantId));
    }
}
