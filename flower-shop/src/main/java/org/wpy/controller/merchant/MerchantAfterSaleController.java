package org.wpy.controller.merchant;

import com.baomidou.mybatisplus.core.metadata.IPage;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.wpy.dto.AfterSaleHandleDTO;
import org.wpy.service.AfterSaleService;
import org.wpy.util.Result;
import org.wpy.vo.AfterSaleVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 商家：售后处理（/api/merchant/after-sale/**）
 * 状态机：PENDING → APPROVED → COMPLETED，或 PENDING → REJECTED
 */
@Tag(name = "商家-售后处理", description = "售后状态机：待处理 → 同意 → 完成，或待处理 → 驳回")
@RestController
@RequestMapping("/merchant/after-sale")
@RequiredArgsConstructor
public class MerchantAfterSaleController {

    private final AfterSaleService afterSaleService;

    @Operation(summary = "本店售后分页")
    @GetMapping("/page")
    public Result<IPage<AfterSaleVO>> page(@RequestParam(defaultValue = "1") int page,
                                           @RequestParam(defaultValue = "10") int size,
                                           @RequestParam(required = false) String status) {
        return Result.success(afterSaleService.pageByMerchant(page, size, status));
    }

    @Operation(summary = "同意售后")
    @PutMapping("/{id}/approve")
    public Result<Void> approve(@PathVariable Long id, @RequestBody(required = false) @Valid AfterSaleHandleDTO dto) {
        afterSaleService.approve(id, dto == null ? null : dto.getRemark());
        return Result.success("已同意售后申请", null);
    }

    @Operation(summary = "驳回售后")
    @PutMapping("/{id}/reject")
    public Result<Void> reject(@PathVariable Long id, @RequestBody(required = false) @Valid AfterSaleHandleDTO dto) {
        afterSaleService.reject(id, dto == null ? null : dto.getRemark());
        return Result.success("已驳回售后申请", null);
    }

    @Operation(summary = "完成退款")
    @PutMapping("/{id}/complete")
    public Result<Void> complete(@PathVariable Long id, @RequestBody(required = false) @Valid AfterSaleHandleDTO dto) {
        afterSaleService.completeRefund(id, dto == null ? null : dto.getRemark());
        return Result.success("退款已完成", null);
    }
}
