package org.wpy.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.wpy.entity.AdminOperationLog;
import org.wpy.mapper.AdminOperationLogMapper;
import org.wpy.service.AdminOperationLogService;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminOperationLogServiceImpl implements AdminOperationLogService {

    private final AdminOperationLogMapper logMapper;

    @Override
    public void record(AdminOperationLog entity) {
        try {
            logMapper.insert(entity);
        } catch (Exception e) {
            // 审计日志不能反向影响管理员正在执行的操作
            log.warn("管理员操作日志写入失败：{}", e.getMessage());
        }
    }

    @Override
    public IPage<AdminOperationLog> page(int page, int size, String keyword, String module,
                                         String action, Integer resultStatus,
                                         LocalDateTime startTime, LocalDateTime endTime) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 100);
        String kw = keyword == null || keyword.isBlank() ? null : keyword.trim();

        return logMapper.selectPage(new Page<>(safePage, safeSize),
                Wrappers.<AdminOperationLog>lambdaQuery()
                        .and(kw != null, w -> w
                                .like(AdminOperationLog::getOperatorName, kw)
                                .or().like(AdminOperationLog::getOperatorNickname, kw)
                                .or().like(AdminOperationLog::getAction, kw)
                                .or().like(AdminOperationLog::getRequestUri, kw))
                        .eq(module != null && !module.isBlank(), AdminOperationLog::getModule, module)
                        .eq(action != null && !action.isBlank(), AdminOperationLog::getAction, action)
                        .eq(resultStatus != null, AdminOperationLog::getResultStatus, resultStatus)
                        .ge(startTime != null, AdminOperationLog::getCreateTime, startTime)
                        .le(endTime != null, AdminOperationLog::getCreateTime, endTime)
                        .orderByDesc(AdminOperationLog::getCreateTime)
                        .orderByDesc(AdminOperationLog::getId));
    }
}
