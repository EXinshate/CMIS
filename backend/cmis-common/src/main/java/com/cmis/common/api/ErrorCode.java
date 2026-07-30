package com.cmis.common.api;

import lombok.Getter;

/**
 * 业务错误码（区间划分）：
 *   1xxx 参数/通用错误
 *   2xxx 鉴权/权限
 *   3xxx 业务模块
 */
@Getter
public enum ErrorCode {

    OK(200, "成功"),

    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或登录已失效"),
    FORBIDDEN(403, "无访问权限"),
    NOT_FOUND(404, "资源不存在"),
    CONFLICT(409, "数据冲突"),

    INTERNAL_ERROR(500, "服务器内部错误"),
    SERVICE_UNAVAILABLE(503, "服务暂不可用"),

    PARAM_INVALID(1001, "参数校验失败"),
    DATA_NOT_FOUND(1002, "数据不存在"),
    DATA_EXISTS(1003, "数据已存在"),

    AUTH_TOKEN_INVALID(2001, "Token 无效"),
    AUTH_TOKEN_EXPIRED(2002, "Token 已过期"),
    AUTH_USER_DISABLED(2003, "账号已被禁用"),

    ACCEPTANCE_STATUS_INVALID(3001, "当前状态不允许此操作"),
    REPORT_NOT_FOUND(3002, "检测报告不存在"),
    SAMPLE_NOT_FOUND(3003, "取样记录不存在");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}