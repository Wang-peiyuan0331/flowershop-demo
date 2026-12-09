package org.wpy.controller.admin;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.wpy.annotation.AdminLog;
import org.wpy.dto.BannerDTO;
import org.wpy.entity.Banner;
import org.wpy.service.BannerService;
import org.wpy.util.Result;

import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 平台管理员：首页轮播图管理（/api/admin/banner/**）
 */
@Tag(name = "管理端-轮播图", description = "首页轮播图的增删改查")
@RestController
@RequestMapping("/admin/banner")
@RequiredArgsConstructor
public class AdminBannerController {

    private final BannerService bannerService;

    @Operation(summary = "轮播图列表")
    @GetMapping("/list")
    public Result<List<Banner>> list() {
        return Result.success(bannerService.listAll());
    }

    @AdminLog(module = "轮播图管理", action = "新增轮播图")
    @Operation(summary = "新增轮播图")
    @PostMapping
    public Result<Banner> create(@RequestBody @Valid BannerDTO dto) {
        dto.setId(null);
        return Result.success("轮播图创建成功", bannerService.create(dto));
    }

    @AdminLog(module = "轮播图管理", action = "修改轮播图")
    @Operation(summary = "修改轮播图")
    @PutMapping
    public Result<Banner> update(@RequestBody @Valid BannerDTO dto) {
        return Result.success("轮播图修改成功", bannerService.update(dto));
    }

    @AdminLog(module = "轮播图管理", action = "删除轮播图")
    @Operation(summary = "删除轮播图")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        bannerService.delete(id);
        return Result.success("轮播图已删除", null);
    }
}
