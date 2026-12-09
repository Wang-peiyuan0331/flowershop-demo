package org.wpy.controller.customer;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.wpy.dto.CartAddDTO;
import org.wpy.dto.CartUpdateDTO;
import org.wpy.service.CartService;
import org.wpy.util.Result;
import org.wpy.vo.CartItemVO;

import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 顾客：购物车（/api/customer/cart/**）
 */
@Tag(name = "顾客-购物车", description = "购物车增删改查")
@RestController
@RequestMapping("/customer/cart")
@RequiredArgsConstructor
public class CustomerCartController {

    private final CartService cartService;

    @Operation(summary = "购物车列表")
    @GetMapping("/list")
    public Result<List<CartItemVO>> list() {
        return Result.success(cartService.list());
    }

    /** 购物车角标：总件数 */
    @Operation(summary = "购物车总件数（角标）")
    @GetMapping("/count")
    public Result<Integer> count() {
        return Result.success(cartService.count());
    }

    @Operation(summary = "加入购物车")
    @PostMapping("/add")
    public Result<Void> add(@RequestBody @Valid CartAddDTO dto) {
        cartService.add(dto);
        return Result.success("已加入购物车", null);
    }

    @Operation(summary = "修改购买数量")
    @PutMapping
    public Result<Void> updateCount(@RequestBody @Valid CartUpdateDTO dto) {
        cartService.updateCount(dto);
        return Result.success("数量已更新", null);
    }

    @Operation(summary = "移除商品")
    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable Long id) {
        cartService.remove(id);
        return Result.success("已从购物车移除", null);
    }

    @Operation(summary = "清空购物车")
    @DeleteMapping("/clear")
    public Result<Void> clear() {
        cartService.clear();
        return Result.success("购物车已清空", null);
    }
}
