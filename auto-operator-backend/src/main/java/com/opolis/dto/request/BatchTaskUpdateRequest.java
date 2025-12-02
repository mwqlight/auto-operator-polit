package com.opolis.dto.request;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import java.util.List;

@Data
public class BatchTaskUpdateRequest {
    
    @NotBlank(message = "任务名称不能为空")
    private String name;
    
    private String description;
    
    private String command;
    
    private String script;
    
    @Min(value = 1, message = "超时时间至少为1秒")
    @Max(value = 3600, message = "超时时间不能超过3600秒")
    private Integer timeoutSeconds;
    
    @Min(value = 0, message = "重试次数不能小于0")
    @Max(value = 10, message = "重试次数不能超过10次")
    private Integer maxRetries;
    
    private String parameters;
    
    private List<Long> serverIds;
}