package com.opolis.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 权限列表响应DTO
 * 
 * @author Auto Operator Team
 */
@Data
@Builder
@Schema(description = "权限列表响应")
public class PermissionListResponse {
    
    @Schema(description = "权限ID", example = "1")
    private Long id;
    
    @Schema(description = "权限名称", example = "用户管理")
    private String name;
    
    @Schema(description = "权限编码", example = "user:manage")
    private String code;
    
    @Schema(description = "权限描述", example = "用户管理权限")
    private String description;
    
    @Schema(description = "权限类型（1：菜单，2：按钮）", example = "1")
    private Integer type;
    
    @Schema(description = "父权限ID", example = "0")
    private Long parentId;
    
    @Schema(description = "路由路径", example = "/user")
    private String path;
    
    @Schema(description = "组件路径", example = "user/index")
    private String component;
    
    @Schema(description = "图标", example = "user")
    private String icon;
    
    @Schema(description = "排序", example = "1")
    private Integer sort;
    
    @Schema(description = "状态（0：禁用，1：启用）", example = "1")
    private Integer status;
    
    @Schema(description = "子权限列表")
    private List<PermissionListResponse> children;
    
    @Schema(description = "创建时间", example = "2023-01-01T00:00:00")
    private LocalDateTime createTime;
    
    @Schema(description = "更新时间", example = "2023-01-01T00:00:00")
    private LocalDateTime updateTime;
}