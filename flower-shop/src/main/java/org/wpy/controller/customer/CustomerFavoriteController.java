package org.wpy.controller.customer;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.wpy.service.FavoriteService;
import org.wpy.util.Result;
import org.wpy.vo.FavoriteItemVO;
import org.wpy.vo.ShopFavoriteVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 顾客：我的收藏（/api/customer/favorite/**）
 * 商品收藏走 /spu/**，店铺收藏走 /shop/**，两者共用 favorite 表。
 */
@Tag(name = "顾客-我的收藏", description = "收藏商品与收藏店铺（商品走 /spu，店铺走 /shop）")
@RestController
@RequestMapping("/customer/favorite")
@RequiredArgsConstructor
public class CustomerFavoriteController {

    private final FavoriteService favoriteService;

    @Operation(summary = "我收藏的商品分页")
    @GetMapping("/spu/page")
    public Result<IPage<FavoriteItemVO>> pageSpu(@RequestParam(defaultValue = "1") int page,
                                                 @RequestParam(defaultValue = "10") int size) {
        return Result.success(favoriteService.pageSpu(page, size));
    }

    @Operation(summary = "收藏商品（重复收藏幂等）")
    @PostMapping("/spu/{spuId}")
    public Result<Void> addSpu(@Parameter(description = "商品 SPU ID") @PathVariable Long spuId) {
        favoriteService.addSpu(spuId);
        return Result.success("收藏成功", null);
    }

    @Operation(summary = "取消收藏商品")
    @DeleteMapping("/spu/{spuId}")
    public Result<Void> cancelSpu(@Parameter(description = "商品 SPU ID") @PathVariable Long spuId) {
        favoriteService.cancelSpu(spuId);
        return Result.success("已取消收藏", null);
    }

    @Operation(summary = "商品详情页初始化收藏状态")
    @GetMapping("/spu/check/{spuId}")
    public Result<Boolean> checkSpu(@Parameter(description = "商品 SPU ID") @PathVariable Long spuId) {
        return Result.success(favoriteService.existsSpu(spuId));
    }

    @Operation(summary = "我收藏的店铺分页")
    @GetMapping("/shop/page")
    public Result<IPage<ShopFavoriteVO>> pageShop(@RequestParam(defaultValue = "1") int page,
                                                  @RequestParam(defaultValue = "10") int size) {
        return Result.success(favoriteService.pageShop(page, size));
    }

    @Operation(summary = "收藏店铺（重复收藏幂等）")
    @PostMapping("/shop/{merchantId}")
    public Result<Void> addShop(@Parameter(description = "店铺 ID（merchant.id）") @PathVariable Long merchantId) {
        favoriteService.addShop(merchantId);
        return Result.success("已收藏店铺", null);
    }

    @Operation(summary = "取消收藏店铺")
    @DeleteMapping("/shop/{merchantId}")
    public Result<Void> cancelShop(@Parameter(description = "店铺 ID（merchant.id）") @PathVariable Long merchantId) {
        favoriteService.cancelShop(merchantId);
        return Result.success("已取消收藏店铺", null);
    }

    @Operation(summary = "店铺页初始化收藏状态")
    @GetMapping("/shop/check/{merchantId}")
    public Result<Boolean> checkShop(@Parameter(description = "店铺 ID（merchant.id）") @PathVariable Long merchantId) {
        return Result.success(favoriteService.existsShop(merchantId));
    }
}
