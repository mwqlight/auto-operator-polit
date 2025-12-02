package com.opolis.service.impl;

import com.opolis.dto.request.PermissionCreateRequest;
import com.opolis.dto.request.PermissionUpdateRequest;
import com.opolis.dto.response.PermissionDetailResponse;
import com.opolis.dto.response.PermissionTreeResponse;
import com.opolis.entity.Permission;
import com.opolis.exception.BusinessException;
import com.opolis.exception.ResourceExistsException;
import com.opolis.exception.ResourceNotFoundException;
import com.opolis.repository.PermissionRepository;
import com.opolis.service.PermissionService;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 权限服务实现类
 * 
 * @author Auto Operator Team
 */
@Slf4j
@Service
public class PermissionServiceImpl implements PermissionService {
    
    private static final Logger log = LoggerFactory.getLogger(PermissionServiceImpl.class);
    
    @Autowired
    private PermissionRepository permissionRepository;
    
    @Override
    @Transactional
    public void createPermission(PermissionCreateRequest request) {
        // 检查权限名称是否已存在
        if (permissionRepository.existsByName(request.getName())) {
            throw new ResourceExistsException("权限名称已存在");
        }
        
        // 检查权限编码是否已存在
        if (permissionRepository.existsByCode(request.getCode())) {
            throw new ResourceExistsException("权限编码已存在");
        }
        
        // 检查父权限是否存在
        if (request.getParentId() != null && request.getParentId() > 0) {
            if (!permissionRepository.existsById(request.getParentId())) {
                throw new ResourceNotFoundException("父权限不存在");
            }
        }
        
        // 创建权限
        Permission permission = new Permission();
        BeanUtils.copyProperties(request, permission);
        
        // 如果没有指定父权限，则设置为顶级权限
        if (permission.getParentId() == null) {
            permission.setParentId(0L);
        }
        
        // 计算权限层级
        if (permission.getParentId() == 0) {
            permission.setLevel(1);
        } else {
            Permission parent = permissionRepository.findById(permission.getParentId())
                    .orElseThrow(() -> new ResourceNotFoundException("父权限不存在"));
            permission.setLevel(parent.getLevel() + 1);
        }
        
        permissionRepository.save(permission);
        
        log.info("创建权限成功，权限ID: {}, 权限名称: {}", permission.getId(), permission.getName());
    }
    
    @Override
    public PermissionDetailResponse getPermissionById(Long id) {
        Permission permission = permissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("权限不存在"));
        
        // 获取子权限数量
        int childCount = permissionRepository.countByParentId(id);
        
        // 获取使用该权限的角色数量
        int roleCount = permissionRepository.countRolesByPermissionId(id);
        
        // 获取父权限信息
        String parentName = "";
        if (permission.getParentId() != null && permission.getParentId() > 0) {
            Permission parent = permissionRepository.findById(permission.getParentId()).orElse(null);
            if (parent != null) {
                parentName = parent.getName();
            }
        }
        
