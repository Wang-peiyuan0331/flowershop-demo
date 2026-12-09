package org.wpy.controller.customer;

import com.baomidou.mybatisplus.core.metadata.IPage;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.wpy.dto.AfterSaleDTO;
import org.wpy.service.AfterSaleService;
import org.wpy.util.Result;
import org.wpy.vo.AfterSaleVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 顾客：退款 / 售后（/api/customer/after-sale/**）
 * 当前闭环：发起申请 → 查看进度 → 撤销待处理申请。
 */
@Tag(name = "顾客-退款售后", description = "发起售后、查看进度、撤销待处理申请")
@RestController
@RequestMapping("/customer/after-sale")
@RequiredArgsConstructor
public class CustomerAfterSaleController {

    private final AfterSaleService afterSaleService;

    @Operation(summary = "发起退款 / 售后申请")
    @PostMapping
    public Result<AfterSaleVO> create(@RequestBody @Valid AfterSaleDTO dto) {
        return Result.success("售后申请已提交", afterSaleService.create(dto));
    }

    @Operation(summary = "我的售后分页")
    @GetMapping("/page")
    public Result<IPage<AfterSaleVO>> page(@RequestParam(defaultValue = "1") int page,
                                           @RequestParam(defaultValue = "10") int size) {
        return Result.success(afterSaleService.pageMine(page, size));
    }

    @Operation(summary = "撤销待处理申请")
    @PostMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        afterSaleService.cancelMine(id);
        return Result.success("已撤销售后申请", null);
    }
}
