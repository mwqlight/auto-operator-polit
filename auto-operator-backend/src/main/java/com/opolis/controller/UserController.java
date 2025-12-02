package com.opolis.controller;

import com.opolis.common.response.ApiResponse;
import com.opolis.common.response.PageResponse;
import com.opolis.dto.request.UserUpdateRequest;
import com.opolis.dto.response.UserInfoResponse;
import com.opolis.dto.response.UserListResponse;
import com.opolis.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 用户控制器
 * 
 * @author Auto Operator Team
 */
@Slf4j
@RestController
@RequestMapping("/api/users")
@Tag(name = "用户管理", description = "用户信息管理相关接口")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    /**
     * 获取当前用户信息
     */
    @GetMapping("/me")
    @Operation(summary = "获取当前用户信息", description = "获取当前登录用户的详细信息")
    public ApiResponse<UserInfoResponse> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        UserInfoResponse response = userService.getUserInfo(username);
        return ApiResponse.success(response);
    }
    
    /**
     * 根据ID获取用户信息
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasPermission('user:view')")
    @Operation(summary = "根据ID获取用户信息", description = "根据用户ID获取用户详细信息")
    public ApiResponse<UserInfoResponse> getUserById(
            @Parameter(description = "用户ID", required = true)
            @PathVariable Long id) {
        UserInfoResponse response = userService.getUserInfoById(id);
        return ApiResponse.success(response);
    }
    
    /**
     * 分页获取用户列表
     */
    @GetMapping
    @PreAuthorize("hasPermission('user:list')")
    @Operation(summary = "分页获取用户列表", description = "分页查询用户列表，支持关键词搜索和状态筛选")
    public ApiResponse<PageResponse<UserListResponse>> getUserList(
            @Parameter(description = "搜索关键词（用户名或邮箱）")
            @RequestParam(required = false) String keyword,
            
            @Parameter(description = "用户状态（0：禁用，1：启用）")
            @RequestParam(required = false) Integer status,
            
            @Parameter(description = "页码，从1开始")
            @RequestParam(defaultValue = "1") @Min(1) Integer pageNum,
            
            @Parameter(description = "每页大小")
            @RequestParam(defaultValue = "10") @Min(1) Integer pageSize) {
        
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize, Sort.by(Sort.Direction.DESC, "createTime"));
        PageResponse<UserListResponse> response = userService.getUserList(keyword, status, pageable);
        return ApiResponse.success(response);
    }
    
    /**
     * 更新用户信息
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasPermission('user:update')")
    @Operation(summary = "更新用户信息", description = "更新指定用户的基本信息")
    public ApiResponse<Void> updateUser(
            @Parameter(description = "用户ID", required = true)
            @PathVariable Long id,
            
            @Validated @RequestBody UserUpdateRequest request) {
        userService.updateUser(id, request);
        return ApiResponse.<Void>success(200, "更新成功", null);
    }
    
    /**
     * 修改当前用户密码
     */
    @PutMapping("/password")
    @Operation(summary = "修改当前用户密码", description = "当前登录用户修改自己的密码")
    public ApiResponse<Void> changePassword(
            @Parameter(description = "旧密码", required = true)
            @RequestParam String oldPassword,
            
            @Parameter(description = "新密码", required = true)
            @RequestParam String newPassword) {
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        userService.changePassword(username, oldPassword, newPassword);
        return ApiResponse.<Void>success(200, "密码修改成功", null);
    }
    
    /**
     * 重置用户密码
     */
    @PutMapping("/{id}/password")
    @PreAuthorize("hasPermission('user:reset-password')")
    @Operation(summary = "重置用户密码", description = "管理员重置指定用户的密码")
    public ApiResponse<Void> resetPassword(
            @Parameter(description = "用户ID", required = true)
            @PathVariable Long id,
            
            @Parameter(description = "新密码", required = true)
            @RequestParam String newPassword) {
        
        userService.resetPassword(id, newPassword);
        return ApiResponse.<Void>success(200, "密码重置成功", null);
    }
    
    /**
     * 更新用户状态
     */
    @PutMapping("/{id}/status")
    @PreAuthorize("hasPermission('user:update-status')")
    @Operation(summary = "更新用户状态", description = "启用或禁用用户账号")
    public ApiResponse<Void> updateUserStatus(
            @Parameter(description = "用户ID", required = true)
            @PathVariable Long id,
            
            @Parameter(description = "用户状态（0：禁用，1：启用）", required = true)
            @RequestParam Integer status) {
        
        userService.updateUserStatus(id, status);
        return ApiResponse.<Void>success(200, "状态更新成功", null);
    }
    
    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasPermission('user:delete')")
    @Operation(summary = "删除用户", description = "删除指定用户")
    public ApiResponse<Void> deleteUser(
            @Parameter(description = "用户ID", required = true)
            @PathVariable Long id) {
        
        userService.deleteUser(id);
        return ApiResponse.<Void>success(200, "删除成功", null);
    }
    
    /**
     * 批量删除用户
     */
    @DeleteMapping("/batch")
    @PreAuthorize("hasPermission('user:delete')")
    @Operation(summary = "批量删除用户", description = "批量删除多个用户")
    public ApiResponse<Void> batchDeleteUsers(
            @Parameter(description = "用户ID列表", required = true)
            @RequestBody @NotEmpty List<Long> ids) {
        
        userService.batchDeleteUsers(ids);
        return ApiResponse.<Void>success(200, "批量删除成功", null);
    }
}