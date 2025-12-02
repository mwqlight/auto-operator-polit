package com.opolis.service;

import com.opolis.dto.request.LoginRequest;
import com.opolis.dto.response.LoginResponse;
import com.opolis.dto.response.UserInfoResponse;

/**
 * 认证服务接口
 * 
 * @author Auto Operator Team
 */
public interface AuthService {

    /**
     * 用户登录
     * 
     * @param request 登录请求
     * @return 登录响应
     */
    LoginResponse login(LoginRequest request);

    /**
     * 用户登出
     * 
     * @param token 令牌
     */
    void logout(String token);

    /**
     * 刷新令牌
     * 
     * @param refreshToken 刷新令牌
     * @return 登录响应
     */
    LoginResponse refreshToken(String refreshToken);

    /**
     * 获取当前用户信息
     * 
     * @param token 令牌
     * @return 用户信息响应
     */
    UserInfoResponse getCurrentUser(String token);

    /**
     * 验证令牌
     * 
     * @param token 令牌
     * @return 是否有效
     */
    boolean validateToken(String token);

    /**
     * 获取令牌中的用户名
     * 
     * @param token 令牌
     * @return 用户名
     */
    String getUsernameFromToken(String token);
}