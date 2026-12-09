package org.wpy.controller.common;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.wpy.service.CategoryService;
import org.wpy.util.Result;
import org.wpy.vo.CategoryVO;

import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 前台公开接口：分类导航（无需登录）
 */
@Tag(name = "公共-分类", description = "前台分类导航（免登录）")
@RestController
@RequestMapping("/common/category")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    /** 前台分类树（只含启用分类） */
    @Operation(summary = "分类树（仅启用）")
    @GetMapping("/tree")
    public Result<List<CategoryVO>> tree() {
        return Result.success(categoryService.tree(true));
    }

    /** 前台分类平铺列表 */
    @Operation(summary = "分类平铺列表")
    @GetMapping("/list")
    public Result<List<CategoryVO>> list() {
        List<CategoryVO> tree = categoryService.tree(true);
        return Result.success(flatten(tree));
    }

    private List<CategoryVO> flatten(List<CategoryVO> nodes) {
        List<CategoryVO> result = new java.util.ArrayList<>();
        for (CategoryVO node : nodes) {
            CategoryVO copy = new CategoryVO();
            copy.setId(node.getId());
            copy.setParentId(node.getParentId());
            copy.setName(node.getName());
            copy.setSort(node.getSort());
            copy.setStatus(node.getStatus());
            result.add(copy);
            result.addAll(flatten(node.getChildren()));
        }
        return result;
    }
}
