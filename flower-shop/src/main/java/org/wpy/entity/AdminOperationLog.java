package org.wpy.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 管理员后台操作日志（只增不改，供平台审计与问题追溯）
 */
@Data
@TableName("admin_operation_log")
@Schema(description = "后台操作日志（审计）")
public class AdminOperationLog implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "日志 ID")
    private Long id;

    /** 操作管理员 ID */
    @Schema(description = "操作管理员用户 ID")
    private Long operatorId;

    /** 登录账号快照 */
    @Schema(description = "操作时登录账号快照")
    private String operatorName;

    /** 管理员昵称快照 */
    @Schema(description = "操作时管理员昵称快照")
    private String operatorNickname;

    /** 操作人头像快照 */
    @Schema(description = "操作时管理员头像快照")
    private String operatorAvatar;

    /** 业务模块 */
    @Schema(description = "业务模块，如「分类管理」")
    private String module;

    /** 操作动作 */
    @Schema(description = "操作动作，如「新增」「删除」")
    private String action;

    /** HTTP 方法 */
    @Schema(description = "HTTP 方法")
    private String requestMethod;

    /** 请求路径（含 /api 前缀） */
    @Schema(description = "请求路径（含 /api 前缀）")
    private String requestUri;

    /** 请求参数 JSON（已脱敏、截断） */
    @Schema(description = "请求参数 JSON（已脱敏、截断）")
    private String requestParams;

    /** 1 成功，0 失败 */
    @Schema(description = "执行结果：1 成功，0 失败")
    private Integer resultStatus;

    /** 结果说明或错误信息 */
    @Schema(description = "结果说明或错误信息")
    private String resultMessage;

    /** 客户端 IP */
    @Schema(description = "客户端 IP")
    private String ip;

    /** 接口耗时（毫秒） */
    @Schema(description = "接口耗时（毫秒）")
    private Long durationMs;

    @TableField(fill = FieldFill.INSERT)
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    /** 逻辑删除：0 未删除，1 已删除 */
    @TableLogic
    @TableField("is_deleted")
    @Schema(description = "逻辑删除标记：0 未删除，1 已删除（查询时自动过滤）")
    private Integer isDeleted;
}
