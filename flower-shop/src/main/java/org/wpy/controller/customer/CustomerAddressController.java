package org.wpy.controller.customer;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.wpy.dto.AddressDTO;
import org.wpy.entity.Address;
import org.wpy.service.AddressService;
import org.wpy.util.Result;

import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 顾客：收货地址簿（/api/customer/address/**）
 */
@Tag(name = "顾客-收货地址", description = "收货地址簿，仅操作本人地址")
@RestController
@RequestMapping("/customer/address")
@RequiredArgsConstructor
public class CustomerAddressController {

    private final AddressService addressService;

    @Operation(summary = "地址列表")
    @GetMapping("/list")
    public Result<List<Address>> list() {
        return Result.success(addressService.listMine());
    }

    @Operation(summary = "地址详情")
    @GetMapping("/{id}")
    public Result<Address> detail(@PathVariable Long id) {
        return Result.success(addressService.detailMine(id));
    }

    @Operation(summary = "新增地址")
    @PostMapping
    public Result<Address> create(@RequestBody @Valid AddressDTO dto) {
        return Result.success("地址新增成功", addressService.create(dto));
    }

    @Operation(summary = "修改地址")
    @PutMapping
    public Result<Address> update(@RequestBody @Valid AddressDTO dto) {
        return Result.success("地址修改成功", addressService.update(dto));
    }

    @Operation(summary = "删除地址")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        addressService.delete(id);
        return Result.success("地址已删除", null);
    }

    @Operation(summary = "设为默认地址")
    @PutMapping("/{id}/default")
    public Result<Void> setDefault(@PathVariable Long id) {
        addressService.setDefault(id);
        return Result.success("已设为默认地址", null);
    }
}
