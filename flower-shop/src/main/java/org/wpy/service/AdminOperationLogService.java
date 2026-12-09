package org.wpy.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.wpy.entity.AdminOperationLog;

import java.time.LocalDateTime;

/**
 * 管理员后台操作日志：写入与查询
 */
public interface AdminOperationLogService {

    /** 记录一条操作日志；失败只输出告警，不影响原业务 */
    void record(AdminOperationLog log);

    /** 管理员日志分页；筛选条件均可为空 */
    IPage<AdminOperationLog> page(int page, int size, String keyword, String module,
                                  String action, Integer resultStatus,
                                  LocalDateTime startTime, LocalDateTime endTime);
}
