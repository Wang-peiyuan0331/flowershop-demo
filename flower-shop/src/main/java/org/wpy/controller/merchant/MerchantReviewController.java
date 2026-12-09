package org.wpy.controller.merchant;

import com.baomidou.mybatisplus.core.metadata.IPage;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.wpy.dto.ReviewReplyDTO;
import org.wpy.service.ReviewService;
import org.wpy.util.Result;
import org.wpy.vo.ReviewVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 商家：评价管理（/api/merchant/review/**）
 * 只能看到、回复本店商品的评价
 */
@Tag(name = "商家-评价管理", description = "仅查看与回复本店商品的评价")
@RestController
@RequestMapping("/merchant/review")
@RequiredArgsConstructor
public class MerchantReviewController {

    private final ReviewService reviewService;

    /** replyStatus：0 未回复，1 已回复，不传为全部 */
    @Operation(summary = "本店评价分页（可按回复状态筛选）")
    @GetMapping("/page")
    public Result<IPage<ReviewVO>> page(@RequestParam(defaultValue = "1") int page,
                                        @RequestParam(defaultValue = "10") int size,
                                        @RequestParam(required = false) Integer replyStatus) {
        return Result.success(reviewService.pageByMerchant(page, size, replyStatus));
    }

    @Operation(summary = "回复评价")
    @PutMapping("/{id}/reply")
    public Result<Void> reply(@PathVariable Long id, @RequestBody @Valid ReviewReplyDTO dto) {
        reviewService.reply(id, dto.getReply());
        return Result.success("回复成功", null);
    }
}
