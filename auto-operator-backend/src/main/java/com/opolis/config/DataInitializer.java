package com.opolis.config;

import com.opolis.entity.User;
import com.opolis.entity.Role;
import com.opolis.entity.Permission;
import com.opolis.repository.UserRepository;
import com.opolis.repository.RoleRepository;
import com.opolis.repository.PermissionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 数据初始化器
 * 
 * @author Auto Operator Team
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Override
    @Transactional
    public void run(String... args) throws Exception {
        log.info("开始初始化数据...");
        
        // 初始化权限
        initPermissions();
        
        // 初始化角色
        initRoles();
        
        // 初始化用户
        initUsers();
        
        log.info("数据初始化完成");
    }
    
    /**
     * 初始化权限
     */
    private void initPermissions() {
        if (permissionRepository.count() == 0) {
            List<Permission> permissions = Arrays.asList(
                    Permission.builder().code("dashboard:view").name("查看仪表盘").description("查看系统仪表盘").build(),
                    Permission.builder().code("server:view").name("查看服务器").description("查看服务器列表和详情").build(),
                    Permission.builder().code("server:add").name("添加服务器").description("添加新服务器").build(),
                    Permission.builder().code("server:edit").name("编辑服务器").description("编辑服务器信息").build(),
                    Permission.builder().code("server:delete").name("删除服务器").description("删除服务器").build(),
                    Permission.builder().code("server:execute").name("执行命令").description("在服务器上执行命令").build(),
                    Permission.builder().code("batch-task:view").name("查看批量任务").description("查看批量执行任务").build(),
                    Permission.builder().code("batch-task:create").name("创建批量任务").description("创建新的批量任务").build(),
                    Permission.builder().code("batch-task:update").name("更新批量任务").description("更新批量任务信息").build(),
                    Permission.builder().code("batch-task:delete").name("删除批量任务").description("删除批量任务").build(),
                    Permission.builder().code("batch-task:execute").name("执行批量任务").description("执行批量任务").build(),
                    Permission.builder().code("batch-task:stop").name("停止批量任务").description("停止正在执行的批量任务").build(),
                    Permission.builder().code("batch-task:retry").name("重试批量任务").description("重试失败的批量任务").build(),
                    Permission.builder().code("user:view").name("查看用户").description("查看用户列表和详情").build(),
                    Permission.builder().code("user:add").name("添加用户").description("添加新用户").build(),
                    Permission.builder().code("user:edit").name("编辑用户").description("编辑用户信息").build(),
                    Permission.builder().code("user:delete").name("删除用户").description("删除用户").build(),
                    Permission.builder().code("role:view").name("查看角色").description("查看角色列表和详情").build(),
                    Permission.builder().code("role:add").name("添加角色").description("添加新角色").build(),
                    Permission.builder().code("role:edit").name("编辑角色").description("编辑角色信息").build(),
                    Permission.builder().code("role:delete").name("删除角色").description("删除角色").build(),
                    Permission.builder().code("system:config").name("系统配置").description("修改系统配置").build()
            );
            
            permissionRepository.saveAll(permissions);
            log.info("初始化权限数据完成");
        }
    }
    
    /**
     * 初始化角色
     */
    private void initRoles() {
        if (roleRepository.count() == 0) {
            // 获取所有权限
            List<Permission> allPermissions = permissionRepository.findAll();
            
            // 创建管理员角色
            Role adminRole = Role.builder()
                    .code("ADMIN")
                    .name("管理员")
                    .description("系统管理员，拥有所有权限")
                    .permissions(new HashSet<>())
                    .build();
            
            // 创建操作员角色
            List<Permission> operatorPermissions = allPermissions.stream()
                    .filter(p -> !p.getCode().equals("system:config") && 
                                 !p.getCode().startsWith("user:") && 
                                 !p.getCode().startsWith("role:"))
                    .toList();
            
            Role operatorRole = Role.builder()
                    .code("OPERATOR")
                    .name("操作员")
                    .description("系统操作员，可以管理服务器和执行任务")
                    .permissions(new HashSet<>())
                    .build();
            
            // 创建只读角色
            List<Permission> viewerPermissions = allPermissions.stream()
                    .filter(p -> p.getCode().endsWith(":view"))
                    .toList();
            
            Role viewerRole = Role.builder()
                    .code("VIEWER")
                    .name("查看者")
                    .description("只读用户，只能查看信息")
                    .permissions(new HashSet<>())
                    .build();
            
            // 先保存角色，再设置权限关系
            roleRepository.saveAll(Arrays.asList(adminRole, operatorRole, viewerRole));
            
            // 设置权限关系
            adminRole.setPermissions(new HashSet<>(allPermissions));
            operatorRole.setPermissions(new HashSet<>(operatorPermissions));
            viewerRole.setPermissions(new HashSet<>(viewerPermissions));
            
            // 再次保存角色
            roleRepository.saveAll(Arrays.asList(adminRole, operatorRole, viewerRole));
            
            log.info("初始化角色数据完成");
        }
    }
    
    /**
     * 初始化用户
     */
    private void initUsers() {
        if (userRepository.count() == 0) {
            // 获取管理员角色
            Role adminRole = roleRepository.findByCode("ADMIN")
                    .orElseThrow(() -> new RuntimeException("管理员角色不存在"));
            
            // 创建默认管理员用户
            User admin = User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123"))
                    .email("admin@opolis.com")
                    .nickname("系统管理员")
                    .status(1)
                    .roles(Set.of(adminRole))
                    .createTime(LocalDateTime.now())
                    .updateTime(LocalDateTime.now())
                    .build();
            
            userRepository.save(admin);
            log.info("初始化用户数据完成");
        }
    }
}