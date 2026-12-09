package org.wpy.util;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 统一返回结果
 * 约定：code=200 成功；401 未登录/失效；403 无权限；400 参数错误；500 业务或系统错误
 */
@Data
@Schema(description = "统一响应结构")
public class Result<T> implements Serializable {

    @Schema(description = "业务状态码：200 成功，400 参数错误，401 未登录/失效，403 无权限，500 业务或系统错误", example = "200")
    private Integer code;

    @Schema(description = "提示信息", example = "操作成功")
    private String msg;

    @Schema(description = "业务数据，失败时为 null")
    private T data;

    /** 时间戳，便于前端排查与链路追踪 */
    @Schema(description = "服务端时间戳（毫秒）", example = "1764900000000")
    private Long timestamp;

    public Result() {
        this.timestamp = System.currentTimeMillis();
    }

    public static <T> Result<T> success() {
        return build(200, "操作成功", null);
    }

    public static <T> Result<T> success(T data) {
        return build(200, "操作成功", data);
    }

    public static <T> Result<T> success(String msg, T data) {
        return build(200, msg, data);
    }

    public static <T> Result<T> fail(String msg) {
        return build(500, msg, null);
    }

    public static <T> Result<T> fail(Integer code, String msg) {
        return build(code, msg, null);
    }

    public static <T> Result<T> unauthorized(String msg) {
        return build(401, msg, null);
    }

    public static <T> Result<T> forbidden(String msg) {
        return build(403, msg, null);
    }

    private static <T> Result<T> build(Integer code, String msg, T data) {
        Result<T> r = new Result<>();
        r.setCode(code);
        r.setMsg(msg);
        r.setData(data);
        return r;
    }
}
