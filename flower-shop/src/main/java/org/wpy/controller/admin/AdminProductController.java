package org.wpy.controller.admin;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.wpy.entity.ProductSpu;
import org.wpy.service.ProductService;
import org.wpy.util.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 平台管理员：全量商品浏览（/api/admin/product/**）
 * 管理员不做商品编辑，只做全局查看与排查
 */
@Tag(name = "管理端-商品浏览", description = "管理员只读浏览全平台商品")
@RestController
@RequestMapping("/admin/product")
@RequiredArgsConstructor
public class AdminProductController {

    private final ProductService productService;

    @Operation(summary = "全量商品分页（只读）")
    @GetMapping("/page")
    public Result<IPage<ProductSpu>> page(@RequestParam(defaultValue = "1") int page,
                                          @RequestParam(defaultValue = "10") int size,
                                          @RequestParam(required = false) Long merchantId,
                                          @RequestParam(required = false) String keyword,
                                          @RequestParam(required = false) Integer status) {
        return Result.success(productService.pageAllForAdmin(page, size, merchantId, keyword, status));
    }
}
