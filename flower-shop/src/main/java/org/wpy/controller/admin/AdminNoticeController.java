package org.wpy.controller.admin;

import com.baomidou.mybatisplus.core.metadata.IPage;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.wpy.annotation.AdminLog;
import org.wpy.dto.NoticeDTO;
import org.wpy.entity.Notice;
import org.wpy.service.NoticeService;
import org.wpy.util.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 平台管理员：公告管理（/api/admin/notice/**）
 */
@Tag(name = "管理端-公告管理", description = "公告的发布与维护")
@RestController
@RequestMapping("/admin/notice")
@RequiredArgsConstructor
public class AdminNoticeController {

    private final NoticeService noticeService;

    @Operation(summary = "公告分页")
    @GetMapping("/page")
    public Result<IPage<Notice>> page(@RequestParam(defaultValue = "1") int page,
                                      @RequestParam(defaultValue = "10") int size,
                                      @RequestParam(required = false) String keyword,
                                      @RequestParam(required = false) Integer status) {
        return Result.success(noticeService.pageAll(page, size, keyword, status));
    }

    @AdminLog(module = "公告管理", action = "新增公告")
    @Operation(summary = "发布公告")
    @PostMapping
    public Result<Notice> create(@RequestBody @Valid NoticeDTO dto) {
        dto.setId(null);
        return Result.success("公告创建成功", noticeService.create(dto));
    }

    @AdminLog(module = "公告管理", action = "修改公告")
    @Operation(summary = "修改公告")
    @PutMapping
    public Result<Notice> update(@RequestBody @Valid NoticeDTO dto) {
        return Result.success("公告修改成功", noticeService.update(dto));
    }

    @AdminLog(module = "公告管理", action = "删除公告")
    @Operation(summary = "删除公告")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        noticeService.delete(id);
        return Result.success("公告已删除", null);
    }
}
