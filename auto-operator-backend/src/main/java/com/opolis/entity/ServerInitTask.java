package com.opolis.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 服务器初始化任务实体类
 */
@Entity
@Table(name = "server_init_task")
@EntityListeners(AuditingEntityListener.class)
@Data
@EqualsAndHashCode(callSuper = false)
public class ServerInitTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 任务名称
     */
    @Column(nullable = false)
    private String name;

    /**
     * 任务描述
     */
    private String description;

    /**
     * 任务类型
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InitTaskType type;

    /**
     * 任务状态
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InitTaskStatus status;

    /**
     * 初始化脚本内容
     */
    @Column(columnDefinition = "TEXT")
    private String script;

    /**
     * 初始化参数，JSON格式
     */
    @Column(columnDefinition = "TEXT")
    private String parameters;

    /**
     * 超时时间（秒）
     */
    @Column(nullable = false)
    private Integer timeoutSeconds = 600;

    /**
     * 最大重试次数
     */
    @Column(nullable = false)
    private Integer maxRetries = 0;

    /**
     * 当前重试次数
     */
    @Column(nullable = false)
    private Integer retryCount = 0;

    /**
     * 创建者
     */
    @Column(nullable = false)
    private String createdBy;

    /**
     * 创建时间
     */
    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updateTime;

    /**
     * 执行时间
     */
    private LocalDateTime executeTime;

    /**
     * 完成时间
     */
    private LocalDateTime completeTime;

    /**
     * 关联的服务器
     */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "server_init_task_server",
        joinColumns = @JoinColumn(name = "task_id"),
        inverseJoinColumns = @JoinColumn(name = "server_id")
    )
    private List<Server> servers;

    /**
     * 执行记录
     */
    @OneToMany(mappedBy = "initTask", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ServerInitExecution> executions;

    /**
     * 初始化任务类型枚举
     */
    public enum InitTaskType {
        SYSTEM_INIT,        // 系统初始化
        SECURITY_HARDEN,    // 安全加固
        NETWORK_CONFIG,     // 网络配置
        STORAGE_CONFIG,     // 存储配置
        SERVICE_DEPLOY,     // 服务部署
        CUSTOM             // 自定义
    }

    /**
     * 初始化任务状态枚举
     */
    public enum InitTaskStatus {
        PENDING,           // 待执行
        RUNNING,           // 运行中
        SUCCESS,           // 成功
        FAILED,            // 失败
        PARTIAL_FAILED,    // 部分失败
        STOPPED            // 已停止
    }
}