package org.wpy.controller.common;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.wpy.entity.Banner;
import org.wpy.service.BannerService;
import org.wpy.util.Result;

import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 前台：首页轮播图（无需登录）
 */
@Tag(name = "公共-轮播图", description = "前台首页轮播图（免登录）")
@RestController
@RequestMapping("/common/banner")
@RequiredArgsConstructor
public class BannerController {

    private final BannerService bannerService;

    @Operation(summary = "首页轮播图列表")
    @GetMapping("/list")
    public Result<List<Banner>> list() {
        return Result.success(bannerService.listEnabled());
    }
}
