package com.opolis.controller;

import com.opolis.common.response.ApiResponse;
import com.opolis.dto.request.PermissionCreateRequest;
import com.opolis.dto.request.PermissionUpdateRequest;
import com.opolis.dto.response.PermissionTreeResponse;
import com.opolis.dto.response.PermissionDetailResponse;
import com.opolis.service.PermissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 权限控制器
 * 
 * @author Auto Operator Team
 */
@Slf4j
@RestController
@RequestMapping("/api/permissions")
@Tag(name = "权限管理", description = "权限信息管理相关接口")
public class PermissionController {
    
    @Autowired
    private PermissionService permissionService;
    
    /**
     * 创建权限
     */
    @PostMapping
    @PreAuthorize("hasPermission('permission:create')")
    @Operation(summary = "创建权限", description = "创建新的系统权限")
    public ApiResponse<Void> createPermission(@Validated @RequestBody PermissionCreateRequest request) {
        permissionService.createPermission(request);
        return ApiResponse.success(200, "权限创建成功", null);
    }
    
    /**
     * 根据ID获取权限详情
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasPermission('permission:view')")
    @Operation(summary = "根据ID获取权限详情", description = "根据权限ID获取权限详细信息")
    public ApiResponse<PermissionDetailResponse> getPermissionById(
            @Parameter(description = "权限ID", required = true)
            @PathVariable Long id) {
        PermissionDetailResponse response = permissionService.getPermissionById(id);
        return ApiResponse.success(response);
    }
    
    /**
     * 获取权限树
     */
    @GetMapping("/tree")
    @PreAuthorize("hasPermission('permission:view')")
    @Operation(summary = "获取权限树", description = "获取树形结构的权限列表")
    public ApiResponse<List<PermissionTreeResponse>> getPermissionTree() {
        List<PermissionTreeResponse> response = permissionService.getPermissionTree();
        return ApiResponse.success(response);
    }
    
    /**
     * 获取所有菜单权限
     */
    @GetMapping("/menus")
    @PreAuthorize("hasPermission('permission:view')")
    @Operation(summary = "获取所有菜单权限", description = "获取所有菜单类型的权限，用于构建前端菜单")
    public ApiResponse<List<PermissionTreeResponse>> getMenuPermissions() {
        List<PermissionTreeResponse> response = permissionService.getMenuPermissions();
        return ApiResponse.success(response);
    }
    
    /**
     * 获取用户权限
     */
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasPermission('permission:view')")
    @Operation(summary = "获取用户权限", description = "获取指定用户的所有权限")
    public ApiResponse<List<String>> getUserPermissions(
            @Parameter(description = "用户ID", required = true)
            @PathVariable Long userId) {
        List<String> response = permissionService.getUserPermissions(userId);
        return ApiResponse.success(response);
    }
    
    /**
     * 更新权限信息
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasPermission('permission:update')")
    @Operation(summary = "更新权限信息", description = "更新指定权限的基本信息")
    public ApiResponse<Void> updatePermission(
            @Parameter(description = "权限ID", required = true)
            @PathVariable Long id,
            
            @Validated @RequestBody PermissionUpdateRequest request) {
        permissionService.updatePermission(id, request);
        return ApiResponse.success(200, "权限更新成功", null);
    }
    
    /**
     * 删除权限
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasPermission('permission:delete')")
    @Operation(summary = "删除权限", description = "删除指定权限")
    public ApiResponse<Void> deletePermission(
            @Parameter(description = "权限ID", required = true)
            @PathVariable Long id) {
        
        permissionService.deletePermission(id);
        return ApiResponse.success(200, "权限删除成功", null);
    }
    
    /**
     * 批量删除权限
     */
    @DeleteMapping("/batch")
    @PreAuthorize("hasPermission('permission:delete')")
    @Operation(summary = "批量删除权限", description = "批量删除多个权限")
    public ApiResponse<Void> batchDeletePermissions(
            @Parameter(description = "权限ID列表", required = true)
            @RequestBody @NotEmpty List<Long> ids) {
        
        permissionService.batchDeletePermissions(ids);
        return ApiResponse.success(200, "批量删除成功", null);
    }
}