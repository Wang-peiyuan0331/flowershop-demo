package org.wpy.controller.common;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.wpy.entity.ProductSpu;
import org.wpy.service.ProductService;
import org.wpy.util.Result;
import org.wpy.vo.ProductDetailVO;

import java.math.BigDecimal;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 前台公开接口：商品列表与详情（无需登录）
 */
@Tag(name = "公共-商品", description = "前台商品列表与详情（免登录）")
@RestController
@RequestMapping("/common/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    /**
     * 商品列表（只含上架商品）
     * categoryId 分类；keyword 关键词（匹配名称或描述）；
     * minPrice/maxPrice 价格区间（按该商品最低规格价比较）；sort 支持 price_asc / price_desc
     */
    @Operation(summary = "商品分页（分类 / 关键词 / 价格区间 / 排序）")
    @GetMapping("/page")
    public Result<IPage<ProductSpu>> page(
            @Parameter(description = "页码，从 1 开始") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页条数，默认 12") @RequestParam(defaultValue = "12") int size,
            @Parameter(description = "分类 ID，不传为全部") @RequestParam(required = false) Long categoryId,
            @Parameter(description = "店铺 ID，用于店铺主页只看本店商品") @RequestParam(required = false) Long merchantId,
            @Parameter(description = "关键词，匹配商品名称或描述") @RequestParam(required = false) String keyword,
            @Parameter(description = "最低价（按该商品最低规格价比较）") @RequestParam(required = false) BigDecimal minPrice,
            @Parameter(description = "最高价") @RequestParam(required = false) BigDecimal maxPrice,
            @Parameter(description = "排序：price_asc 价格升序，price_desc 价格降序，不传按默认排序")
            @RequestParam(required = false) String sort) {
        return Result.success(productService.pageOnSale(page, size, categoryId, merchantId, keyword,
                minPrice, maxPrice, sort));
    }

    /** 商品详情（SPU + 全部 SKU，含最低/最高价） */
    @Operation(summary = "商品详情（SPU + 全部 SKU）")
    @GetMapping("/{id}")
    public Result<ProductDetailVO> detail(@Parameter(description = "商品 SPU ID") @PathVariable Long id) {
        return Result.success(productService.detailPublic(id));
    }
}
