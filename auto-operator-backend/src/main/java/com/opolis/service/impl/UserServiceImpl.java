package com.opolis.service.impl;

import com.opolis.dto.request.UserLoginRequest;
import com.opolis.dto.request.UserRegisterRequest;
import com.opolis.dto.request.UserUpdateRequest;
import com.opolis.dto.response.UserLoginResponse;
import com.opolis.dto.response.UserInfoResponse;
import com.opolis.dto.response.UserListResponse;
import com.opolis.common.response.PageResponse;
import com.opolis.entity.User;
import com.opolis.entity.Role;
import com.opolis.entity.Permission;
import com.opolis.exception.BusinessException;
import com.opolis.repository.UserRepository;
import com.opolis.repository.RoleRepository;
import com.opolis.repository.PermissionRepository;
import com.opolis.service.UserService;
import com.opolis.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 用户服务实现类
 * 
 * @author Auto Operator Team
 */
@Slf4j
@Service
public class UserServiceImpl implements UserService, UserDetailsService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private RoleRepository roleRepository;
    
    @Autowired
    private PermissionRepository permissionRepository;
    
    @Autowired
    @Lazy
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Override
    public UserLoginResponse login(UserLoginRequest request) {
        // 验证用户名和密码
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        
        SecurityContextHolder.getContext().setAuthentication(authentication);
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        
        // 获取用户信息
        User user = userRepository.findByUsernameWithRolesAndPermissions(userDetails.getUsername())
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        // 更新最后登录时间和IP
        user.setLastLoginTime(LocalDateTime.now());
        userRepository.save(user);
        
        // 生成JWT令牌
        String accessToken = jwtUtil.generateToken(user.getUsername());
        String refreshToken = jwtUtil.generateToken(user.getUsername());
        
        // 获取用户角色和权限
        List<String> roles = user.getRoles().stream()
                .map(Role::getCode)
                .collect(Collectors.toList());
        
        Set<String> permissions = user.getRoles().stream()
                .flatMap(role -> role.getPermissions().stream())
                .map(Permission::getCode)
                .collect(Collectors.toSet());
        
        return UserLoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .expiresIn(86400L)
                .userId(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatarUrl(user.getAvatarUrl())
                .roles(roles)
                .permissions(new ArrayList<>(permissions))
                .build();
    }
    
    @Override
    @Transactional
    public void register(UserRegisterRequest request) {
        // 验证两次密码是否一致
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new BusinessException("两次输入的密码不一致");
        }
        
        // 验证用户名是否已存在
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException("用户名已存在");
        }
        
        // 验证邮箱是否已存在
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("邮箱已存在");
        }
        
        // 创建新用户
        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .email(request.getEmail())
                .nickname(request.getNickname())
                .phone(request.getPhone())
                .status(1)
                .build();
        
        userRepository.save(user);
        
        log.info("用户注册成功: {}", request.getUsername());
    }
    
    @Override
    public void logout(String token) {
        // 在实际项目中，可以将token加入黑名单
        log.info("用户登出");
    }
    
    @Override
    public UserLoginResponse refreshToken(String token) {
        String username = jwtUtil.getUsernameFromToken(token);
        
        User user = userRepository.findByUsernameWithRolesAndPermissions(username)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        // 生成新的JWT令牌
        String newAccessToken = jwtUtil.generateToken(user.getUsername());
        String newRefreshToken = jwtUtil.generateToken(user.getUsername());
        
        // 获取用户角色和权限
        List<String> roles = user.getRoles().stream()
                .map(Role::getCode)
                .collect(Collectors.toList());
        
        Set<String> permissions = user.getRoles().stream()
                .flatMap(role -> role.getPermissions().stream())
                .map(Permission::getCode)
                .collect(Collectors.toSet());
        
        return UserLoginResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .expiresIn(86400L)
                .userId(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatarUrl(user.getAvatarUrl())
                .roles(roles)
                .permissions(new ArrayList<>(permissions))
                .build();
    }
    
    @Override
    public UserInfoResponse getUserInfo(String username) {
        User user = userRepository.findByUsernameWithRolesAndPermissions(username)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        return convertToUserInfoResponse(user);
    }
    
    @Override
    public UserInfoResponse getUserInfoById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        return convertToUserInfoResponse(user);
    }
    
    @Override
    @Transactional
    public void updateUser(Long id, UserUpdateRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        // 检查邮箱是否已被其他用户使用
        if (StringUtils.hasText(request.getEmail()) && 
            !request.getEmail().equals(user.getEmail()) && 
            userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("邮箱已被其他用户使用");
        }
        
        // 更新用户信息
        if (StringUtils.hasText(request.getEmail())) {
            user.setEmail(request.getEmail());
        }
        if (StringUtils.hasText(request.getNickname())) {
            user.setNickname(request.getNickname());
        }
        if (StringUtils.hasText(request.getAvatarUrl())) {
            user.setAvatarUrl(request.getAvatarUrl());
        }
        if (StringUtils.hasText(request.getPhone())) {
            user.setPhone(request.getPhone());
        }
        if (StringUtils.hasText(request.getRemark())) {
            user.setRemark(request.getRemark());
        }
        
        userRepository.save(user);
    }
    
    @Override
    @Transactional
    public void changePassword(String username, String oldPassword, String newPassword) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        // 验证旧密码
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException("旧密码不正确");
        }
        
        // 更新密码
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }
    
    @Override
    @Transactional
    public void resetPassword(Long id, String newPassword) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }
    
    @Override
    @Transactional
    public void updateUserStatus(Long id, Integer status) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        user.setStatus(status);
        userRepository.save(user);
    }
    
    @Override
    public PageResponse<UserListResponse> getUserList(String keyword, Integer status, Pageable pageable) {
        Page<User> userPage;
        
        if (StringUtils.hasText(keyword) && status != null) {
            userPage = userRepository.findByUsernameContainingIgnoreCaseOrEmailContainingIgnoreCaseAndStatus(
                    keyword, keyword, status, pageable);
        } else if (StringUtils.hasText(keyword)) {
            userPage = userRepository.findByUsernameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                    keyword, keyword, pageable);
        } else if (status != null) {
            userPage = userRepository.findByStatus(status, pageable);
        } else {
            userPage = userRepository.findAll(pageable);
        }
        
        List<UserListResponse> userResponses = userPage.getContent().stream()
                .map(this::convertToUserListResponse)
                .collect(Collectors.toList());
        
        return PageResponse.of(
                userResponses,
                userPage.getTotalElements(),
                userPage.getNumber() + 1,
                userPage.getSize()
        );
    }
    
    @Override
    @Transactional
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new BusinessException("用户不存在");
        }
        userRepository.deleteById(id);
    }
    
    @Override
    @Transactional
    public void batchDeleteUsers(List<Long> ids) {
        List<User> users = userRepository.findAllById(ids);
        userRepository.deleteAll(users);
    }
    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsernameWithRoles(username)
                .orElseThrow(() -> new UsernameNotFoundException("用户不存在: " + username));
        
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .authorities(user.getRoles().stream()
                        .flatMap(role -> role.getPermissions().stream())
                        .map(Permission::getCode)
                        .toArray(String[]::new))
                .accountExpired(false)
                .accountLocked(user.getStatus() == 0)
                .credentialsExpired(false)
                .disabled(user.getStatus() == 0)
                .build();
    }
    
    /**
     * 转换为用户信息响应DTO
     */
    private UserInfoResponse convertToUserInfoResponse(User user) {
        List<UserInfoResponse.RoleInfo> roleInfos = user.getRoles().stream()
                .map(role -> UserInfoResponse.RoleInfo.builder()
                        .id(role.getId())
                        .name(role.getName())
                        .code(role.getCode())
                        .description(role.getDescription())
                        .build())
                .collect(Collectors.toList());
        
        Set<String> permissions = user.getRoles().stream()
                .flatMap(role -> role.getPermissions().stream())
                .map(Permission::getCode)
                .collect(Collectors.toSet());
        
        return UserInfoResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .nickname(user.getNickname())
                .avatarUrl(user.getAvatarUrl())
                .phone(user.getPhone())
                .status(user.getStatus())
                .roles(roleInfos)
                .permissions(new ArrayList<>(permissions))
                .createTime(user.getCreateTime())
                .updateTime(user.getUpdateTime())
                .lastLoginTime(user.getLastLoginTime())
                .lastLoginIp(user.getLastLoginIp())
                .remark(user.getRemark())
                .build();
    }
    
    /**
     * 转换为用户列表响应DTO
     */
    private UserListResponse convertToUserListResponse(User user) {
        List<String> roleNames = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toList());
        
        return UserListResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .nickname(user.getNickname())
                .avatarUrl(user.getAvatarUrl())
                .phone(user.getPhone())
                .status(user.getStatus())
                .roleNames(roleNames)
                .createTime(user.getCreateTime())
                .updateTime(user.getUpdateTime())
                .lastLoginTime(user.getLastLoginTime())
                .lastLoginIp(user.getLastLoginIp())
                .remark(user.getRemark())
                .build();
    }
}