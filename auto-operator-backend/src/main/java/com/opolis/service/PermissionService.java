package com.opolis.service;

import com.opolis.dto.request.PermissionCreateRequest;
import com.opolis.dto.request.PermissionUpdateRequest;
import com.opolis.dto.response.PermissionDetailResponse;
import com.opolis.dto.response.PermissionTreeResponse;

import java.util.List;

/**
 * 权限服务接口
 * 
 * @author Auto Operator Team
 */
public interface PermissionService {
    
    /**
     * 创建权限
     */
    void createPermission(PermissionCreateRequest request);
    
    /**
     * 根据ID获取权限详情
     */
    PermissionDetailResponse getPermissionById(Long id);
    
    /**
     * 获取权限树
     */
    List<PermissionTreeResponse> getPermissionTree();
    
    /**
     * 获取所有菜单权限
     */
    List<PermissionTreeResponse> getMenuPermissions();
    
    /**
     * 获取用户权限
     */
    List<String> getUserPermissions(Long userId);
    
    /**
     * 更新权限信息
     */
    void updatePermission(Long id, PermissionUpdateRequest request);
    
    /**
     * 删除权限
     */
    void deletePermission(Long id);
    
    /**
     * 批量删除权限
     */
    void batchDeletePermissions(List<Long> ids);
}