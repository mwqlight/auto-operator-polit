package com.opolis.service.impl;

import com.opolis.common.error.ResourceNotFoundException;
import com.opolis.common.response.ResultCode;
import com.opolis.dto.request.LoginRequest;
import com.opolis.dto.response.LoginResponse;
import com.opolis.dto.response.UserInfoResponse;
import com.opolis.entity.Role;
import com.opolis.entity.User;
import com.opolis.repository.RoleRepository;
import com.opolis.repository.UserRepository;
import com.opolis.service.AuthService;
import com.opolis.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 认证服务实现类
 * 
 * @author Auto Operator Team
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final JwtUtil jwtUtil;
    private final RedisTemplate<String, Object> redisTemplate;

    @Value("${jwt.expiration}")
    private Long jwtExpiration;

    @Value("${jwt.refresh-expiration}")
    private Long refreshExpiration;

    @Override
    public LoginResponse login(LoginRequest request) {
        try {
            // 认证用户
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

            // 获取用户信息
            User user = userRepository.findByUsername(request.getUsername())
                    .orElseThrow(() -> new ResourceNotFoundException("用户不存在"));

            // 检查用户状态
            if (user.getStatus() == 0) {
                throw new BadCredentialsException("用户已被禁用");
            }

            // 生成JWT令牌
            String accessToken = jwtUtil.generateToken(user.getUsername());
            String refreshToken = jwtUtil.generateRefreshToken(user.getUsername());

            // 存储刷新令牌到Redis
            String refreshTokenKey = "refresh_token:" + user.getUsername();
            redisTemplate.opsForValue().set(refreshTokenKey, refreshToken, refreshExpiration, TimeUnit.SECONDS);

            // 更新最后登录时间和IP
            user.setLastLoginTime(LocalDateTime.now());
            // 这里可以从请求中获取IP地址，简化处理
            user.setLastLoginIp("127.0.0.1");
            userRepository.save(user);

            // 获取用户角色和权限
            List<Role> roles = roleRepository.findByUserId(user.getId());
            List<UserInfoResponse.RoleInfo> roleResponses = roles.stream()
                    .map(role -> UserInfoResponse.RoleInfo.builder()
                            .id(role.getId())
                            .name(role.getName())
                            .code(role.getCode())
                            .description(role.getDescription())
                            .build())
                    .collect(Collectors.toList());

            List<String> permissions = userRepository.getUserPermissions(user.getId());

            // 构建用户信息
            UserInfoResponse userInfo = UserInfoResponse.builder()
                    .id(user.getId())
                    .username(user.getUsername())
                    .nickname(user.getNickname())
                    .email(user.getEmail())
                    .phone(user.getPhone())
                    .avatarUrl(user.getAvatar())
                    .roles(roleResponses)
                    .permissions(permissions)
                    .build();

            return LoginResponse.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .tokenType("Bearer")
                    .expiresIn(jwtExpiration)
                    .userInfo(userInfo)
                    .build();

        } catch (AuthenticationException e) {
            log.error("用户登录失败: {}", e.getMessage());
            throw new BadCredentialsException("用户名或密码错误");
        }
    }

    @Override
    public void logout(String token) {
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        // 从令牌中获取用户名
        String username = jwtUtil.getUsernameFromToken(token);
        
        // 删除Redis中的刷新令牌
        String refreshTokenKey = "refresh_token:" + username;
        redisTemplate.delete(refreshTokenKey);

        // 将令牌加入黑名单
        String blacklistKey = "blacklist:" + token;
        long expiration = jwtUtil.getExpirationFromToken(token) - System.currentTimeMillis();
        if (expiration > 0) {
            redisTemplate.opsForValue().set(blacklistKey, "true", expiration, TimeUnit.MILLISECONDS);
        }

        // 清除Spring Security上下文
        SecurityContextHolder.clearContext();
    }

    @Override
    public LoginResponse refreshToken(String refreshToken) {
        try {
            // 验证刷新令牌
            if (!jwtUtil.validateRefreshToken(refreshToken)) {
                throw new BadCredentialsException("刷新令牌无效");
            }

            // 从刷新令牌中获取用户名
            String username = jwtUtil.getUsernameFromToken(refreshToken);

            // 检查Redis中的刷新令牌是否匹配
            String refreshTokenKey = "refresh_token:" + username;
            String storedRefreshToken = (String) redisTemplate.opsForValue().get(refreshTokenKey);
            if (!refreshToken.equals(storedRefreshToken)) {
                throw new BadCredentialsException("刷新令牌不匹配");
            }

            // 获取用户信息
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new ResourceNotFoundException("用户不存在"));

            // 检查用户状态
            if (user.getStatus() == 0) {
                throw new BadCredentialsException("用户已被禁用");
            }

            // 生成新的JWT令牌
            String newAccessToken = jwtUtil.generateToken(username);
            String newRefreshToken = jwtUtil.generateRefreshToken(username);

            // 更新Redis中的刷新令牌
            redisTemplate.opsForValue().set(refreshTokenKey, newRefreshToken, refreshExpiration, TimeUnit.SECONDS);

            // 获取用户角色和权限
            List<Role> roles = roleRepository.findByUserId(user.getId());
            List<UserInfoResponse.RoleInfo> roleResponses = roles.stream()
                    .map(role -> UserInfoResponse.RoleInfo.builder()
                            .id(role.getId())
                            .name(role.getName())
                            .code(role.getCode())
                            .description(role.getDescription())
                            .build())
                    .collect(Collectors.toList());

            List<String> permissions = userRepository.getUserPermissions(user.getId());

            // 构建用户信息
            UserInfoResponse userInfo = UserInfoResponse.builder()
                    .id(user.getId())
                    .username(user.getUsername())
                    .nickname(user.getNickname())
                    .email(user.getEmail())
                    .phone(user.getPhone())
                    .avatarUrl(user.getAvatar())
                    .roles(roleResponses)
                    .permissions(permissions)
                    .build();

            return LoginResponse.builder()
                    .accessToken(newAccessToken)
                    .refreshToken(newRefreshToken)
                    .tokenType("Bearer")
                    .expiresIn(jwtExpiration)
                    .userInfo(userInfo)
                    .build();

        } catch (Exception e) {
            log.error("刷新令牌失败: {}", e.getMessage());
            throw new BadCredentialsException("刷新令牌失败");
        }
    }

    @Override
    public UserInfoResponse getCurrentUser(String token) {
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        // 从令牌中获取用户名
        String username = jwtUtil.getUsernameFromToken(token);

        // 获取用户信息
        User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new ResourceNotFoundException("用户不存在"));

        // 获取用户角色和权限
        List<Role> roles = roleRepository.findByUserId(user.getId());
        List<UserInfoResponse.RoleInfo> roleResponses = roles.stream()
                .map(role -> UserInfoResponse.RoleInfo.builder()
                        .id(role.getId())
                        .name(role.getName())
                        .code(role.getCode())
                        .description(role.getDescription())
                        .build())
                .collect(Collectors.toList());

        List<String> permissions = userRepository.getUserPermissions(user.getId());

        return UserInfoResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .email(user.getEmail())
                .phone(user.getPhone())
                .avatarUrl(user.getAvatar())
                .roles(roleResponses)
                .permissions(permissions)
                .build();
    }

    @Override
    public boolean validateToken(String token) {
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        // 检查令牌是否在黑名单中
        String blacklistKey = "blacklist:" + token;
        if (redisTemplate.hasKey(blacklistKey)) {
            return false;
        }

        // 从令牌中获取用户名
        String username = jwtUtil.getUsernameFromToken(token);
        return jwtUtil.validateToken(token, username);
    }

    @Override
    public String getUsernameFromToken(String token) {
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        return jwtUtil.getUsernameFromToken(token);
    }
}