        return PermissionDetailResponse.builder()
                .id(permission.getId())
                .name(permission.getName())
                .code(permission.getCode())
                .description(permission.getDescription())
                .type(permission.getType())
                .parentId(permission.getParentId())
                .parentName(parentName)
                .path(permission.getPath())
                .component(permission.getComponent())
                .icon(permission.getIcon())
                .sort(permission.getSortOrder())
                .status(permission.getStatus())
                .level(permission.getLevel())
                .childCount(childCount)
                .roleCount(roleCount)
                .createTime(permission.getCreateTime())
                .updateTime(permission.getUpdateTime())
                .build();
    }
    
    @Override
    public List<PermissionTreeResponse> getPermissionTree() {
        // 获取所有权限
        List<Permission> allPermissions = permissionRepository.findAllByOrderBySortOrderAsc();
        
        // 构建权限树
        return buildPermissionTree(allPermissions, 0L);
    }
    
    @Override
    public List<PermissionTreeResponse> getMenuPermissions() {
        // 获取所有菜单类型权限
        List<Permission> menuPermissions = permissionRepository.findByTypeOrderBySortOrderAsc(1);
        
        // 构建菜单树
        return buildPermissionTree(menuPermissions, 0L);
    }
    
    @Override
    public List<String> getUserPermissions(Long userId) {
        return permissionRepository.findPermissionCodesByUserId(userId);
    }
    
    @Override
    @Transactional
    public void updatePermission(Long id, PermissionUpdateRequest request) {
        Permission permission = permissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("权限不存在"));
        
        // 检查权限名称是否已存在（排除当前权限）
        if (!permission.getName().equals(request.getName()) && 
            permissionRepository.existsByName(request.getName())) {
            throw new ResourceExistsException("权限名称已存在");
        }
        
        // 检查权限编码是否已存在（排除当前权限）
        if (!permission.getCode().equals(request.getCode()) && 
            permissionRepository.existsByCode(request.getCode())) {
            throw new ResourceExistsException("权限编码已存在");
        }
        
        // 检查父权限是否存在（如果更新了父权限）
        if (request.getParentId() != null && !request.getParentId().equals(permission.getParentId())) {
            // 不能将自己设置为父权限
            if (request.getParentId().equals(id)) {
                throw new BusinessException("不能将自己设置为父权限");
            }
            
            // 检查是否会造成循环引用
            if (isCircularReference(id, request.getParentId())) {
                throw new BusinessException("不能设置子权限为父权限");
            }
            
            if (request.getParentId() > 0 && !permissionRepository.existsById(request.getParentId())) {
                throw new ResourceNotFoundException("父权限不存在");
            }
        }
        
        // 更新权限信息
        BeanUtils.copyProperties(request, permission);
        
        // 如果没有指定父权限，则设置为顶级权限
        if (permission.getParentId() == null) {
            permission.setParentId(0L);
        }
        
        // 重新计算权限层级
        if (permission.getParentId() == 0) {
            permission.setLevel(1);
        } else {
            Permission parent = permissionRepository.findById(permission.getParentId())
                    .orElseThrow(() -> new ResourceNotFoundException("父权限不存在"));
            permission.setLevel(parent.getLevel() + 1);
        }
        
        permissionRepository.save(permission);
        
        log.info("更新权限成功，权限ID: {}, 权限名称: {}", permission.getId(), permission.getName());
    }
    
    @Override
    @Transactional
    public void deletePermission(Long id) {
        Permission permission = permissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("权限不存在"));
        
        // 检查是否有子权限
        int childCount = permissionRepository.countByParentId(id);
        if (childCount > 0) {
            throw new BusinessException("权限下存在子权限，不能删除");
        }
        
        // 检查是否有角色使用该权限
        int roleCount = permissionRepository.countRolesByPermissionId(id);
        if (roleCount > 0) {
            throw new BusinessException("权限已被角色使用，不能删除");
        }
        
        // 删除权限
        permissionRepository.deleteById(id);
        
        log.info("删除权限成功，权限ID: {}, 权限名称: {}", permission.getId(), permission.getName());
    }
    
    @Override
    @Transactional
    public void batchDeletePermissions(List<Long> ids) {
        for (Long id : ids) {
            deletePermission(id);
        }
        
        log.info("批量删除权限成功，删除数量: {}", ids.size());
    }
    
    /**
     * 构建权限树
     */
    private List<PermissionTreeResponse> buildPermissionTree(List<Permission> permissions, Long parentId) {
        List<PermissionTreeResponse> tree = new ArrayList<>();
        
        // 按父权限分组
        Map<Long, List<Permission>> permissionMap = permissions.stream()
                .collect(Collectors.groupingBy(p -> p.getParentId() == null ? 0L : p.getParentId()));
        
        // 获取当前层级的权限
        List<Permission> currentPermissions = permissionMap.getOrDefault(parentId, new ArrayList<>());
        
        for (Permission permission : currentPermissions) {
            PermissionTreeResponse treeNode = PermissionTreeResponse.builder()
                    .id(permission.getId())
                    .name(permission.getName())
                    .code(permission.getCode())
                    .type(permission.getType())
                    .parentId(permission.getParentId())
                    .path(permission.getPath())
                    .component(permission.getComponent())
                    .icon(permission.getIcon())
                    .sort(permission.getSortOrder())
                    .status(permission.getStatus())
                    .build();
            
            // 递归构建子权限
            List<PermissionTreeResponse> children = buildPermissionTree(permissions, permission.getId());
            treeNode.setChildren(children);
            
            tree.add(treeNode);
        }
        
        return tree;
    }
    
    /**
     * 检查是否会造成循环引用
     */
    private boolean isCircularReference(Long permissionId, Long parentId) {
        if (parentId == null || parentId == 0) {
            return false;
        }
        
        Permission parent = permissionRepository.findById(parentId).orElse(null);
        if (parent == null) {
            return false;
        }
        
        // 如果父权限的ID等于当前权限ID，则会造成循环引用
        if (parent.getId().equals(permissionId)) {
            return true;
        }
        
        // 递归检查父权限的父权限
        return isCircularReference(permissionId, parent.getParentId());
    }
}