package org.wpy.exception;

import lombok.Getter;

/**
 * 业务异常：由 Service 层主动抛出，由全局异常处理器统一转成 Result
 */
@Getter
public class BusinessException extends RuntimeException {

    private final Integer code;

    public BusinessException(String message) {
        super(message);
        this.code = 500;
    }

    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }

    /** 常用快捷方法 */
    public static BusinessException of(String message) {
        return new BusinessException(500, message);
    }

    public static BusinessException badRequest(String message) {
        return new BusinessException(400, message);
    }

    public static BusinessException forbidden(String message) {
        return new BusinessException(403, message);
    }
}
