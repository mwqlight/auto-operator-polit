package com.opolis.dto.request;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import java.util.List;

@Data
public class BatchTaskExecuteRequest {
    
    @NotNull(message = "任务ID不能为空")
    private Long taskId;
    
    private List<Long> serverIds;
    
    private String parameters;
}