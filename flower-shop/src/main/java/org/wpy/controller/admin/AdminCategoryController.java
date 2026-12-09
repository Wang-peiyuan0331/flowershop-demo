package org.wpy.controller.admin;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.wpy.annotation.AdminLog;
import org.wpy.dto.CategoryDTO;
import org.wpy.service.CategoryService;
import org.wpy.util.Result;
import org.wpy.vo.CategoryVO;

import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 平台管理员：分类管理（/api/admin/category/**）
 * 分类由平台统一维护，商家只能引用，不能增删改
 */
@Tag(name = "管理端-分类管理", description = "平台统一维护分类，商家只能引用")
@RestController
@RequestMapping("/admin/category")
@RequiredArgsConstructor
public class AdminCategoryController {

    private final CategoryService categoryService;

    @Operation(summary = "分类列表")
    @GetMapping("/list")
    public Result<List<CategoryVO>> list() {
        return Result.success(categoryService.listAll());
    }

    @Operation(summary = "分类树")
    @GetMapping("/tree")
    public Result<List<CategoryVO>> tree() {
        return Result.success(categoryService.tree(false));
    }

    @AdminLog(module = "分类管理", action = "新增分类")
    @Operation(summary = "新增分类")
    @PostMapping
    public Result<CategoryVO> create(@RequestBody @Valid CategoryDTO dto) {
        dto.setId(null);
        return Result.success("分类创建成功", categoryService.create(dto));
    }

    @AdminLog(module = "分类管理", action = "修改分类")
    @Operation(summary = "修改分类")
    @PutMapping
    public Result<CategoryVO> update(@RequestBody @Valid CategoryDTO dto) {
        return Result.success("分类修改成功", categoryService.update(dto));
    }

    @AdminLog(module = "分类管理", action = "删除分类")
    @Operation(summary = "删除分类")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return Result.success("分类删除成功", null);
    }
}
