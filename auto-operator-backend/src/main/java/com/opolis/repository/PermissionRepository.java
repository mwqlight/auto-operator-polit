package com.opolis.repository;

import com.opolis.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * 权限数据访问层
 * 
 * @author Auto Operator Team
 */
@Repository
public interface PermissionRepository extends JpaRepository<Permission, Long> {
    
    /**
     * 根据权限名称查找权限
     */
    Optional<Permission> findByName(String name);
    
    /**
     * 根据权限编码查找权限
     */
    Optional<Permission> findByCode(String code);
    
    /**
     * 检查权限名称是否存在
     */
    boolean existsByName(String name);
    
    /**
     * 检查权限编码是否存在
     */
    boolean existsByCode(String code);
    
    /**
     * 根据用户ID查找权限
     */
    @Query("SELECT DISTINCT p FROM Permission p " +
           "JOIN p.roles r " +
           "JOIN r.users u " +
           "WHERE u.id = :userId")
    Set<Permission> findByUserId(@Param("userId") Long userId);
    
    /**
     * 根据用户名查找权限
     */
    @Query("SELECT DISTINCT p FROM Permission p " +
           "JOIN p.roles r " +
           "JOIN r.users u " +
           "WHERE u.username = :username")
    Set<Permission> findByUsername(@Param("username") String username);
    
    /**
     * 根据角色ID查找权限
     */
    @Query("SELECT p FROM Permission p JOIN p.roles r WHERE r.id = :roleId")
    Set<Permission> findByRoleId(@Param("roleId") Long roleId);
    
    /**
     * 根据角色编码查找权限
     */
    @Query("SELECT p FROM Permission p JOIN p.roles r WHERE r.code = :roleCode")
    Set<Permission> findByRoleCode(@Param("roleCode") String roleCode);
    
    /**
     * 根据父权限ID查找子权限
     */
    List<Permission> findByParentId(Long parentId);
    
    /**
     * 根据状态查找权限
     */
    List<Permission> findByStatus(Integer status);
    
    /**
     * 根据类型查找权限
     */
    List<Permission> findByType(Integer type);
    
    /**
     * 查找所有菜单权限
     */
    @Query("SELECT p FROM Permission p WHERE p.type = 1 AND p.status = 1 ORDER BY p.sortOrder")
    List<Permission> findAllMenus();
    
    /**
     * 根据用户名查找菜单权限
     */
    @Query("SELECT DISTINCT p FROM Permission p " +
           "JOIN p.roles r " +
           "JOIN r.users u " +
           "WHERE u.username = :username AND p.type = 1 AND p.status = 1 " +
           "ORDER BY p.sortOrder")
    List<Permission> findMenusByUsername(@Param("username") String username);
    
    /**
     * 根据用户名查找按钮权限
     */
    @Query("SELECT DISTINCT p FROM Permission p " +
           "JOIN p.roles r " +
           "JOIN r.users u " +
           "WHERE u.username = :username AND p.type = 2 AND p.status = 1")
    Set<Permission> findButtonsByUsername(@Param("username") String username);
    
    /**
     * 根据父权限ID统计子权限数量
     */
    @Query("SELECT COUNT(p) FROM Permission p WHERE p.parentId = :parentId")
    int countByParentId(@Param("parentId") Long parentId);
    
    /**
     * 统计使用指定权限的角色数量
     */
    @Query("SELECT COUNT(r) FROM Role r JOIN r.permissions p WHERE p.id = :permissionId")
    int countRolesByPermissionId(@Param("permissionId") Long permissionId);
    
    /**
     * 根据用户ID查找权限编码列表
     */
    @Query("SELECT DISTINCT p.code FROM Permission p " +
           "JOIN p.roles r " +
           "JOIN r.users u " +
           "WHERE u.id = :userId AND p.status = 1")
    List<String> findPermissionCodesByUserId(@Param("userId") Long userId);
    
    /**
     * 查找所有权限并按排序字段升序排列
     */
    List<Permission> findAllByOrderBySortOrderAsc();
    
    /**
     * 根据类型查找权限并按排序字段升序排列
     */
    List<Permission> findByTypeOrderBySortOrderAsc(Integer type);
}