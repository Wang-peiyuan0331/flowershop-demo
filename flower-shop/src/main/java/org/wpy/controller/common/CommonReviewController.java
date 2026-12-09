package org.wpy.controller.common;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.wpy.service.ReviewService;
import org.wpy.util.Result;
import org.wpy.vo.ReviewSummaryVO;
import org.wpy.vo.ReviewVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 前台：商品评价（无需登录）
 */
@Tag(name = "公共-商品评价", description = "商品详情页评价展示（免登录）")
@RestController
@RequestMapping("/common/review")
@RequiredArgsConstructor
public class CommonReviewController {

    private final ReviewService reviewService;

    @Operation(summary = "商品评价分页")
    @GetMapping("/product/{spuId}/page")
    public Result<IPage<ReviewVO>> page(@PathVariable Long spuId,
                                        @RequestParam(defaultValue = "1") int page,
                                        @RequestParam(defaultValue = "10") int size) {
        return Result.success(reviewService.pageBySpu(spuId, page, size));
    }

    /** 评价汇总：数量、平均分、好评率、星级分布 */
    @Operation(summary = "评价汇总（数量 / 平均分 / 好评率 / 星级分布）")
    @GetMapping("/product/{spuId}/summary")
    public Result<ReviewSummaryVO> summary(@PathVariable Long spuId) {
        return Result.success(reviewService.summary(spuId));
    }
}
