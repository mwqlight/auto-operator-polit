package com.opolis.service.impl;

import com.opolis.common.error.BusinessException;
import com.opolis.common.error.ResourceNotFoundException;
import com.opolis.common.error.ResourceExistsException;
import com.opolis.common.response.PageResponse;
import com.opolis.common.response.ResultCode;
import com.opolis.dto.request.RoleCreateRequest;
import com.opolis.dto.request.RoleUpdateRequest;
import com.opolis.dto.response.RoleDetailResponse;
import com.opolis.dto.response.RoleListResponse;
import com.opolis.entity.Role;
import lombok.extern.slf4j.Slf4j;
import com.opolis.repository.RoleRepository;
import com.opolis.repository.UserRepository;
import com.opolis.service.RoleService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 角色服务实现类
 * 
 * @author Auto Operator Team
 */
@Slf4j
@Service
public class RoleServiceImpl implements RoleService {
    
    @Autowired
    private RoleRepository roleRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Override
    @Transactional
    public void createRole(RoleCreateRequest request) {
        // 检查角色名称是否已存在
        if (roleRepository.existsByName(request.getName())) {
            throw new ResourceExistsException("角色名称已存在");
        }
        
        // 检查角色编码是否已存在
        if (roleRepository.existsByCode(request.getCode())) {
            throw new ResourceExistsException("角色编码已存在");
        }
        
        // 创建角色
        Role role = new Role();
        BeanUtils.copyProperties(request, role);
        roleRepository.save(role);
        
        log.info("创建角色成功，角色ID: {}, 角色名称: {}", role.getId(), role.getName());
    }
    
    @Override
    public RoleDetailResponse getRoleById(Long id) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("角色不存在"));
        
        // 获取角色权限
        List<String> permissionCodes = roleRepository.findPermissionCodesByRoleId(id);
        
        // 获取使用该角色的用户数量
        int userCount = userRepository.countByRoleId(id);
        
        return RoleDetailResponse.builder()
                .id(role.getId())
                .name(role.getName())
                .code(role.getCode())
                .description(role.getDescription())
                .status(role.getStatus())
                .permissionCodes(permissionCodes)
                .userCount(userCount)
                .createTime(role.getCreateTime())
                .updateTime(role.getUpdateTime())
                .build();
    }
    
    @Override
    public PageResponse<RoleListResponse> getRoleList(String keyword, Pageable pageable) {
        Page<Role> rolePage;
        
        if (StringUtils.hasText(keyword)) {
            rolePage = roleRepository.findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase(
                    keyword, keyword, pageable);
        } else {
            rolePage = roleRepository.findAll(pageable);
        }
        
        List<RoleListResponse> roleList = rolePage.getContent().stream()
                .map(role -> RoleListResponse.builder()
                        .id(role.getId())
                        .name(role.getName())
                        .code(role.getCode())
                        .description(role.getDescription())
                        .status(role.getStatus())
                        .createTime(role.getCreateTime())
                        .updateTime(role.getUpdateTime())
                        .build())
                .collect(Collectors.toList());
        
        return PageResponse.of(
                roleList,
                rolePage.getTotalElements(),
                rolePage.getNumber() + 1,
                rolePage.getSize()
        );
    }
    
    @Override
    public List<RoleListResponse> getAllRoles() {
        List<Role> roles = roleRepository.findByStatus(1);
        
        return roles.stream()
                .map(role -> RoleListResponse.builder()
                        .id(role.getId())
                        .name(role.getName())
                        .code(role.getCode())
                        .description(role.getDescription())
                        .status(role.getStatus())
                        .createTime(role.getCreateTime())
                        .updateTime(role.getUpdateTime())
                        .build())
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public void updateRole(Long id, RoleUpdateRequest request) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("角色不存在"));
        
        // 检查角色名称是否已存在（排除当前角色）
        if (!role.getName().equals(request.getName()) && 
            roleRepository.existsByName(request.getName())) {
            throw new ResourceExistsException("角色名称已存在");
        }
        
        // 检查角色编码是否已存在（排除当前角色）
        if (!role.getCode().equals(request.getCode()) && 
            roleRepository.existsByCode(request.getCode())) {
            throw new ResourceExistsException("角色编码已存在");
        }
        
        // 更新角色信息
        BeanUtils.copyProperties(request, role);
        roleRepository.save(role);
        
        log.info("更新角色成功，角色ID: {}, 角色名称: {}", role.getId(), role.getName());
    }
    
    @Override
    @Transactional
    public void assignRolePermissions(Long roleId, List<Long> permissionIds) {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("角色不存在"));
        
        // 分配权限
        roleRepository.assignPermissionsToRole(roleId, permissionIds);
        
        log.info("分配角色权限成功，角色ID: {}, 权限数量: {}", roleId, permissionIds.size());
    }
    
    @Override
    @Transactional
    public void deleteRole(Long id) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("角色不存在"));
        
        // 检查角色下是否有用户
        int userCount = userRepository.countByRoleId(id);
        if (userCount > 0) {
            throw new BusinessException(ResultCode.ROLE_ASSIGN_ERROR.getCode(), 
                    "角色下存在用户，不能删除");
        }
        
        // 删除角色
        roleRepository.deleteById(id);
        
        log.info("删除角色成功，角色ID: {}, 角色名称: {}", role.getId(), role.getName());
    }
    
    @Override
    @Transactional
    public void batchDeleteRoles(List<Long> ids) {
        for (Long id : ids) {
            deleteRole(id);
        }
        
        log.info("批量删除角色成功，删除数量: {}", ids.size());
    }
}