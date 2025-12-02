package com.opolis.common.response;

import lombok.Getter;

/**
 * 响应状态码枚举
 * 
 * @author Auto Operator Team
 */
@Getter
public enum ResultCode {
    
    // 通用状态码
    SUCCESS(200, "操作成功"),
    PARAM_ERROR(400, "参数错误"),
    UNAUTHORIZED(401, "未认证"),
    FORBIDDEN(403, "无权限"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不允许"),
    SYSTEM_ERROR(500, "系统异常"),
    
    // 业务错误码 1000-1999
    BUSINESS_ERROR(1000, "业务异常"),
    RESOURCE_NOT_FOUND(1001, "资源不存在"),
    RESOURCE_ALREADY_EXISTS(1002, "资源已存在"),
    OPERATION_NOT_ALLOWED(1003, "操作不允许"),
    
    // 用户相关错误码 2000-2999
    USER_NOT_FOUND(2001, "用户不存在"),
    USER_ALREADY_EXISTS(2002, "用户已存在"),
    PASSWORD_ERROR(2003, "密码错误"),
    USER_DISABLED(2004, "用户已禁用"),
    USER_LOCKED(2005, "用户已锁定"),
    
    // 角色权限相关错误码 3000-3999
    ROLE_NOT_FOUND(3001, "角色不存在"),
    ROLE_ALREADY_EXISTS(3002, "角色已存在"),
    PERMISSION_NOT_FOUND(3003, "权限不存在"),
    PERMISSION_ALREADY_EXISTS(3004, "权限已存在"),
    ROLE_ASSIGN_ERROR(3005, "角色分配失败"),
    
    // 服务器相关错误码 4000-4999
    SERVER_NOT_FOUND(4001, "服务器不存在"),
    SERVER_ALREADY_EXISTS(4002, "服务器已存在"),
    SERVER_CONNECTION_ERROR(4003, "服务器连接失败"),
    SERVER_OPERATION_ERROR(4004, "服务器操作失败"),
    
    // AI助手相关错误码 5000-5999
    AI_SERVICE_ERROR(5001, "AI服务异常"),
    AI_REQUEST_ERROR(5002, "AI请求失败"),
    AI_RESPONSE_ERROR(5003, "AI响应异常"),
    AI_QUOTA_EXCEEDED(5004, "AI配额超限");
    
    private final Integer code;
    private final String message;
    
    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}