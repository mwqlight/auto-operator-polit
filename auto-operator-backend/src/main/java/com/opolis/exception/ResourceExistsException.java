package com.opolis.exception;

/**
 * 资源已存在异常
 * 
 * @author Auto Operator Team
 */
public class ResourceExistsException extends RuntimeException {
    
    public ResourceExistsException(String message) {
        super(message);
    }
    
    public ResourceExistsException(String message, Throwable cause) {
        super(message, cause);
    }
}