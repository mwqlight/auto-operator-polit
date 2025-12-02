package com.opolis.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 权限详情响应DTO
 * 
 * @author Auto Operator Team
 */
@Data
@Builder
@Schema(description = "权限详情响应")
public class PermissionDetailResponse {
    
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
    
    @Schema(description = "父权限名称", example = "系统管理")
    private String parentName;
    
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
    
    @Schema(description = "层级", example = "1")
    private Integer level;
    
    @Schema(description = "子权限数量", example = "3")
    private Integer childCount;
    
    @Schema(description = "子权限列表")
    private List<PermissionListResponse> children;
    
    @Schema(description = "角色数量", example = "5")
    private Integer roleCount;
    
    @Schema(description = "创建时间", example = "2023-01-01T00:00:00")
    private LocalDateTime createTime;
    
    @Schema(description = "更新时间", example = "2023-01-01T00:00:00")
    private LocalDateTime updateTime;
    
    // 手动添加 builder 方法，解决 Lombok 注解处理器问题
    public static PermissionDetailResponseBuilder builder() {
        return new PermissionDetailResponseBuilder();
    }
    
    public static class PermissionDetailResponseBuilder {
        private Long id;
        private String name;
        private String code;
        private String description;
        private Integer type;
        private Long parentId;
        private String parentName;
        private String path;
        private String component;
        private String icon;
        private Integer sort;
        private Integer status;
        private Integer level;
        private Integer childCount;
        private List<PermissionListResponse> children;
        private Integer roleCount;
        private LocalDateTime createTime;
        private LocalDateTime updateTime;
        
        public PermissionDetailResponseBuilder id(Long id) {
            this.id = id;
            return this;
        }
        
        public PermissionDetailResponseBuilder name(String name) {
            this.name = name;
            return this;
        }
        
        public PermissionDetailResponseBuilder code(String code) {
            this.code = code;
            return this;
        }
        
        public PermissionDetailResponseBuilder description(String description) {
            this.description = description;
            return this;
        }
        
        public PermissionDetailResponseBuilder type(Integer type) {
            this.type = type;
            return this;
        }
        
        public PermissionDetailResponseBuilder parentId(Long parentId) {
            this.parentId = parentId;
            return this;
        }
        
        public PermissionDetailResponseBuilder parentName(String parentName) {
            this.parentName = parentName;
            return this;
        }
        
        public PermissionDetailResponseBuilder path(String path) {
            this.path = path;
            return this;
        }
        
        public PermissionDetailResponseBuilder component(String component) {
            this.component = component;
            return this;
        }
        
        public PermissionDetailResponseBuilder icon(String icon) {
            this.icon = icon;
            return this;
        }
        
        public PermissionDetailResponseBuilder sort(Integer sort) {
            this.sort = sort;
            return this;
        }
        
        public PermissionDetailResponseBuilder status(Integer status) {
            this.status = status;
            return this;
        }
        
        public PermissionDetailResponseBuilder level(Integer level) {
            this.level = level;
            return this;
        }
        
        public PermissionDetailResponseBuilder childCount(Integer childCount) {
            this.childCount = childCount;
            return this;
        }
        
        public PermissionDetailResponseBuilder children(List<PermissionListResponse> children) {
            this.children = children;
            return this;
        }
        
        public PermissionDetailResponseBuilder roleCount(Integer roleCount) {
            this.roleCount = roleCount;
            return this;
        }
        
        public PermissionDetailResponseBuilder createTime(LocalDateTime createTime) {
            this.createTime = createTime;
            return this;
        }
        
        public PermissionDetailResponseBuilder updateTime(LocalDateTime updateTime) {
            this.updateTime = updateTime;
            return this;
        }
        
        public PermissionDetailResponse build() {
            PermissionDetailResponse response = new PermissionDetailResponse();
            response.id = this.id;
            response.name = this.name;
            response.code = this.code;
            response.description = this.description;
            response.type = this.type;
            response.parentId = this.parentId;
            response.parentName = this.parentName;
            response.path = this.path;
            response.component = this.component;
            response.icon = this.icon;
            response.sort = this.sort;
            response.status = this.status;
            response.level = this.level;
            response.childCount = this.childCount;
            response.children = this.children;
            response.roleCount = this.roleCount;
            response.createTime = this.createTime;
            response.updateTime = this.updateTime;
            return response;
        }
    }
}