package org.wpy.controller.merchant;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.wpy.dto.ShopProfileDTO;
import org.wpy.service.MerchantShopService;
import org.wpy.util.Result;
import org.wpy.vo.ShopProfileVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 商家端「店铺设置」（/api/merchant/shop），仅当前商家可读写自己的店铺
 */
@Tag(name = "商家-店铺设置", description = "仅当前商家可读写自己的店铺资料")
@RestController
@RequestMapping("/merchant/shop")
@RequiredArgsConstructor
public class MerchantShopController {

    private final MerchantShopService merchantShopService;

    @Operation(summary = "查询店铺资料")
    @GetMapping
    public Result<ShopProfileVO> getProfile() {
        return Result.success(merchantShopService.getProfile());
    }

    @Operation(summary = "修改店铺资料")
    @PutMapping
    public Result<ShopProfileVO> updateShop(@RequestBody @Valid ShopProfileDTO dto) {
        return Result.success("店铺资料已保存", merchantShopService.updateShop(dto));
    }
}
