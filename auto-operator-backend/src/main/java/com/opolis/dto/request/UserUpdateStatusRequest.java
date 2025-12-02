package com.opolis.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotNull;

/**
 * 用户更新状态请求DTO
 * 
 * @author Auto Operator Team
 */
@Schema(description = "用户更新状态请求")
public class UserUpdateStatusRequest {
    
    @NotNull(message = "用户ID不能为空")
    @Schema(description = "用户ID", example = "1")
    private Long id;
    
    @NotNull(message = "状态不能为空")
    @Schema(description = "状态（0：禁用，1：启用）", example = "1")
    private Integer status;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}