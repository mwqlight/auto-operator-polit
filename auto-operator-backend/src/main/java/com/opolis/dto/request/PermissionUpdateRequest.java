package com.opolis.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 权限更新请求DTO
 * 
 * @author Auto Operator Team
 */
@Schema(description = "权限更新请求")
public class PermissionUpdateRequest {
    
    @NotNull(message = "权限ID不能为空")
    @Schema(description = "权限ID", example = "1")
    private Long id;
    
    @NotBlank(message = "权限名称不能为空")
    @Size(max = 50, message = "权限名称长度不能超过50个字符")
    @Schema(description = "权限名称", example = "用户管理")
    private String name;
    
    @NotBlank(message = "权限编码不能为空")
    @Size(max = 100, message = "权限编码长度不能超过100个字符")
    @Schema(description = "权限编码", example = "user:manage")
    private String code;
    
    @Size(max = 200, message = "权限描述长度不能超过200个字符")
    @Schema(description = "权限描述", example = "用户管理权限")
    private String description;
    
    @NotNull(message = "权限类型不能为空")
    @Schema(description = "权限类型（1：菜单，2：按钮）", example = "1")
    private Integer type;
    
    @Schema(description = "父权限ID", example = "0")
    private Long parentId;
    
    @Size(max = 200, message = "路由路径长度不能超过200个字符")
    @Schema(description = "路由路径", example = "/user")
    private String path;
    
    @Size(max = 200, message = "组件路径长度不能超过200个字符")
    @Schema(description = "组件路径", example = "user/index")
    private String component;
    
    @Size(max = 50, message = "图标长度不能超过50个字符")
    @Schema(description = "图标", example = "user")
    private String icon;
    
    @Schema(description = "排序", example = "1")
    private Integer sort;
    
    @Schema(description = "状态（0：禁用，1：启用）", example = "1")
    private Integer status;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getComponent() {
        return component;
    }

    public void setComponent(String component) {
        this.component = component;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public Integer getSort() {
        return sort;
    }

    public void setSort(Integer sort) {
        this.sort = sort;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}