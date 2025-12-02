package com.opolis.dto.response;

import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class BatchTaskDetailResponse {
    
    private Long id;
    
    private String name;
    
    private String description;
    
    private String type;
    
    private String status;
    
    private String command;
    
    private String script;
    
    private Integer timeoutSeconds;
    
    private Integer retryCount;
    
    private Integer maxRetries;
    
    private String parameters;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime executeTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime completeTime;
    
    private String createdBy;
    
    private List<BatchTaskExecutionResponse> executions;
    
    private List<ServerResponse> servers;
}