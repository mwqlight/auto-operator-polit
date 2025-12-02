package com.opolis.controller;

import com.opolis.common.response.ApiResponse;
import com.opolis.dto.request.AiConversationRequest;
import com.opolis.dto.request.AiMessageRequest;
import com.opolis.dto.response.AiConversationResponse;
import com.opolis.dto.response.AiMessageResponse;
import com.opolis.service.AiAssistantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/v1/ai-assistant")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "AI助手", description = "AI运维助手相关接口")
public class AiAssistantController {
    
    private final AiAssistantService aiAssistantService;
    
    @PostMapping("/conversations")
    @Operation(summary = "创建新对话", description = "创建一个新的AI对话")
    public ResponseEntity<ApiResponse<AiConversationResponse>> createConversation(
            @Valid @RequestBody AiConversationRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        Long userId = Long.parseLong(userDetails.getUsername());
        AiConversationResponse response = aiAssistantService.createConversation(request, userId);
        
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @GetMapping("/conversations")
    @Operation(summary = "获取用户对话列表", description = "获取当前用户的所有对话")
    public ResponseEntity<ApiResponse<List<AiConversationResponse>>> getUserConversations(
            @AuthenticationPrincipal UserDetails userDetails) {
        
        Long userId = Long.parseLong(userDetails.getUsername());
        List<AiConversationResponse> conversations = aiAssistantService.getUserConversations(userId);
        
        return ResponseEntity.ok(ApiResponse.success(conversations));
    }
    
    @GetMapping("/conversations/{conversationId}/messages")
    @Operation(summary = "获取对话消息", description = "获取指定对话中的所有消息")
    public ResponseEntity<ApiResponse<List<AiMessageResponse>>> getConversationMessages(
            @Parameter(description = "对话ID") @PathVariable Long conversationId,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        // 这里可以添加权限验证，确保用户有权访问该对话
        List<AiMessageResponse> messages = aiAssistantService.getConversationMessages(conversationId);
        
        return ResponseEntity.ok(ApiResponse.success(messages));
    }
    
    @PostMapping("/messages")
    @Operation(summary = "发送消息", description = "向AI助手发送消息并获取回复")
    public ResponseEntity<ApiResponse<AiMessageResponse>> sendMessage(
            @Valid @RequestBody AiMessageRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        Long userId = Long.parseLong(userDetails.getUsername());
        AiMessageResponse response = aiAssistantService.sendMessage(request, userId);
        
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @DeleteMapping("/conversations/{conversationId}")
    @Operation(summary = "删除对话", description = "删除指定的对话及其所有消息")
    public ResponseEntity<ApiResponse<Void>> deleteConversation(
            @Parameter(description = "对话ID") @PathVariable Long conversationId,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        Long userId = Long.parseLong(userDetails.getUsername());
        aiAssistantService.deleteConversation(conversationId, userId);
        
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}