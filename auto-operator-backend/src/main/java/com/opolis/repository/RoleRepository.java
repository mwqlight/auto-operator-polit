package com.opolis.repository;

import com.opolis.entity.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * 角色数据访问层
 * 
 * @author Auto Operator Team
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    
    /**
     * 根据角色名称查找角色
     */
    Optional<Role> findByName(String name);
    
    /**
     * 根据角色编码查找角色
     */
    Optional<Role> findByCode(String code);
    
    /**
     * 检查角色名称是否存在
     */
    boolean existsByName(String name);
    
    /**
     * 检查角色编码是否存在
     */
    boolean existsByCode(String code);
    
    /**
     * 根据名称或编码模糊查询角色
     */
    Page<Role> findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase(String name, String code, Pageable pageable);
    
    /**
     * 根据用户ID查找角色
     */
    @Query("SELECT r FROM Role r JOIN r.users u WHERE u.id = :userId")
    List<Role> findByUserId(@Param("userId") Long userId);
    
    /**
     * 根据用户名查找角色
     */
    @Query("SELECT r FROM Role r JOIN r.users u WHERE u.username = :username")
    Set<Role> findByUsername(@Param("username") String username);
    
    /**
     * 根据用户名查找角色及其权限
     */
    @Query("SELECT DISTINCT r FROM Role r " +
           "LEFT JOIN FETCH r.permissions p " +
           "JOIN r.users u " +
           "WHERE u.username = :username")
    Set<Role> findByUsernameWithPermissions(@Param("username") String username);
    
    /**
     * 查找所有角色及其权限
     */
    @Query("SELECT r FROM Role r LEFT JOIN FETCH r.permissions")
    List<Role> findAllWithPermissions();
    
    /**
     * 根据状态查找角色
     */
    List<Role> findByStatus(Integer status);
    
    /**
     * 根据状态查找角色（分页）
     */
    Page<Role> findAllByStatus(Integer status, Pageable pageable);
    
    /**
     * 根据角色ID查找权限编码
     */
    @Query("SELECT p.code FROM Role r " +
           "JOIN r.permissions p " +
           "WHERE r.id = :roleId")
    List<String> findPermissionCodesByRoleId(@Param("roleId") Long roleId);
    
    /**
     * 分配权限给角色
     */
    @Query(value = "INSERT INTO role_permissions (role_id, permission_id) VALUES (:roleId, :permissionId)", 
           nativeQuery = true)
    void assignPermissionToRole(@Param("roleId") Long roleId, @Param("permissionId") Long permissionId);
    
    /**
     * 批量分配权限给角色
     */
    @Query(value = "DELETE FROM role_permissions WHERE role_id = :roleId", nativeQuery = true)
    void clearRolePermissions(@Param("roleId") Long roleId);
    
    /**
     * 批量分配权限给角色
     */
    default void assignPermissionsToRole(Long roleId, List<Long> permissionIds) {
        clearRolePermissions(roleId);
        for (Long permissionId : permissionIds) {
            assignPermissionToRole(roleId, permissionId);
        }
    }
}