package com.opolis.service.impl;

import com.opolis.dto.request.AiConversationRequest;
import com.opolis.dto.request.AiMessageRequest;
import com.opolis.dto.response.AiConversationResponse;
import com.opolis.dto.response.AiMessageResponse;
import com.opolis.entity.AiConversation;
import com.opolis.entity.AiMessage;
import com.opolis.repository.AiConversationRepository;
import com.opolis.repository.AiMessageRepository;
import com.opolis.service.AiAssistantService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AiAssistantServiceImpl implements AiAssistantService {
    
    private final AiConversationRepository conversationRepository;
    private final AiMessageRepository messageRepository;
    
    @Override
    @Transactional
    public AiConversationResponse createConversation(AiConversationRequest request, Long userId) {
        AiConversation conversation = AiConversation.builder()
                .userId(userId)
                .title(request.getTitle())
                .build();
        
        conversation = conversationRepository.save(conversation);
        
        return AiConversationResponse.builder()
                .id(conversation.getId())
                .title(conversation.getTitle())
                .createdAt(conversation.getCreatedAt())
                .updatedAt(conversation.getUpdatedAt())
                .build();
    }
    
    @Override
    public List<AiConversationResponse> getUserConversations(Long userId) {
        List<AiConversation> conversations = conversationRepository.findByUserIdOrderByUpdatedAtDesc(userId);
        
        return conversations.stream()
                .map(conversation -> AiConversationResponse.builder()
                        .id(conversation.getId())
                        .title(conversation.getTitle())
                        .createdAt(conversation.getCreatedAt())
                        .updatedAt(conversation.getUpdatedAt())
                        .build())
                .collect(Collectors.toList());
    }
    
    @Override
    public List<AiMessageResponse> getConversationMessages(Long conversationId) {
        List<AiMessage> messages = messageRepository.findByConversationIdOrderByCreatedAtAsc(conversationId);
        
        return messages.stream()
                .map(message -> AiMessageResponse.builder()
                        .id(message.getId())
                        .conversationId(message.getConversation().getId())
                        .role(message.getRole())
                        .content(message.getContent())
                        .createdAt(message.getCreatedAt())
                        .build())
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public AiMessageResponse sendMessage(AiMessageRequest request, Long userId) {
        // 获取或创建对话
        AiConversation conversation;
        if (request.getConversationId() != null) {
            conversation = conversationRepository.findById(request.getConversationId())
                    .orElseThrow(() -> new RuntimeException("对话不存在"));
            
            // 验证对话是否属于当前用户
            if (!conversation.getUserId().equals(userId)) {
                throw new RuntimeException("无权访问该对话");
            }
        } else {
            // 创建新对话
            conversation = AiConversation.builder()
                    .userId(userId)
                    .title("新对话")
                    .build();
            conversation = conversationRepository.save(conversation);
        }
        
        // 保存用户消息
        AiMessage userMessage = AiMessage.builder()
                .conversation(conversation)
                .role("user")
                .content(request.getContent())
                .build();
        userMessage = messageRepository.save(userMessage);
        
        // 生成AI回复
        String aiResponse = generateAiResponse(request.getContent());
        
        // 保存AI回复
        AiMessage assistantMessage = AiMessage.builder()
                .conversation(conversation)
                .role("assistant")
                .content(aiResponse)
                .build();
        assistantMessage = messageRepository.save(assistantMessage);
        
        return AiMessageResponse.builder()
                .id(assistantMessage.getId())
                .conversationId(assistantMessage.getConversation().getId())
                .role(assistantMessage.getRole())
                .content(assistantMessage.getContent())
                .createdAt(assistantMessage.getCreatedAt())
                .build();
    }
    
    @Override
    @Transactional
    public void deleteConversation(Long conversationId, Long userId) {
        AiConversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new RuntimeException("对话不存在"));
        
        // 验证对话是否属于当前用户
        if (!conversation.getUserId().equals(userId)) {
            throw new RuntimeException("无权删除该对话");
        }
        
        // 删除对话及其所有消息
        messageRepository.deleteByConversationId(conversationId);
        conversationRepository.deleteById(conversationId);
    }
    
    /**
     * 生成AI回复
     * 这里是简化版本，实际应用中可以集成真实的AI服务
     */
    private String generateAiResponse(String userMessage) {
        // 简单的规则回复，实际应用中可以调用AI服务API
        if (userMessage.contains("服务器") && userMessage.contains("状态")) {
            return "根据当前监控数据，所有服务器运行正常。CPU使用率平均45%，内存使用率平均60%，磁盘使用率平均40%。";
        } else if (userMessage.contains("部署") || userMessage.contains("发布")) {
            return "部署流程如下：\n1. 准备部署环境\n2. 上传应用包\n3. 执行部署脚本\n4. 验证部署结果\n5. 更新负载均衡配置\n\n需要我帮您执行部署吗？";
        } else if (userMessage.contains("监控") || userMessage.contains("告警")) {
            return "当前监控系统状态正常，最近24小时内有3个告警，已全部处理完毕。主要告警类型：CPU使用率过高、磁盘空间不足、服务响应超时。";
        } else if (userMessage.contains("故障") || userMessage.contains("问题")) {
            return "故障诊断流程：\n1. 确认故障现象\n2. 检查系统日志\n3. 分析资源使用情况\n4. 定位问题根源\n5. 制定解决方案\n\n请描述具体的故障现象，我将为您提供详细的诊断步骤。";
        } else {
            return "我是您的智能运维助手，可以帮助您处理以下问题：\n• 服务器状态查询\n• 应用部署与发布\n• 系统监控与告警\n• 故障诊断与处理\n• 运维知识查询\n\n请告诉我您需要什么帮助？";
        }
    }
}