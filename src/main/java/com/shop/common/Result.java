package com.shop.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统一接口返回体。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result<T> {

    /** 业务状态码，200 表示成功。 */
    private int code;

    /** 面向用户的提示信息。 */
    private String message;

    /** 实际业务数据。 */
    private T data;

    /** 构造带数据的成功响应。 */
    public static <T> Result<T> success(T data) {
        return new Result<>(200, "操作成功", data);
    }

    /** 构造无数据的成功响应。 */
    public static Result<Void> success() {
        return new Result<>(200, "操作成功", null);
    }

    /** 构造失败响应，由全局异常处理器统一调用。 */
    public static <T> Result<T> failure(int code, String message) {
        return new Result<>(code, message, null);
    }
}
