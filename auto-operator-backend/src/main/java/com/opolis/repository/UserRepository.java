package com.opolis.repository;

import com.opolis.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 用户数据访问层
 * 
 * @author Auto Operator Team
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    /**
     * 根据用户名查找用户
     */
    Optional<User> findByUsername(String username);
    
    /**
     * 根据邮箱查找用户
     */
    Optional<User> findByEmail(String email);
    
    /**
     * 根据用户名或邮箱查找用户
     */
    Optional<User> findByUsernameOrEmail(String username, String email);
    
    /**
     * 检查用户名是否存在
     */
    boolean existsByUsername(String username);
    
    /**
     * 检查邮箱是否存在
     */
    boolean existsByEmail(String email);
    
    /**
     * 根据用户名查找用户及其角色
     */
    @Query("SELECT u FROM User u LEFT JOIN FETCH u.roles WHERE u.username = :username")
    Optional<User> findByUsernameWithRoles(@Param("username") String username);
    
    /**
     * 根据用户名查找用户及其角色和权限
     */
    @Query("SELECT DISTINCT u FROM User u " +
           "LEFT JOIN FETCH u.roles r " +
           "LEFT JOIN FETCH r.permissions p " +
           "WHERE u.username = :username")
    Optional<User> findByUsernameWithRolesAndPermissions(@Param("username") String username);
    
    /**
     * 根据角色ID统计用户数量
     */
    @Query("SELECT COUNT(u) FROM User u JOIN u.roles r WHERE r.id = :roleId")
    int countByRoleId(@Param("roleId") Long roleId);
    
    /**
     * 获取用户权限列表
     */
    @Query("SELECT DISTINCT p.code FROM User u " +
           "JOIN u.roles r " +
           "JOIN r.permissions p " +
           "WHERE u.id = :userId AND p.status = 1")
    List<String> getUserPermissions(@Param("userId") Long userId);
    
    /**
     * 根据用户名或邮箱模糊查询用户（包含状态）
     */
    @Query("SELECT u FROM User u WHERE " +
           "(LOWER(u.username) LIKE LOWER(CONCAT('%', :username, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :email, '%'))) AND " +
           "u.status = :status")
    org.springframework.data.domain.Page<User> findByUsernameContainingIgnoreCaseOrEmailContainingIgnoreCaseAndStatus(
            @Param("username") String username,
            @Param("email") String email,
            @Param("status") Integer status,
            org.springframework.data.domain.Pageable pageable);
    
    /**
     * 根据用户名或邮箱模糊查询用户
     */
    @Query("SELECT u FROM User u WHERE " +
           "LOWER(u.username) LIKE LOWER(CONCAT('%', :username, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :email, '%'))")
    org.springframework.data.domain.Page<User> findByUsernameContainingIgnoreCaseOrEmailContainingIgnoreCase(
            @Param("username") String username,
            @Param("email") String email,
            org.springframework.data.domain.Pageable pageable);
    
    /**
     * 根据状态查询用户
     */
    org.springframework.data.domain.Page<User> findByStatus(Integer status, org.springframework.data.domain.Pageable pageable);
}