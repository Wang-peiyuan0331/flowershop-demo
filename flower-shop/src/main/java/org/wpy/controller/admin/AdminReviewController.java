package org.wpy.controller.admin;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.wpy.service.ReviewService;
import org.wpy.util.Result;
import org.wpy.vo.ReviewVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 平台管理员：评价监管（/api/admin/review/**）
 */
@Tag(name = "管理端-评价监管", description = "查看全平台评价")
@RestController
@RequestMapping("/admin/review")
@RequiredArgsConstructor
public class AdminReviewController {

    private final ReviewService reviewService;

    @Operation(summary = "全平台评价分页")
    @GetMapping("/page")
    public Result<IPage<ReviewVO>> page(@RequestParam(defaultValue = "1") int page,
                                        @RequestParam(defaultValue = "10") int size,
                                        @RequestParam(required = false) String keyword,
                                        @RequestParam(required = false) Integer rating) {
        return Result.success(reviewService.pageForAdmin(page, size, keyword, rating));
    }
}
