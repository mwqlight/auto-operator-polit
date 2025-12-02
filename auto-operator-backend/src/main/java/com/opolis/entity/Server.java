package com.opolis.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * 服务器实体类
 * 
 * @author Auto Operator Team
 */
@Entity
@Table(name = "servers")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Server {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "服务器名称不能为空")
    @Column(nullable = false)
    private String name;
    
    @NotBlank(message = "主机名不能为空")
    @Column(nullable = false)
    private String hostname;
    
    @NotBlank(message = "IP地址不能为空")
    @Column(nullable = false)
    private String ipAddress;
    
    @NotNull(message = "状态不能为空")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ServerStatus status;
    
    @NotNull(message = "类型不能为空")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ServerType type;
    
    @NotBlank(message = "位置不能为空")
    @Column(nullable = false)
    private String location;
    
    @Column
    private String operatingSystem;
    
    @Column
    private String osVersion;
    
    @Column
    private Integer cpuCores;
    
    @Column
    private Long memoryGB;
    
    @Column
    private Long storageGB;
    
    @Column
    private Double cpuUsage;
    
    @Column
    private Double memoryUsage;
    
    @Column
    private Double storageUsage;
    
    @Column
    private Double networkUsage;
    
    @Column
    private Double latitude;
    
    @Column
    private Double longitude;
    
    @Column
    private String description;
    
    @Column
    private String tags;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Column(name = "last_check_at")
    private LocalDateTime lastCheckAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // 手动添加 getter 方法，以防 Lombok 注解不生效
    public Long getId() {
        return this.id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getName() {
        return this.name;
    }
    
    public ServerStatus getStatus() {
        return this.status;
    }
    
    public ServerType getType() {
        return this.type;
    }
    
    /**
     * 服务器状态枚举
     */
    public enum ServerStatus {
        ONLINE("在线"),
        OFFLINE("离线"),
        WARNING("告警"),
        MAINTENANCE("维护中");
        
        private final String description;
        
        ServerStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 服务器类型枚举
     */
    public enum ServerType {
        PHYSICAL("物理机"),
        VIRTUAL("虚拟机"),
        CLOUD("云主机"),
        CONTAINER("容器");
        
        private final String description;
        
        ServerType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
}