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

/**
 * 预警记录实体类
 */
@Entity
@Table(name = "alert_records")
@Data
@Schema(description = "预警记录")
@EntityListeners(AuditingEntityListener.class)
public class AlertRecord implements Persistable<Long> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "ID")
    private Long id;

    @Column(nullable = false)
    @Schema(description = "预警规则ID")
    private Long ruleId;

    @Column(nullable = false)
    @Schema(description = "预警规则名称")
    private String ruleName;

    @Column(nullable = false)
    @Schema(description = "指标名称")
    private String metricName;

    @Column(nullable = false)
    @Schema(description = "当前值")
    private Double currentValue;

    @Column(nullable = false)
    @Schema(description = "阈值")
    private Double threshold;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    @Schema(description = "严重级别")
    private AlertRule.SeverityLevel severity;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    @Schema(description = "预警状态")
    private AlertStatus status;

    @Column
    @Schema(description = "服务器ID")
    private Long serverId;

    @Column
    @Schema(description = "服务ID")
    private Long serviceId;

    @Column
    @Schema(description = "服务器名称")
    private String serverName;

    @Column
    @Schema(description = "服务名称")
    private String serviceName;

    @Column(length = 2000)
    @Schema(description = "预警消息")
    private String message;

    @Column(length = 2000)
    @Schema(description = "附加信息")
    private String metadata;

    @Column
    @Schema(description = "是否已通知")
    private Boolean notified;

    @Column
    @Schema(description = "通知时间")
    private LocalDateTime notifiedAt;

    @Column
    @Schema(description = "确认人")
    private String acknowledgedBy;

    @Column
    @Schema(description = "确认时间")
    private LocalDateTime acknowledgedAt;

    @Column
    @Schema(description = "解决时间")
    private LocalDateTime resolvedAt;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column
    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;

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
    
    // 实现 Persistable 接口的 getId 方法
    @Override
    public Long getId() {
        return this.id;
    }

    /**
     * 预警状态枚举
     */
    public enum AlertStatus {
        FIRING("触发中"),
        RESOLVED("已解决"),
        SILENCED("已静默"),
        ACKNOWLEDGED("已确认");

        private final String description;

        AlertStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}