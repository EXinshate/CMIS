package com.cmis.common.api;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 统一接口返回结构。
 *
 * @param <T> 数据类型
 */
@Data
@NoArgsConstructor
public class Result<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 状态码：200 成功 */
    public static final int CODE_SUCCESS = 200;
    /** 状态码：500 业务失败 */
    public static final int CODE_FAIL = 500;
    /** 状态码：401 未登录 */
    public static final int CODE_UNAUTHORIZED = 401;
    /** 状态码：403 无权限 */
    public static final int CODE_FORBIDDEN = 403;

    private int code;
    private String message;
    private T data;
    private long timestamp = System.currentTimeMillis();

    public Result(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public static <T> Result<T> success() {
        return new Result<>(CODE_SUCCESS, "操作成功", null);
    }

    public static <T> Result<T> success(T data) {
        return new Result<>(CODE_SUCCESS, "操作成功", data);
    }

    public static <T> Result<T> success(String message, T data) {
        return new Result<>(CODE_SUCCESS, message, data);
    }

    public static <T> Result<T> fail(String message) {
        return new Result<>(CODE_FAIL, message, null);
    }

    public static <T> Result<T> fail(int code, String message) {
        return new Result<>(code, message, null);
    }
}