package com.opolis.service;

import com.opolis.common.response.PageResponse;
import com.opolis.dto.request.RoleCreateRequest;
import com.opolis.dto.request.RoleUpdateRequest;
import com.opolis.dto.response.RoleDetailResponse;
import com.opolis.dto.response.RoleListResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * 角色服务接口
 * 
 * @author Auto Operator Team
 */
public interface RoleService {
    
    /**
     * 创建角色
     */
    void createRole(RoleCreateRequest request);
    
    /**
     * 根据ID获取角色详情
     */
    RoleDetailResponse getRoleById(Long id);
    
    /**
     * 分页获取角色列表
     */
    PageResponse<RoleListResponse> getRoleList(String keyword, Pageable pageable);
    
    /**
     * 获取所有角色
     */
    List<RoleListResponse> getAllRoles();
    
    /**
     * 更新角色信息
     */
    void updateRole(Long id, RoleUpdateRequest request);
    
    /**
     * 分配角色权限
     */
    void assignRolePermissions(Long roleId, List<Long> permissionIds);
    
    /**
     * 删除角色
     */
    void deleteRole(Long id);
    
    /**
     * 批量删除角色
     */
    void batchDeleteRoles(List<Long> ids);
}