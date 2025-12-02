package com.opolis.service;

import com.opolis.dto.request.AiConversationRequest;
import com.opolis.dto.request.AiMessageRequest;
import com.opolis.dto.response.AiConversationResponse;
import com.opolis.dto.response.AiMessageResponse;

import java.util.List;

public interface AiAssistantService {
    
    /**
     * 创建新的对话
     */
    AiConversationResponse createConversation(AiConversationRequest request, Long userId);
    
    /**
     * 获取用户的所有对话
     */
    List<AiConversationResponse> getUserConversations(Long userId);
    
    /**
     * 获取对话中的所有消息
     */
    List<AiMessageResponse> getConversationMessages(Long conversationId);
    
    /**
     * 发送消息并获取AI回复
     */
    AiMessageResponse sendMessage(AiMessageRequest request, Long userId);
    
    /**
     * 删除对话
     */
    void deleteConversation(Long conversationId, Long userId);
}