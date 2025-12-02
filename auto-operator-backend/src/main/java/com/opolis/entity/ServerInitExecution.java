package com.opolis.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * 服务器初始化执行记录实体类
 */
@Entity
@Table(name = "server_init_execution")
@EntityListeners(AuditingEntityListener.class)
@Data
@EqualsAndHashCode(callSuper = false)
public class ServerInitExecution {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 关联的初始化任务
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "task_id", nullable = false)
    private ServerInitTask initTask;

    /**
     * 关联的服务器
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "server_id", nullable = false)
    private Server server;

    /**
     * 执行状态
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ServerInitTask.InitTaskStatus status;

    /**
     * 执行输出
     */
    @Column(columnDefinition = "TEXT")
    private String output;

    /**
     * 错误信息
     */
    @Column(columnDefinition = "TEXT")
    private String error;

    /**
     * 退出码
     */
    private Integer exitCode;

    /**
     * 开始时间
     */
    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime startTime;

    /**
     * 更新时间
     */
    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updateTime;

    /**
     * 结束时间
     */
    private LocalDateTime endTime;

    /**
     * 执行时长（秒）
     */
    private Integer duration;

    /**
     * 重试次数
     */
    @Column(nullable = false)
    private Integer retryCount = 0;
}