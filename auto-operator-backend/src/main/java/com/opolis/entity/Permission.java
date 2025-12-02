package com.opolis.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * 权限实体类
 * 
 * @author Auto Operator Team
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "sys_permission")
public class Permission {
    
    /**
     * 权限ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 权限名称
     */
    @NotBlank(message = "权限名称不能为空")
    @Size(max = 50, message = "权限名称长度不能超过50个字符")
    @Column(name = "name", nullable = false, length = 50)
    private String name;
    
    /**
     * 权限编码
     */
    @NotBlank(message = "权限编码不能为空")
    @Size(max = 100, message = "权限编码长度不能超过100个字符")
    @Column(name = "code", nullable = false, length = 100, unique = true)
    private String code;
    
    /**
     * 权限类型（1：菜单，2：按钮）
     */
    @Builder.Default
    @Column(name = "type", nullable = false)
    private Integer type = 1;
    
    /**
     * 父权限ID
     */
    @Column(name = "parent_id")
    private Long parentId;
    
    /**
     * 权限路径
     */
    @Column(name = "path", length = 200)
    private String path;
    
    /**
     * 组件路径
     */
    @Column(name = "component", length = 200)
    private String component;
    
    /**
     * 权限图标
     */
    @Column(name = "icon", length = 100)
    private String icon;
    
    /**
     * 权限描述
     */
    @Column(name = "description", length = 200)
    private String description;
    
    /**
     * 权限状态（0：禁用，1：启用）
     */
    @Builder.Default
    @Column(name = "status", nullable = false)
    private Integer status = 1;
    
    /**
     * 是否外链（0：否，1：是）
     */
    @Builder.Default
    @Column(name = "is_external", nullable = false)
    private Boolean isExternal = false;
    
    /**
     * 是否缓存（0：否，1：是）
     */
    @Builder.Default
    @Column(name = "is_cache", nullable = false)
    private Boolean isCache = false;
    
    /**
     * 是否隐藏（0：否，1：是）
     */
    @Builder.Default
    @Column(name = "is_hidden", nullable = false)
    private Boolean isHidden = false;
    
    /**
     * 排序
     */
    @Builder.Default
    @Column(name = "sort_order")
    private Integer sortOrder = 0;
    
    /**
     * 层级
     */
    @Builder.Default
    @Column(name = "level")
    private Integer level = 1;
    
    /**
     * 子权限
     */
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private List<Permission> children;
    
    /**
     * 权限角色
     */
    @ManyToMany(mappedBy = "permissions")
    private Set<Role> roles;
    
    /**
     * 创建时间
     */
    @Builder.Default
    @Column(name = "create_time", updatable = false)
    private LocalDateTime createTime = LocalDateTime.now();
    
    /**
     * 更新时间
     */
    @Builder.Default
    @Column(name = "update_time")
    private LocalDateTime updateTime = LocalDateTime.now();
    
    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;
    
    /**
     * JPA生命周期回调 - 更新前设置更新时间
     */
    @PreUpdate
    public void preUpdate() {
        this.updateTime = LocalDateTime.now();
    }
    
    // 手动添加 getter/setter 方法，解决 Lombok 注解处理器问题
    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getName() {
        return this.name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getCode() {
        return this.code;
    }
    
    public void setCode(String code) {
        this.code = code;
    }
    
    public Integer getType() {
        return this.type;
    }
    
    public void setType(Integer type) {
        this.type = type;
    }
    
    public Long getParentId() {
        return this.parentId;
    }
    
    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }
    
    public String getPath() {
        return this.path;
    }
    
    public void setPath(String path) {
        this.path = path;
    }
    
    public String getComponent() {
        return this.component;
    }
    
    public void setComponent(String component) {
        this.component = component;
    }
    
    public String getIcon() {
        return this.icon;
    }
    
    public void setIcon(String icon) {
        this.icon = icon;
    }
    
    public String getDescription() {
        return this.description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Integer getStatus() {
        return this.status;
    }
    
    public void setStatus(Integer status) {
        this.status = status;
    }
    
    public Boolean getIsExternal() {
        return this.isExternal;
    }
    
    public void setIsExternal(Boolean isExternal) {
        this.isExternal = isExternal;
    }
    
    public Boolean getIsCache() {
        return this.isCache;
    }
    
    public void setIsCache(Boolean isCache) {
        this.isCache = isCache;
    }
    
    public Boolean getIsHidden() {
        return this.isHidden;
    }
    
    public void setIsHidden(Boolean isHidden) {
        this.isHidden = isHidden;
    }
    
    public Integer getSortOrder() {
        return this.sortOrder;
    }
    
    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }
    
    public Integer getLevel() {
        return this.level;
    }
    
    public void setLevel(Integer level) {
        this.level = level;
    }
    
    public List<Permission> getChildren() {
        return this.children;
    }
    
    public void setChildren(List<Permission> children) {
        this.children = children;
    }
    
    public Set<Role> getRoles() {
        return this.roles;
    }
    
    public void setRoles(Set<Role> roles) {
        this.roles = roles;
    }
    
    public LocalDateTime getCreateTime() {
        return this.createTime;
    }
    
    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
    
    public LocalDateTime getUpdateTime() {
        return this.updateTime;
    }
    
    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }
    
    public String getRemark() {
        return this.remark;
    }
    
    public void setRemark(String remark) {
        this.remark = remark;
    }
}