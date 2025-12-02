package com.opolis.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户详情响应DTO
 * 
 * @author Auto Operator Team
 */
@Data
@Builder
@Schema(description = "用户详情响应")
public class UserDetailResponse {
    
    @Schema(description = "用户ID", example = "1")
    private Long id;
    
    @Schema(description = "用户名", example = "admin")
    private String username;
    
    @Schema(description = "昵称", example = "管理员")
    private String nickname;
    
    @Schema(description = "邮箱", example = "admin@example.com")
    private String email;
    
    @Schema(description = "手机号", example = "13800138000")
    private String phone;
    
    @Schema(description = "头像", example = "https://example.com/avatar.jpg")
    private String avatar;
    
    @Schema(description = "状态（0：禁用，1：启用）", example = "1")
    private Integer status;
    
    @Schema(description = "备注", example = "系统管理员")
    private String remark;
    
    @Schema(description = "角色列表")
    private List<RoleListResponse> roles;
    
    @Schema(description = "权限编码列表")
    private List<String> permissions;
    
    @Schema(description = "最后登录时间", example = "2023-01-01T00:00:00")
    private LocalDateTime lastLoginTime;
    
    @Schema(description = "最后登录IP", example = "192.168.1.1")
    private String lastLoginIp;
    
    @Schema(description = "创建时间", example = "2023-01-01T00:00:00")
    private LocalDateTime createTime;
    
    @Schema(description = "更新时间", example = "2023-01-01T00:00:00")
    private LocalDateTime updateTime;
}