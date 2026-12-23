package com.anmo.user.common;

/**
 * 业务错误码（HTTP 状态统一 200，由 code 区分）。
 */
public final class ErrorCode {

    /** 参数错误 */
    public static final int BAD_REQUEST = 40000;
    /** 未登录 / token 无效 */
    public static final int UNAUTHORIZED = 40100;
    /** 无权访问该资源 */
    public static final int FORBIDDEN = 40300;
    /** 资源不存在 */
    public static final int NOT_FOUND = 40400;
    /** 通用业务失败 */
    public static final int BIZ_ERROR = 50000;

    private ErrorCode() {
    }
}
