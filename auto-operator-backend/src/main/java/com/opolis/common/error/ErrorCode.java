package com.opolis.common.error;

/**
 * 错误码枚举
 * 
 * @author Auto Operator Team
 */
public enum ErrorCode {
    
    // 通用错误码
    SUCCESS(200, "操作成功"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未认证"),
    FORBIDDEN(403, "权限不足"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不允许"),
    CONFLICT(409, "资源已存在"),
    SYSTEM_ERROR(500, "系统异常"),
    
    // 业务错误码
    BUSINESS_ERROR(10000, "业务异常"),
    PARAM_ERROR(10001, "参数错误"),
    DATA_NOT_FOUND(10002, "数据不存在"),
    DATA_EXISTS(10003, "数据已存在"),
    
    // 用户相关错误码
    USER_NOT_FOUND(20001, "用户不存在"),
    USER_EXISTS(20002, "用户已存在"),
    USER_DISABLED(20003, "用户已被禁用"),
    PASSWORD_ERROR(20004, "密码错误"),
    PASSWORD_NOT_MATCH(20005, "两次输入的密码不一致"),
    OLD_PASSWORD_ERROR(20006, "原密码错误"),
    
    // 角色相关错误码
    ROLE_NOT_FOUND(30001, "角色不存在"),
    ROLE_EXISTS(30002, "角色已存在"),
    ROLE_HAS_USERS(30003, "角色下存在用户，不能删除"),
    
    // 权限相关错误码
    PERMISSION_NOT_FOUND(40001, "权限不存在"),
    PERMISSION_EXISTS(40002, "权限已存在"),
    PERMISSION_HAS_CHILDREN(40003, "权限下存在子权限，不能删除"),
    
    // 认证相关错误码
    TOKEN_INVALID(50001, "无效的令牌"),
    TOKEN_EXPIRED(50002, "令牌已过期"),
    TOKEN_REFRESH_FAILED(50003, "令牌刷新失败"),
    CAPTCHA_ERROR(50004, "验证码错误"),
    CAPTCHA_EXPIRED(50005, "验证码已过期");
    
    private final int code;
    private final String message;
    
    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
    
    public int getCode() {
        return code;
    }
    
    public String getMessage() {
        return message;
    }
}