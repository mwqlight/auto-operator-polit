package com.opolis.dto.request;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;

@Data
public class AiConversationRequest {
    
    @NotBlank(message = "对话标题不能为空")
    private String title;
}