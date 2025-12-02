package com.opolis.common.response;

import lombok.Data;

/**
 * 统一API响应结果
 * 
 * @author Auto Operator Team
 */
@Data
public class ApiResult<T> {
    
    /**
     * 状态码
     */
    private Integer code;
    
    /**
     * 响应消息
     */
    private String message;
    
    /**
     * 响应数据
     */
    private T data;
    
    /**
     * 时间戳
     */
    private Long timestamp;
    
    public ApiResult() {
        this.timestamp = System.currentTimeMillis();
    }
    
    public ApiResult(Integer code, String message) {
        this();
        this.code = code;
        this.message = message;
    }
    
    public ApiResult(Integer code, String message, T data) {
        this(code, message);
        this.data = data;
    }
    
    /**
     * 成功响应
     */
    public static <T> ApiResult<T> success() {
        return new ApiResult<>(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMessage());
    }
    
    /**
     * 成功响应（带数据）
     */
    public static <T> ApiResult<T> success(T data) {
        return new ApiResult<>(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMessage(), data);
    }
    
    /**
     * 成功响应（自定义消息）
     */
    public static <T> ApiResult<T> success(String message, T data) {
        return new ApiResult<>(ResultCode.SUCCESS.getCode(), message, data);
    }
    
    /**
     * 失败响应（默认错误码）
     */
    public static <T> ApiResult<T> failed() {
        return new ApiResult<>(ResultCode.SYSTEM_ERROR.getCode(), ResultCode.SYSTEM_ERROR.getMessage());
    }
    
    /**
     * 失败响应（自定义消息）
     */
    public static <T> ApiResult<T> failed(String message) {
        return new ApiResult<>(ResultCode.SYSTEM_ERROR.getCode(), message);
    }
    
    /**
     * 失败响应（自定义错误码和消息）
     */
    public static <T> ApiResult<T> failed(Integer code, String message) {
        return new ApiResult<>(code, message);
    }
    
    /**
     * 失败响应（使用ResultCode）
     */
    public static <T> ApiResult<T> failed(ResultCode resultCode) {
        return new ApiResult<>(resultCode.getCode(), resultCode.getMessage());
    }
    
    /**
     * 判断响应是否成功
     */
    public boolean isSuccess() {
        return ResultCode.SUCCESS.getCode().equals(this.code);
    }
}