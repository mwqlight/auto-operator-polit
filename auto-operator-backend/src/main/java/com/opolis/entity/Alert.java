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
 * 告警实体类
 * 
 * @author Auto Operator Team
 */
@Entity
@Table(name = "alerts")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Alert {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "告警标题不能为空")
    @Column(nullable = false)
    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @NotNull(message = "告警级别不能为空")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AlertLevel level;
    
    @NotNull(message = "服务器ID不能为空")
    @Column(name = "server_id", nullable = false)
    private Long serverId;
    
    @Column(name = "server_name")
    private String serverName;
    
    @Column
    private String source;
    
    @Column
    private String metric;
    
    @Column
    private Double threshold;
    
    @Column
    private Double currentValue;
    
    @Column(name = "is_resolved")
    @Builder.Default
    private Boolean isResolved = false;
    
    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;
    
    @Column(name = "resolved_by")
    private String resolvedBy;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // 手动添加 getter 方法，解决 Lombok 注解处理器问题
    public Long getId() {
        return this.id;
    }
    
    public String getTitle() {
        return this.title;
    }
    
    public String getDescription() {
        return this.description;
    }
    
    public String getServerName() {
        return this.serverName;
    }
    
    public AlertLevel getLevel() {
        return this.level;
    }
    
    public LocalDateTime getCreatedAt() {
        return this.createdAt;
    }
    
    /**
     * 告警级别枚举
     */
    public enum AlertLevel {
        CRITICAL("严重"),
        WARNING("警告"),
        INFO("信息");
        
        private final String description;
        
        AlertLevel(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
}