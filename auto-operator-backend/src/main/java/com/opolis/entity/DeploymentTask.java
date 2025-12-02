package com.opolis.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 部署任务实体类
 */
@Entity
@Table(name = "deployment_task")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class DeploymentTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 任务名称
     */
    @Column(nullable = false, length = 100)
    private String name;

    /**
     * 任务描述
     */
    @Column(length = 500)
    private String description;

    /**
     * 任务类型
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskType taskType;

    /**
     * 任务状态
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskStatus status;

    /**
     * 目标服务器ID
     */
    @Column(name = "server_id", nullable = false)
    private Long serverId;

    /**
     * 目标操作系统ID
     */
    @Column(name = "os_id")
    private Long osId;

    /**
     * 目标服务ID
     */
    @Column(name = "service_id")
    private Long serviceId;

    /**
     * 部署包路径
     */
    @Column(name = "package_path", length = 200)
    private String packagePath;

    /**
     * 部署包大小（MB）
     */
    @Column(name = "package_size")
    private Long packageSize;

    /**
     * 部署包校验和
     */
    @Column(name = "package_checksum", length = 100)
    private String packageChecksum;

    /**
     * 部署脚本路径
     */
    @Column(name = "script_path", length = 200)
    private String scriptPath;

    /**
     * 部署配置（JSON格式）
     */
    @Column(columnDefinition = "TEXT")
    private String configuration;

    /**
     * 部署参数（JSON格式）
     */
    @Column(columnDefinition = "TEXT")
    private String parameters;

    /**
     * 环境变量（JSON格式）
     */
    @Column(columnDefinition = "TEXT")
    private String environmentVariables;

    /**
     * 创建人ID
     */
    @Column(name = "creator_id", nullable = false)
    private Long creatorId;

    /**
     * 创建人姓名
     */
    @Column(name = "creator_name", length = 50)
    private String creatorName;

    /**
     * 执行人ID
     */
    @Column(name = "executor_id")
    private Long executorId;

    /**
     * 执行人姓名
     */
    @Column(name = "executor_name", length = 50)
    private String executorName;

    /**
     * 计划执行时间
     */
    @Column(name = "scheduled_time")
    private LocalDateTime scheduledTime;

    /**
     * 实际开始时间
     */
    @Column(name = "start_time")
    private LocalDateTime startTime;

    /**
     * 实际结束时间
     */
    @Column(name = "end_time")
    private LocalDateTime endTime;

    /**
     * 执行时长（秒）
     */
    private Long duration;

    /**
     * 进度百分比
     */
    private Integer progress;

    /**
     * 当前步骤
     */
    @Column(name = "current_step", length = 100)
    private String currentStep;

    /**
     * 总步骤数
     */
    @Column(name = "total_steps")
    private Integer totalSteps;

    /**
     * 成功步骤数
     */
    @Column(name = "success_steps")
    private Integer successSteps;

    /**
     * 失败步骤数
     */
    @Column(name = "failed_steps")
    private Integer failedSteps;

    /**
     * 错误信息
     */
    @Column(name = "error_message", length = 1000)
    private String errorMessage;

    /**
     * 错误堆栈
     */
    @Column(name = "error_stack", columnDefinition = "TEXT")
    private String errorStack;

    /**
     * 回滚策略
     */
    @Column(name = "rollback_strategy", length = 100)
    private String rollbackStrategy;

    /**
     * 是否启用回滚
     */
    @Column(name = "rollback_enabled")
    private Boolean rollbackEnabled;

    /**
     * 回滚任务ID
     */
    @Column(name = "rollback_task_id")
    private Long rollbackTaskId;

    /**
     * 是否启用通知
     */
    @Column(name = "notification_enabled")
    private Boolean notificationEnabled;

    /**
     * 通知方式
     */
    @Column(name = "notification_methods", length = 100)
    private String notificationMethods;

    /**
     * 通知接收人
     */
    @Column(name = "notification_recipients", length = 200)
    private String notificationRecipients;

    /**
     * 任务标签
     */
    @Column(length = 200)
    private String tags;

    /**
     * 任务优先级
     */
    @Enumerated(EnumType.STRING)
    private Priority priority;

    /**
     * 任务类型枚举
     */
    public enum TaskType {
        OS_INSTALL,        // 操作系统安装
        OS_UPDATE,         // 操作系统更新
        OS_CONFIGURE,      // 操作系统配置
        SERVICE_INSTALL,   // 服务安装
        SERVICE_UPDATE,    // 服务更新
        SERVICE_CONFIGURE, // 服务配置
        SERVICE_START,     // 服务启动
        SERVICE_STOP,      // 服务停止
        SERVICE_RESTART,   // 服务重启
        SERVICE_UNINSTALL, // 服务卸载
        DEPLOY_PACKAGE,    // 部署包
        ROLLBACK,          // 回滚
        CUSTOM             // 自定义
    }

    /**
     * 任务状态枚举
     */
    public enum TaskStatus {
        PENDING,           // 待执行
        SCHEDULED,         // 已调度
        RUNNING,           // 执行中
        SUCCESS,           // 成功
        FAILED,            // 失败
        CANCELLED,         // 已取消
        TIMEOUT,           // 超时
        ROLLING_BACK,      // 回滚中
        ROLLBACK_SUCCESS,  // 回滚成功
        ROLLBACK_FAILED    // 回滚失败
    }

    /**
     * 优先级枚举
     */
    public enum Priority {
        LOW,       // 低
        NORMAL,    // 正常
        HIGH,      // 高
        URGENT     // 紧急
    }
}