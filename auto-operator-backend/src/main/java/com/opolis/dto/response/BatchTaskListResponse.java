package com.opolis.dto.response;

import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

@Data
public class BatchTaskListResponse {
    
    private Long id;
    
    private String name;
    
    private String description;
    
    private String type;
    
    private String status;
    
    private Integer retryCount;
    
    private Integer maxRetries;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime executeTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime completeTime;
    
    private String createdBy;
    
    private Integer serverCount;
    
    private Integer successCount;
    
    private Integer failureCount;
    
    private Integer runningCount;
}