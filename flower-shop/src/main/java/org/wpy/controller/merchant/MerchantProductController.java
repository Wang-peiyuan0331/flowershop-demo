package org.wpy.controller.merchant;

import com.baomidou.mybatisplus.core.metadata.IPage;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.wpy.dto.ProductSpuDTO;
import org.wpy.entity.ProductSpu;
import org.wpy.service.ExcelExportService;
import org.wpy.service.ProductService;
import org.wpy.util.Result;
import org.wpy.vo.ProductDetailVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 商家后台：我的商品（/api/merchant/product/**）
 * 所有接口都会按 JWT 中的 merchantId 做店铺数据隔离
 */
@Tag(name = "商家-商品管理", description = "本店商品的增删改查与导出，自动按店铺隔离")
@RestController
@RequestMapping("/merchant/product")
@RequiredArgsConstructor
public class MerchantProductController {

    private final ProductService productService;
    private final ExcelExportService excelExportService;

    @Operation(summary = "商品分页")
    @GetMapping("/page")
    public Result<IPage<ProductSpu>> page(@RequestParam(defaultValue = "1") int page,
                                          @RequestParam(defaultValue = "10") int size,
                                          @RequestParam(required = false) String keyword,
                                          @RequestParam(required = false) Integer status) {
        return Result.success(productService.pageByMerchant(page, size, keyword, status));
    }

    @Operation(summary = "商品详情")
    @GetMapping("/{id}")
    public Result<ProductDetailVO> detail(@PathVariable Long id) {
        return Result.success(productService.detailForMerchant(id));
    }

    @Operation(summary = "新增商品")
    @PostMapping
    public Result<ProductDetailVO> create(@RequestBody @Valid ProductSpuDTO dto) {
        dto.setId(null);
        return Result.success("商品创建成功", productService.createByMerchant(dto));
    }

    @Operation(summary = "修改商品")
    @PutMapping
    public Result<ProductDetailVO> update(@RequestBody @Valid ProductSpuDTO dto) {
        return Result.success("商品修改成功", productService.updateByMerchant(dto));
    }

    @Operation(summary = "上架或下架")
    @PutMapping("/{id}/status")
    public Result<Void> changeStatus(@PathVariable Long id, @RequestParam Integer status) {
        productService.changeStatus(id, status);
        return Result.success(status == 1 ? "商品已上架" : "商品已下架", null);
    }

    @Operation(summary = "删除商品")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        productService.deleteByMerchant(id);
        return Result.success("商品已删除", null);
    }

    /** 商品清单导出 Excel（SPU 维度带规格数与库存汇总） */
    @Operation(summary = "导出商品清单 Excel")
    @GetMapping("/export")
    public void export(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) Integer status,
                       jakarta.servlet.http.HttpServletResponse response) {
        excelExportService.exportMerchantProducts(keyword, status, response);
    }
}
