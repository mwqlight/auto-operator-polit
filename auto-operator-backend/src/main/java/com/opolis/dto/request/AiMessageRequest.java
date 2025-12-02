package com.opolis.dto.request;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;

@Data
public class AiMessageRequest {
    
    @NotBlank(message = "消息内容不能为空")
    private String content;
    
    private Long conversationId;
}