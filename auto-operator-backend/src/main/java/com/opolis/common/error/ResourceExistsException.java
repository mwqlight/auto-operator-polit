package com.opolis.common.error;

import com.opolis.common.response.ResultCode;
import lombok.Getter;

/**
 * 资源已存在异常
 * 
 * @author Auto Operator Team
 */
@Getter
public class ResourceExistsException extends RuntimeException {
    
    private static final long serialVersionUID = 1L;
    
    private final Integer code;
    
    public ResourceExistsException(String message) {
        super(message);
        this.code = ResultCode.RESOURCE_ALREADY_EXISTS.getCode();
    }
    
    public ResourceExistsException(Integer code, String message) {
        super(message);
        this.code = code;
    }
    
    public ResourceExistsException(ResultCode resultCode) {
        super(resultCode.getMessage());
        this.code = resultCode.getCode();
    }
    
    public ResourceExistsException(String message, Throwable cause) {
        super(message, cause);
        this.code = ResultCode.RESOURCE_ALREADY_EXISTS.getCode();
    }
}