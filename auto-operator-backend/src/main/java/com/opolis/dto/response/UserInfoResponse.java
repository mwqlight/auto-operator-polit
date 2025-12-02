package com.opolis.dto.response;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户信息响应DTO
 * 
 * @author Auto Operator Team
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserInfoResponse {
    
    /**
     * 用户ID
     */
    private Long id;
    
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 邮箱
     */
    private String email;
    
    /**
     * 昵称
     */
    private String nickname;
    
    /**
     * 头像URL
     */
    private String avatarUrl;
    
    /**
     * 设置头像URL（兼容旧API）
     */
    public void avatar(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }
    
    /**
     * 获取头像URL（兼容旧API）
     */
    public String avatar() {
        return this.avatarUrl;
    }
    
    /**
     * 手机号
     */
    private String phone;
    
    /**
     * 用户状态（0：禁用，1：启用）
     */
    private Integer status;
    
    /**
     * 用户角色
     */
    private List<RoleInfo> roles;
    
    /**
     * 用户权限
     */
    private List<String> permissions;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
    
    /**
     * 最后登录时间
     */
    private LocalDateTime lastLoginTime;
    
    /**
     * 最后登录IP
     */
    private String lastLoginIp;
    
    /**
     * 备注
     */
    private String remark;
    
    /**
     * 角色信息内部类
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RoleInfo {
        /**
         * 角色ID
         */
        private Long id;
        
        /**
         * 角色名称
         */
        private String name;
        
        /**
         * 角色编码
         */
        private String code;
        
        /**
         * 角色描述
         */
        private String description;
    }
}