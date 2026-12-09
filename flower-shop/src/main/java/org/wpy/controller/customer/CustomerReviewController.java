package org.wpy.controller.customer;

import com.baomidou.mybatisplus.core.metadata.IPage;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.wpy.dto.ReviewDTO;
import org.wpy.service.ReviewService;
import org.wpy.util.Result;
import org.wpy.vo.ReviewVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 顾客：商品评价（/api/customer/review/**）
 */
@Tag(name = "顾客-评价", description = "订单完成后的商品评价")
@RestController
@RequestMapping("/customer/review")
@RequiredArgsConstructor
public class CustomerReviewController {

    private final ReviewService reviewService;

    /** 提交评价（订单必须是已完成状态，一条明细只能评一次） */
    @Operation(summary = "提交评价（订单需已完成，一条明细只能评一次）")
    @PostMapping
    public Result<ReviewVO> create(@RequestBody @Valid ReviewDTO dto) {
        return Result.success("评价成功", reviewService.create(dto));
    }

    @Operation(summary = "我的评价分页")
    @GetMapping("/my/page")
    public Result<IPage<ReviewVO>> myPage(@RequestParam(defaultValue = "1") int page,
                                          @RequestParam(defaultValue = "10") int size) {
        return Result.success(reviewService.pageMine(page, size));
    }

    @Operation(summary = "删除评价")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        reviewService.deleteMine(id);
        return Result.success("评价已删除", null);
    }
}
