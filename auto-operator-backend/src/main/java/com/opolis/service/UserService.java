package com.opolis.service;

import com.opolis.dto.request.UserLoginRequest;
import com.opolis.dto.request.UserRegisterRequest;
import com.opolis.dto.request.UserUpdateRequest;
import com.opolis.dto.response.UserLoginResponse;
import com.opolis.dto.response.UserInfoResponse;
import com.opolis.dto.response.UserListResponse;
import com.opolis.common.response.PageResponse;
import org.springframework.data.domain.Pageable;

/**
 * 用户服务接口
 * 
 * @author Auto Operator Team
 */
public interface UserService {
    
    /**
     * 用户登录
     */
    UserLoginResponse login(UserLoginRequest request);
    
    /**
     * 用户注册
     */
    void register(UserRegisterRequest request);
    
    /**
     * 用户登出
     */
    void logout(String token);
    
    /**
     * 刷新token
     */
    UserLoginResponse refreshToken(String token);
    
    /**
     * 根据用户名获取用户信息
     */
    UserInfoResponse getUserInfo(String username);
    
    /**
     * 根据ID获取用户信息
     */
    UserInfoResponse getUserInfoById(Long id);
    
    /**
     * 更新用户信息
     */
    void updateUser(Long id, UserUpdateRequest request);
    
    /**
     * 修改密码
     */
    void changePassword(String username, String oldPassword, String newPassword);
    
    /**
     * 重置密码
     */
    void resetPassword(Long id, String newPassword);
    
    /**
     * 启用/禁用用户
     */
    void updateUserStatus(Long id, Integer status);
    
    /**
     * 分页查询用户列表
     */
    PageResponse<UserListResponse> getUserList(String keyword, Integer status, Pageable pageable);
    
    /**
     * 删除用户
     */
    void deleteUser(Long id);
    
    /**
     * 批量删除用户
     */
    void batchDeleteUsers(java.util.List<Long> ids);
    
    /**
     * 加载用户详情（用于Spring Security）
     */
    org.springframework.security.core.userdetails.UserDetails loadUserByUsername(String username);
}