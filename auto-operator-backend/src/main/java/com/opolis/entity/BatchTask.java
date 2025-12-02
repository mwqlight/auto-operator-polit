package com.opolis.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "batch_task")
public class BatchTask {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 100)
    private String name;
    
    @Column(length = 500)
    private String description;
    
    @Column(nullable = false, length = 20)
    private String type;
    
    @Column(nullable = false, length = 20)
    private String status;
    
    @Column(columnDefinition = "TEXT")
    private String command;
    
    @Column(columnDefinition = "TEXT")
    private String script;
    
    @Column(nullable = false)
    private Integer timeoutSeconds = 300;
    
    @Column(nullable = false)
    private Integer retryCount = 0;
    
    @Column(nullable = false)
    private Integer maxRetries = 3;
    
    @Column(columnDefinition = "TEXT")
    private String parameters;
    
    @CreationTimestamp
    @Column(name = "create_time", nullable = false, updatable = false)
    private LocalDateTime createTime;
    
    @UpdateTimestamp
    @Column(name = "update_time", nullable = false)
    private LocalDateTime updateTime;
    
    @Column(name = "execute_time")
    private LocalDateTime executeTime;
    
    @Column(name = "complete_time")
    private LocalDateTime completeTime;
    
    @Column(nullable = false, length = 50)
    private String createdBy;
    
    @OneToMany(mappedBy = "batchTask", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<BatchTaskExecution> executions;
    
    @OneToMany(mappedBy = "batchTask", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<BatchTaskServer> taskServers;
}