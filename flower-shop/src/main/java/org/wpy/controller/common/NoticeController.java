package org.wpy.controller.common;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.wpy.entity.Notice;
import org.wpy.service.NoticeService;
import org.wpy.util.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 前台：公告资讯（无需登录）
 */
@Tag(name = "公共-公告", description = "前台公告资讯（免登录）")
@RestController
@RequestMapping("/common/notice")
@RequiredArgsConstructor
public class NoticeController {

    private final NoticeService noticeService;

    @Operation(summary = "公告分页")
    @GetMapping("/page")
    public Result<IPage<Notice>> page(@RequestParam(defaultValue = "1") int page,
                                      @RequestParam(defaultValue = "10") int size) {
        return Result.success(noticeService.pagePublished(page, size));
    }

    @Operation(summary = "公告详情")
    @GetMapping("/{id}")
    public Result<Notice> detail(@PathVariable Long id) {
        return Result.success(noticeService.detailPublished(id));
    }
}
