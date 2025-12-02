package com.opolis.dto.response;

import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

@Data
public class ServerResponse {
    
    private Long id;
    
    private String name;
    
    private String host;
    
    private Integer port;
    
    private String username;
    
    private String status;
    
    private String osType;
    
    private String osVersion;
    
    private String cpuCores;
    
    private String memory;
    
    private String disk;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastCheckTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}