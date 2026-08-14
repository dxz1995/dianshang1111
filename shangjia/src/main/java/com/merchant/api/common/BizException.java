package com.merchant.api.common;

import lombok.Getter;

/**
 * 业务异常，由 GlobalExceptionHandler 统一处理
 */
@Getter
public class BizException extends RuntimeException {

    private final int code;

    public BizException(int code, String message) {
        super(message);
        this.code = code;
    }

    public BizException(String message) {
        super(message);
        this.code = 400;
    }

    /** 资源不存在 */
    public static BizException notFound(String message) {
        return new BizException(404, message);
    }

    /** 无权操作 */
    public static BizException forbidden(String message) {
        return new BizException(403, message);
    }

    /** 参数/业务校验不通过 */
    public static BizException badRequest(String message) {
        return new BizException(400, message);
    }
}
