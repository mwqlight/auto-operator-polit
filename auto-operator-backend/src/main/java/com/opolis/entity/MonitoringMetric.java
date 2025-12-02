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
 * 监控指标实体类
 */
@Entity
@Table(name = "monitoring_metrics")
@Data
@Schema(description = "监控指标")
@EntityListeners(AuditingEntityListener.class)
public class MonitoringMetric implements Persistable<Long> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "ID")
    private Long id;

    @Column(nullable = false)
    @Schema(description = "指标名称")
    private String name;

    @Column(nullable = false)
    @Schema(description = "指标类型")
    private String type;

    @Column(nullable = false)
    @Schema(description = "指标值")
    private Double value;

    @Column
    @Schema(description = "指标单位")
    private String unit;

    @Column
    @Schema(description = "服务器ID")
    private Long serverId;

    @Column
    @Schema(description = "服务ID")
    private Long serviceId;

    @Column
    @Schema(description = "标签")
    private String tags;

    @Column(length = 2000)
    @Schema(description = "附加信息")
    private String metadata;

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

    /**
     * 指标类型枚举
     */
    public enum MetricType {
        SYSTEM("系统指标"),
        APPLICATION("应用指标"),
        BUSINESS("业务指标"),
        CUSTOM("自定义指标");

        private final String description;

        MetricType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 指标类别枚举
     */
    public enum MetricCategory {
        CPU("CPU"),
        MEMORY("内存"),
        DISK("磁盘"),
        NETWORK("网络"),
        PERFORMANCE("性能"),
        AVAILABILITY("可用性"),
        ERROR("错误"),
        THROUGHPUT("吞吐量"),
        RESPONSE_TIME("响应时间"),
        CUSTOM("自定义");

        private final String description;

        MetricCategory(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}