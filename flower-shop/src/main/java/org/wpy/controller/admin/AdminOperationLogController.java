package org.wpy.controller.admin;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.wpy.entity.AdminOperationLog;
import org.wpy.service.AdminOperationLogService;
import org.wpy.util.Result;

import java.time.LocalDateTime;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 平台管理员：后台操作日志（/api/admin/operation-log/**）
 */
@Tag(name = "管理端-操作日志", description = "后台写操作审计日志（含操作人头像快照）")
@RestController
@RequestMapping("/admin/operation-log")
@RequiredArgsConstructor
public class AdminOperationLogController {

    private final AdminOperationLogService adminOperationLogService;

    @Operation(summary = "操作日志分页（可按操作人 / 模块 / 结果 / 时间筛选）")
    @GetMapping("/page")
    public Result<IPage<AdminOperationLog>> page(
            @Parameter(description = "页码，从 1 开始") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页条数，默认 10") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "关键词：匹配操作人账号 / 昵称 / 模块 / 动作") @RequestParam(required = false) String keyword,
            @Parameter(description = "模块，如「分类管理」「用户管理」") @RequestParam(required = false) String module,
            @Parameter(description = "动作，如「新增」「删除」「修改」") @RequestParam(required = false) String action,
            @Parameter(description = "结果：1 成功，0 失败") @RequestParam(required = false) Integer resultStatus,
            @Parameter(description = "开始时间，格式 yyyy-MM-dd HH:mm:ss") @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @Parameter(description = "结束时间，格式 yyyy-MM-dd HH:mm:ss") @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        return Result.success(adminOperationLogService.page(
                page, size, keyword, module, action, resultStatus, startTime, endTime));
    }
}
