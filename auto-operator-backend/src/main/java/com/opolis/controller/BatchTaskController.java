package com.opolis.controller;

import com.opolis.common.response.ApiResponse;
import com.opolis.common.response.PageResponse;
import com.opolis.dto.request.BatchTaskCreateRequest;
import com.opolis.dto.request.BatchTaskExecuteRequest;
import com.opolis.dto.request.BatchTaskUpdateRequest;
import com.opolis.dto.response.BatchTaskDetailResponse;
import com.opolis.dto.response.BatchTaskListResponse;
import com.opolis.service.BatchTaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/batch-task")
@RequiredArgsConstructor
@Tag(name = "批量任务管理", description = "批量任务相关接口")
public class BatchTaskController {
    
    private final BatchTaskService batchTaskService;
    
    @PostMapping
    @Operation(summary = "创建批量任务", description = "创建新的批量任务")
    @PreAuthorize("hasPermission('batch-task:create')")
    public ApiResponse<Long> createBatchTask(@Valid @RequestBody BatchTaskCreateRequest request) {
        log.info("创建批量任务: {}", request.getName());
        // TODO: 从当前登录用户获取用户名
        String createdBy = "admin";
        Long taskId = batchTaskService.createBatchTask(request, createdBy);
        return ApiResponse.success(taskId);
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "更新批量任务", description = "更新指定的批量任务")
    @PreAuthorize("hasPermission('batch-task:update')")
    public ApiResponse<Void> updateBatchTask(
            @Parameter(description = "任务ID") @PathVariable Long id,
            @Valid @RequestBody BatchTaskUpdateRequest request) {
        log.info("更新批量任务: {}", id);
        batchTaskService.updateBatchTask(id, request);
        return ApiResponse.success();
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "删除批量任务", description = "删除指定的批量任务")
    @PreAuthorize("hasPermission('batch-task:delete')")
    public ApiResponse<Void> deleteBatchTask(
            @Parameter(description = "任务ID") @PathVariable Long id) {
        log.info("删除批量任务: {}", id);
        batchTaskService.deleteBatchTask(id);
        return ApiResponse.success();
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "获取批量任务详情", description = "获取指定批量任务的详细信息")
    @PreAuthorize("hasPermission('batch-task:read')")
    public ApiResponse<BatchTaskDetailResponse> getBatchTaskDetail(
            @Parameter(description = "任务ID") @PathVariable Long id) {
        BatchTaskDetailResponse response = batchTaskService.getBatchTaskDetail(id);
        return ApiResponse.success(response);
    }
    
    @GetMapping
    @Operation(summary = "获取批量任务列表", description = "分页获取批量任务列表")
    @PreAuthorize("hasPermission('batch-task:read')")
    public ApiResponse<PageResponse<BatchTaskListResponse>> getBatchTaskList(
            @Parameter(description = "任务名称") @RequestParam(required = false) String name,
            @Parameter(description = "任务类型") @RequestParam(required = false) String type,
            @Parameter(description = "任务状态") @RequestParam(required = false) String status,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size) {
        PageResponse<BatchTaskListResponse> response = batchTaskService.getBatchTaskList(name, type, status, page, size);
        return ApiResponse.success(response);
    }
    
    @PostMapping("/execute")
    @Operation(summary = "执行批量任务", description = "执行指定的批量任务")
    @PreAuthorize("hasPermission('batch-task:execute')")
    public ApiResponse<Void> executeBatchTask(@Valid @RequestBody BatchTaskExecuteRequest request) {
        log.info("执行批量任务: {}", request.getTaskId());
        batchTaskService.executeBatchTask(request);
        return ApiResponse.success();
    }
    
    @PostMapping("/{id}/stop")
    @Operation(summary = "停止批量任务", description = "停止正在执行的批量任务")
    @PreAuthorize("hasPermission('batch-task:stop')")
    public ApiResponse<Void> stopBatchTask(
            @Parameter(description = "任务ID") @PathVariable Long id) {
        log.info("停止批量任务: {}", id);
        batchTaskService.stopBatchTask(id);
        return ApiResponse.success();
    }
    
    @PostMapping("/{id}/retry")
    @Operation(summary = "重试批量任务", description = "重试失败的批量任务")
    @PreAuthorize("hasPermission('batch-task:retry')")
    public ApiResponse<Void> retryBatchTask(
            @Parameter(description = "任务ID") @PathVariable Long id) {
        log.info("重试批量任务: {}", id);
        batchTaskService.retryBatchTask(id);
        return ApiResponse.success();
    }
    
    @GetMapping("/{id}/result")
    @Operation(summary = "获取任务执行结果", description = "获取指定任务的执行结果")
    @PreAuthorize("hasPermission('batch-task:read')")
    public ApiResponse<BatchTaskDetailResponse> getTaskExecutionResult(
            @Parameter(description = "任务ID") @PathVariable Long id) {
        BatchTaskDetailResponse response = batchTaskService.getTaskExecutionResult(id);
        return ApiResponse.success(response);
    }
}