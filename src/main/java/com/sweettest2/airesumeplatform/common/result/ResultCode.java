package com.sweettest2.airesumeplatform.common.result;

import lombok.Getter;

@Getter
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    FAIL(500, "操作失败"),
    PARAM_ERROR(400, "参数错误"),
    UNAUTHORIZED(401, "未登录或token已过期"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),
    SYSTEM_ERROR(500, "系统异常"),

    // 业务错误码 1xxx
    USER_NOT_FOUND(1001, "用户不存在"),
    USER_PASSWORD_ERROR(1002, "密码错误"),
    RESUME_NOT_FOUND(1003, "简历不存在"),
    JD_PARSE_ERROR(1004, "JD解析失败"),
    AI_SERVICE_ERROR(1005, "AI服务调用失败"),
    INTERVIEW_SESSION_NOT_FOUND(1006, "面试会话不存在");

    private final Integer code;
    private final String message;

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
