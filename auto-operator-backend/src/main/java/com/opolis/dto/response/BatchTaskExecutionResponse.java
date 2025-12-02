package com.opolis.dto.response;

import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

@Data
public class BatchTaskExecutionResponse {
    
    private Long id;
    
    private Long taskId;
    
    private ServerResponse server;
    
    private String status;
    
    private String output;
    
    private String error;
    
    private Integer exitCode;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;
    
    private Integer duration;
    
    private Integer retryCount;
}