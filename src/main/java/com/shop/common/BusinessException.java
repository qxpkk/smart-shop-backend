package com.shop.common;

import lombok.Getter;

/**
 * 可预期的业务异常，由全局异常处理器统一转换为响应体。
 */
@Getter
public class BusinessException extends RuntimeException {

    /** 业务错误码，默认 400。 */
    private final int code;

    /** 使用默认 400 错误码创建业务异常。 */
    public BusinessException(String message) {
        this(400, message);
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
}
