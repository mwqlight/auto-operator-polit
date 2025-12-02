package com.opolis.controller;

import com.opolis.common.response.ApiResponse;
import com.opolis.common.response.PageResponse;
import com.opolis.dto.request.RoleCreateRequest;
import com.opolis.dto.request.RoleUpdateRequest;
import com.opolis.dto.response.RoleDetailResponse;
import com.opolis.dto.response.RoleListResponse;
import com.opolis.service.RoleService;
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
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 角色控制器
 * 
 * @author Auto Operator Team
 */
@Slf4j
@RestController
@RequestMapping("/api/roles")
@Tag(name = "角色管理", description = "角色信息管理相关接口")
public class RoleController {
    
    @Autowired
    private RoleService roleService;
    
    /**
     * 创建角色
     */
    @PostMapping
    @PreAuthorize("hasPermission('role:create')")
    @Operation(summary = "创建角色", description = "创建新的角色")
    public ApiResponse<Void> createRole(@Validated @RequestBody RoleCreateRequest request) {
        roleService.createRole(request);
        return ApiResponse.<Void>success(200, "角色创建成功", null);
    }
    
    /**
     * 根据ID获取角色详情
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasPermission('role:view')")
    @Operation(summary = "根据ID获取角色详情", description = "根据角色ID获取角色详细信息")
    public ApiResponse<RoleDetailResponse> getRoleById(
            @Parameter(description = "角色ID", required = true)
            @PathVariable Long id) {
        RoleDetailResponse response = roleService.getRoleById(id);
        return ApiResponse.success(response);
    }
    
    /**
     * 分页获取角色列表
     */
    @GetMapping
    @PreAuthorize("hasPermission('role:list')")
    @Operation(summary = "分页获取角色列表", description = "分页查询角色列表，支持关键词搜索")
    public ApiResponse<PageResponse<RoleListResponse>> getRoleList(
            @Parameter(description = "搜索关键词（角色名称或编码）")
            @RequestParam(required = false) String keyword,
            
            @Parameter(description = "页码，从1开始")
            @RequestParam(defaultValue = "1") @Min(1) Integer pageNum,
            
            @Parameter(description = "每页大小")
            @RequestParam(defaultValue = "10") @Min(1) Integer pageSize) {
        
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize, Sort.by(Sort.Direction.DESC, "createTime"));
        PageResponse<RoleListResponse> response = roleService.getRoleList(keyword, pageable);
        return ApiResponse.success(response);
    }
    
    /**
     * 获取所有角色（不分页）
     */
    @GetMapping("/all")
    @PreAuthorize("hasPermission('role:list')")
    @Operation(summary = "获取所有角色", description = "获取所有角色列表，用于下拉选择")
    public ApiResponse<List<RoleListResponse>> getAllRoles() {
        List<RoleListResponse> response = roleService.getAllRoles();
        return ApiResponse.success(response);
    }
    
    /**
     * 更新角色信息
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasPermission('role:update')")
    @Operation(summary = "更新角色信息", description = "更新指定角色的基本信息")
    public ApiResponse<Void> updateRole(
            @Parameter(description = "角色ID", required = true)
            @PathVariable Long id,
            
            @Validated @RequestBody RoleUpdateRequest request) {
        roleService.updateRole(id, request);
        return ApiResponse.<Void>success(200, "角色更新成功", null);
    }
    
    /**
     * 分配角色权限
     */
    @PutMapping("/{id}/permissions")
    @PreAuthorize("hasPermission('role:assign-permission')")
    @Operation(summary = "分配角色权限", description = "为角色分配权限")
    public ApiResponse<Void> assignRolePermissions(
            @Parameter(description = "角色ID", required = true)
            @PathVariable Long id,
            
            @Parameter(description = "权限ID列表", required = true)
            @RequestBody @NotEmpty List<Long> permissionIds) {
        
        roleService.assignRolePermissions(id, permissionIds);
        return ApiResponse.<Void>success(200, "权限分配成功", null);
    }
    
    /**
     * 删除角色
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasPermission('role:delete')")
    @Operation(summary = "删除角色", description = "删除指定角色")
    public ApiResponse<Void> deleteRole(
            @Parameter(description = "角色ID", required = true)
            @PathVariable Long id) {
        
        roleService.deleteRole(id);
        return ApiResponse.<Void>success(200, "角色删除成功", null);
    }
    
    /**
     * 批量删除角色
     */
    @DeleteMapping("/batch")
    @PreAuthorize("hasPermission('role:delete')")
    @Operation(summary = "批量删除角色", description = "批量删除多个角色")
    public ApiResponse<Void> batchDeleteRoles(
            @Parameter(description = "角色ID列表", required = true)
            @RequestBody @NotEmpty List<Long> ids) {
        
        roleService.batchDeleteRoles(ids);
        return ApiResponse.<Void>success(200, "批量删除成功", null);
    }
}