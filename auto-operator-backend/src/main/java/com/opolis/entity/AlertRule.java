package com.opolis.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.domain.Persistable;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 预警规则实体类
 */
@Entity
@Table(name = "alert_rules")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "预警规则")
@EntityListeners(AuditingEntityListener.class)
public class AlertRule implements Persistable<Long> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "ID")
    private Long id;

    @Column(nullable = false)
    @Schema(description = "规则名称")
    private String name;

    @Column(nullable = false)
    @Schema(description = "规则描述")
    private String description;

    @Column(nullable = false)
    @Schema(description = "指标名称")
    private String metricName;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    @Schema(description = "比较操作符")
    private ComparisonOperator operator;

    @Column(nullable = false)
    @Schema(description = "阈值")
    private Double threshold;

    @Column
    @Schema(description = "持续时间(秒)")
    private Integer duration;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    @Schema(description = "严重级别")
    private SeverityLevel severity;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    @Schema(description = "规则状态")
    private RuleStatus status;

    @Column
    @Schema(description = "服务器ID")
    private Long serverId;

    @Column
    @Schema(description = "服务ID")
    private Long serviceId;

    @Column
    @Schema(description = "标签过滤条件")
    private String tagsFilter;

    @Column(length = 2000)
    @Schema(description = "通知配置")
    private String notificationConfig;

    @Column
    @Schema(description = "是否启用静默期")
    private Boolean silenceEnabled;

    @Column
    @Schema(description = "静默期时长(秒)")
    private Integer silenceDuration;

    @Column
    @Schema(description = "创建者")
    private String createdBy;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column
    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
    
    @Column
    @Schema(description = "最后触发时间")
    private LocalDateTime lastTriggerTime;

    @Transient
    private boolean isNew = true;

    @Override
    public boolean isNew() {
        return isNew || id == null;
    }

    @PrePersist
    @PostLoad
    void markNotNew() {
        this.isNew = false;
    }
    
    // 手动添加 setter 方法，解决 Lombok 注解处理器问题
    public void setStatus(RuleStatus status) {
        this.status = status;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public void setMetricName(String metricName) {
        this.metricName = metricName;
    }
    
    public void setOperator(ComparisonOperator operator) {
        this.operator = operator;
    }
    
    public void setThreshold(Double threshold) {
        this.threshold = threshold;
    }
    
    public void setDuration(Integer duration) {
        this.duration = duration;
    }
    
    public void setSeverity(SeverityLevel severity) {
        this.severity = severity;
    }
    
    public void setServerId(Long serverId) {
        this.serverId = serverId;
    }
    
    public void setServiceId(Long serviceId) {
        this.serviceId = serviceId;
    }
    
    public void setTagsFilter(String tagsFilter) {
        this.tagsFilter = tagsFilter;
    }
    
    public void setNotificationConfig(String notificationConfig) {
        this.notificationConfig = notificationConfig;
    }
    
    public void setSilenceEnabled(Boolean silenceEnabled) {
        this.silenceEnabled = silenceEnabled;
    }
    
    public void setSilenceDuration(Integer silenceDuration) {
        this.silenceDuration = silenceDuration;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }
    
    public void setLastTriggerTime(LocalDateTime lastTriggerTime) {
        this.lastTriggerTime = lastTriggerTime;
    }
    
    public Long getId() {
        return this.id;
    }
    
    public String getName() {
        return this.name;
    }
    
    public String getDescription() {
        return this.description;
    }
    
    public String getMetricName() {
        return this.metricName;
    }
    
    public ComparisonOperator getOperator() {
        return this.operator;
    }
    
    public Double getThreshold() {
        return this.threshold;
    }
    
    public Integer getDuration() {
        return this.duration;
    }
    
    public SeverityLevel getSeverity() {
        return this.severity;
    }
    
    public RuleStatus getStatus() {
        return this.status;
    }
    
    public Long getServerId() {
        return this.serverId;
    }
    
    public Long getServiceId() {
        return this.serviceId;
    }
    
    public String getTagsFilter() {
        return this.tagsFilter;
    }
    
    public String getNotificationConfig() {
        return this.notificationConfig;
    }
    
    public Boolean getSilenceEnabled() {
        return this.silenceEnabled;
    }
    
    public Integer getSilenceDuration() {
        return this.silenceDuration;
    }
    
    public String getCreatedBy() {
        return this.createdBy;
    }
    
    public LocalDateTime getCreatedAt() {
        return this.createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return this.updatedAt;
    }
    
    public LocalDateTime getLastTriggerTime() {
        return this.lastTriggerTime;
    }

    /**
     * 比较操作符枚举
     */
    public enum ComparisonOperator {
        GREATER_THAN("大于"),
        GREATER_THAN_OR_EQUAL("大于等于"),
        LESS_THAN("小于"),
        LESS_THAN_OR_EQUAL("小于等于"),
        EQUAL("等于"),
        NOT_EQUAL("不等于"),
        CONTAINS("包含"),
        NOT_CONTAINS("不包含");

        private final String description;

        ComparisonOperator(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 严重级别枚举
     */
    public enum SeverityLevel {
        CRITICAL("严重"),
        HIGH("高"),
        MEDIUM("中"),
        LOW("低"),
        INFO("信息");

        private final String description;

        SeverityLevel(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 规则状态枚举
     */
    public enum RuleStatus {
        ENABLED("启用"),
        DISABLED("禁用"),
        TESTING("测试中");

        private final String description;

        RuleStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}