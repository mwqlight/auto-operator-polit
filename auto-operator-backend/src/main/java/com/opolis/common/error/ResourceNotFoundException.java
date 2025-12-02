package com.opolis.common.error;

import lombok.Getter;

/**
 * 资源未找到异常
 * 
 * @author Auto Operator Team
 */
@Getter
public class ResourceNotFoundException extends RuntimeException {
    
    private static final long serialVersionUID = 1L;
    
    private final String resource;
    private final String field;
    private final Object value;
    
    public ResourceNotFoundException(String resource, String field, Object value) {
        super(String.format("%s not found with %s : '%s'", resource, field, value));
        this.resource = resource;
        this.field = field;
        this.value = value;
    }
    
    public ResourceNotFoundException(String message) {
        super(message);
        this.resource = null;
        this.field = null;
        this.value = null;
    }
}