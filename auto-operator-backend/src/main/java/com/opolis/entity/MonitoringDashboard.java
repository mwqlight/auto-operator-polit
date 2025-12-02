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
 * 监控仪表板实体类
 */
@Entity
@Table(name = "monitoring_dashboards")
@Data
@Schema(description = "监控仪表板")
@EntityListeners(AuditingEntityListener.class)
public class MonitoringDashboard implements Persistable<Long> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "ID")
    private Long id;

    @Column(nullable = false)
    @Schema(description = "仪表板名称")
    private String name;

    @Column
    @Schema(description = "仪表板描述")
    private String description;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    @Schema(description = "仪表板类型")
    private DashboardType type;

    @Column(length = 5000)
    @Schema(description = "仪表板配置(JSON)")
    private String config;

    @Column
    @Schema(description = "是否公开")
    private Boolean isPublic;

    @Column
    @Schema(description = "创建者")
    private String createdBy;

    @Column
    @Schema(description = "更新者")
    private String updatedBy;

    @Column
    @Schema(description = "标签")
    private String tags;

    @Column
    @Schema(description = "服务器ID过滤条件")
    private String serverIdsFilter;

    @Column
    @Schema(description = "服务ID过滤条件")
    private String serviceIdsFilter;

    @Column
    @Schema(description = "指标过滤条件")
    private String metricsFilter;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column
    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;

    @Column
    @Schema(description = "查看次数")
    private Integer viewCount;
    
    @Column
    @Schema(description = "是否收藏")
    private Boolean isFavorite;
    
    @Column
    @Schema(description = "创建者")
    private String creator;
    
    @Column
    @Schema(description = "刷新间隔(秒)")
    private Integer refreshInterval;
    
    @Column
    @Schema(description = "过滤条件")
    private String filter;
    
    @Column
    @Schema(description = "标签列表")
    private List<String> tagList;
    
    @Column
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
    
    @Column
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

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
    
    // 手动添加 builder 方法，解决 Lombok 注解处理器问题
    public static MonitoringDashboardBuilder builder() {
        return new MonitoringDashboardBuilder();
    }
    
    public static class MonitoringDashboardBuilder {
        private Long id;
        private String name;
        private String description;
        private DashboardType type;
        private String config;
        private Boolean isPublic;
        private String createdBy;
        private String updatedBy;
        private String tags;
        private String serverIdsFilter;
        private String serviceIdsFilter;
        private String metricsFilter;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private Integer viewCount;
        private Boolean isFavorite;
        private String creator;
        private Integer refreshInterval;
        private String filter;
        private List<String> tagList;
        
        public MonitoringDashboardBuilder id(Long id) {
            this.id = id;
            return this;
        }
        
        public MonitoringDashboardBuilder name(String name) {
            this.name = name;
            return this;
        }
        
        public MonitoringDashboardBuilder description(String description) {
            this.description = description;
            return this;
        }
        
        public MonitoringDashboardBuilder type(DashboardType type) {
            this.type = type;
            return this;
        }
        
        public MonitoringDashboardBuilder config(String config) {
            this.config = config;
            return this;
        }
        
        public MonitoringDashboardBuilder isPublic(Boolean isPublic) {
            this.isPublic = isPublic;
            return this;
        }
        
        public MonitoringDashboardBuilder createdBy(String createdBy) {
            this.createdBy = createdBy;
            return this;
        }
        
        public MonitoringDashboardBuilder updatedBy(String updatedBy) {
            this.updatedBy = updatedBy;
            return this;
        }
        
        public MonitoringDashboardBuilder tags(String tags) {
            this.tags = tags;
            return this;
        }
        
        public MonitoringDashboardBuilder serverIdsFilter(String serverIdsFilter) {
            this.serverIdsFilter = serverIdsFilter;
            return this;
        }
        
        public MonitoringDashboardBuilder serviceIdsFilter(String serviceIdsFilter) {
            this.serviceIdsFilter = serviceIdsFilter;
            return this;
        }
        
        public MonitoringDashboardBuilder metricsFilter(String metricsFilter) {
            this.metricsFilter = metricsFilter;
            return this;
        }
        
        public MonitoringDashboardBuilder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }
        
        public MonitoringDashboardBuilder updatedAt(LocalDateTime updatedAt) {
            this.updatedAt = updatedAt;
            return this;
        }
        
        public MonitoringDashboardBuilder viewCount(Integer viewCount) {
            this.viewCount = viewCount;
            return this;
        }
        
        public MonitoringDashboardBuilder isFavorite(Boolean isFavorite) {
            this.isFavorite = isFavorite;
            return this;
        }
        
        public MonitoringDashboardBuilder creator(String creator) {
            this.creator = creator;
            return this;
        }
        
        public MonitoringDashboardBuilder refreshInterval(Integer refreshInterval) {
            this.refreshInterval = refreshInterval;
            return this;
        }
        
        public MonitoringDashboardBuilder filter(String filter) {
            this.filter = filter;
            return this;
        }
        
        public MonitoringDashboardBuilder tags(List<String> tagList) {
            this.tagList = tagList;
            return this;
        }
        
        public MonitoringDashboardBuilder createTime(LocalDateTime createTime) {
            this.createdAt = createTime;
            return this;
        }
        
        public MonitoringDashboardBuilder updateTime(LocalDateTime updateTime) {
            this.updatedAt = updateTime;
            return this;
        }
        
        public MonitoringDashboard build() {
            MonitoringDashboard dashboard = new MonitoringDashboard();
            dashboard.id = this.id;
            dashboard.name = this.name;
            dashboard.description = this.description;
            dashboard.type = this.type;
            dashboard.config = this.config;
            dashboard.isPublic = this.isPublic;
            dashboard.createdBy = this.createdBy;
            dashboard.updatedBy = this.updatedBy;
            dashboard.tags = this.tags;
            dashboard.serverIdsFilter = this.serverIdsFilter;
            dashboard.serviceIdsFilter = this.serviceIdsFilter;
            dashboard.metricsFilter = this.metricsFilter;
            dashboard.createdAt = this.createdAt;
            dashboard.updatedAt = this.updatedAt;
            dashboard.createdBy = this.creator; // 使用creator作为createdBy
            return dashboard;
        }
    }
    
    // 手动添加 getter 方法，解决 Lombok 注解处理器问题
    public Long getId() {
        return this.id;
    }
    
    public String getName() {
        return this.name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public void setType(DashboardType type) {
        this.type = type;
    }
    
    public void setIsPublic(Boolean isPublic) {
        this.isPublic = isPublic;
    }
    
    public void setConfig(String config) {
        this.config = config;
    }
    
    public void setFilter(String filter) {
        this.filter = filter;
    }
    
    public void setTags(List<String> tags) {
        this.tags = tags;
    }
    
    public void setRefreshInterval(Integer refreshInterval) {
        this.refreshInterval = refreshInterval;
    }
    
    public void setUpdateTime(LocalDateTime updateTime) {
        this.updatedAt = updateTime;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public void setIsFavorite(Boolean isFavorite) {
        this.isFavorite = isFavorite;
    }
    
    public Boolean getIsFavorite() {
        return this.isFavorite;
    }
    
    public String getDescription() {
        return this.description;
    }
    
    public DashboardType getType() {
        return this.type;
    }
    
    public String getConfig() {
        return this.config;
    }
    
    public String getFilter() {
        return this.filter;
    }
    
    public List<String> getTags() {
        return this.tags;
    }
    
    public Integer getRefreshInterval() {
        return this.refreshInterval;
    }
    
    public Boolean getIsPublic() {
        return this.isPublic;
    }
    
    public Integer getViewCount() {
        return this.viewCount;
    }
    
    public String getCreator() {
        return this.creator;
    }
    
    public LocalDateTime getCreateTime() {
        return this.createTime;
    }
    
    public LocalDateTime getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 仪表板类型枚举
     */
    public enum DashboardType {
        SYSTEM("系统监控"),
        APPLICATION("应用监控"),
        BUSINESS("业务监控"),
        CUSTOM("自定义监控");

        private final String description;

        DashboardType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}