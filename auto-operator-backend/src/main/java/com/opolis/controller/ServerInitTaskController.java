package com.opolis.controller;

import com.opolis.dto.request.ServerInitTaskCreateRequest;
import com.opolis.dto.request.ServerInitTaskUpdateRequest;
import com.opolis.dto.request.ServerInitTaskExecuteRequest;
import com.opolis.dto.response.ServerInitTaskDetailResponse;
import com.opolis.dto.response.ServerInitTaskListResponse;
import com.opolis.dto.response.ServerInitExecutionResponse;
import com.opolis.dto.response.ApiResponse;
import com.opolis.dto.response.PageResponse;
import com.opolis.entity.ServerInitTask;
import com.opolis.service.ServerInitTaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 服务器初始化任务控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/server-init-tasks")
@RequiredArgsConstructor
@Tag(name = "服务器初始化任务管理", description = "服务器初始化任务相关接口")
public class ServerInitTaskController {

    private final ServerInitTaskService taskService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "创建服务器初始化任务", description = "创建新的服务器初始化任务")
    public ApiResponse<ServerInitTask> createTask(
            @Valid @RequestBody ServerInitTaskCreateRequest request) {
        
        String currentUser = getCurrentUsername(); // 获取当前用户名
        ServerInitTask task = taskService.createTask(request, currentUser);
        return ApiResponse.success(task);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "更新服务器初始化任务", description = "更新指定的服务器初始化任务")
    public ApiResponse<ServerInitTask> updateTask(
            @Parameter(description = "任务ID") @PathVariable Long id,
            @Valid @RequestBody ServerInitTaskUpdateRequest request) {
        
        ServerInitTask task = taskService.updateTask(id, request);
        return ApiResponse.success(task);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "删除服务器初始化任务", description = "删除指定的服务器初始化任务")
    public ApiResponse<Void> deleteTask(
            @Parameter(description = "任务ID") @PathVariable Long id) {
        
        taskService.deleteTask(id);
        return ApiResponse.success();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @Operation(summary = "获取服务器初始化任务详情", description = "获取指定服务器初始化任务的详细信息")
    public ApiResponse<ServerInitTaskDetailResponse> getTaskDetail(
            @Parameter(description = "任务ID") @PathVariable Long id) {
        
        ServerInitTaskDetailResponse task = taskService.getTaskDetail(id);
        return ApiResponse.success(task);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @Operation(summary = "获取服务器初始化任务列表", description = "分页获取服务器初始化任务列表")
    public ApiResponse<PageResponse<ServerInitTaskListResponse>> getTaskList(
            @Parameter(description = "任务状态") @RequestParam(required = false) ServerInitTask.InitTaskStatus status,
            @Parameter(description = "任务类型") @RequestParam(required = false) ServerInitTask.InitTaskType type,
            @Parameter(description = "任务名称") @RequestParam(required = false) String name,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size) {
        
        PageResponse<ServerInitTaskListResponse> response = taskService.getTaskList(status, type, name, page, size);
        return ApiResponse.success(response);
    }

    @PostMapping("/{id}/execute")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "执行服务器初始化任务", description = "执行指定的服务器初始化任务")
    public ApiResponse<Void> executeTask(
            @Parameter(description = "任务ID") @PathVariable Long id,
            @Valid @RequestBody ServerInitTaskExecuteRequest request) {
        
        // 确保请求中的任务ID与路径中的ID一致
        request.setTaskId(id);
        taskService.executeTask(request);
        return ApiResponse.success();
    }

    @PostMapping("/{id}/stop")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "停止服务器初始化任务", description = "停止正在运行的服务器初始化任务")
    public ApiResponse<Void> stopTask(
            @Parameter(description = "任务ID") @PathVariable Long id) {
        
        taskService.stopTask(id);
        return ApiResponse.success();
    }

    @PostMapping("/{id}/retry")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "重试服务器初始化任务", description = "重试失败的服务器初始化任务")
    public ApiResponse<Void> retryTask(
            @Parameter(description = "任务ID") @PathVariable Long id) {
        
        taskService.retryTask(id);
        return ApiResponse.success();
    }

    @GetMapping("/{id}/executions")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @Operation(summary = "获取任务执行结果", description = "获取指定任务的所有执行记录")
    public ApiResponse<List<ServerInitExecutionResponse>> getTaskExecutions(
            @Parameter(description = "任务ID") @PathVariable Long id) {
        
        List<ServerInitExecutionResponse> executions = taskService.getTaskExecutions(id);
        return ApiResponse.success(executions);
    }

    @GetMapping("/servers/{serverId}/executions")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @Operation(summary = "获取服务器执行结果", description = "获取指定服务器的所有初始化任务执行记录")
    public ApiResponse<List<ServerInitExecutionResponse>> getServerExecutions(
            @Parameter(description = "服务器ID") @PathVariable Long serverId) {
        
        List<ServerInitExecutionResponse> executions = taskService.getServerExecutions(serverId);
        return ApiResponse.success(executions);
    }

    @GetMapping("/types")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @Operation(summary = "获取所有任务类型", description = "获取所有可用的服务器初始化任务类型")
    public ApiResponse<List<ServerInitTask.InitTaskType>> getAllTaskTypes() {
        List<ServerInitTask.InitTaskType> types = taskService.getAllTaskTypes();
        return ApiResponse.success(types);
    }

    @GetMapping("/statuses")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @Operation(summary = "获取所有任务状态", description = "获取所有可用的服务器初始化任务状态")
    public ApiResponse<List<ServerInitTask.InitTaskStatus>> getAllTaskStatuses() {
        List<ServerInitTask.InitTaskStatus> statuses = taskService.getAllTaskStatuses();
        return ApiResponse.success(statuses);
    }

    /**
     * 获取当前用户名
     */
    private String getCurrentUsername() {
        // TODO: 从Spring Security上下文中获取当前用户名
        return "admin";
    }
}