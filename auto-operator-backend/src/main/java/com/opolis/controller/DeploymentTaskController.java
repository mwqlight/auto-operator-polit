package com.opolis.controller;

import com.opolis.dto.response.DeploymentTaskListResponse;
import com.opolis.dto.response.DeploymentTaskResponse;
import com.opolis.entity.DeploymentTask;
import com.opolis.service.DeploymentTaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 部署任务控制器
 */
@RestController
@RequestMapping("/api/v1/deployment-tasks")
@Tag(name = "部署任务管理", description = "部署任务的增删改查和操作管理")
public class DeploymentTaskController {

    @Autowired
    private DeploymentTaskService deploymentTaskService;

    /**
     * 创建部署任务
     */
    @PostMapping
    @Operation(summary = "创建部署任务", description = "创建一个新的部署任务")
    public ResponseEntity<DeploymentTask> create(@Valid @RequestBody DeploymentTask task) {
        DeploymentTask created = deploymentTaskService.create(task);
        return ResponseEntity.ok(created);
    }

    /**
     * 更新部署任务
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新部署任务", description = "更新指定ID的部署任务信息")
    public ResponseEntity<DeploymentTask> update(
            @Parameter(description = "任务ID") @PathVariable Long id,
            @Valid @RequestBody DeploymentTask task) {
        DeploymentTask updated = deploymentTaskService.update(id, task);
        return ResponseEntity.ok(updated);
    }

    /**
     * 删除部署任务
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除部署任务", description = "删除指定ID的部署任务")
    public ResponseEntity<Void> delete(@Parameter(description = "任务ID") @PathVariable Long id) {
        deploymentTaskService.delete(id);
        return ResponseEntity.ok().build();
    }

    /**
     * 根据ID查询部署任务
     */
    @GetMapping("/{id}")
    @Operation(summary = "查询部署任务", description = "根据ID查询部署任务详细信息")
    public ResponseEntity<DeploymentTaskResponse> getById(@Parameter(description = "任务ID") @PathVariable Long id) {
        DeploymentTaskResponse response = deploymentTaskService.getTaskResponse(id);
        return ResponseEntity.ok(response);
    }

    /**
     * 根据名称查询部署任务
     */
    @GetMapping("/name/{name}")
    @Operation(summary = "根据名称查询部署任务", description = "根据名称查询部署任务信息")
    public ResponseEntity<DeploymentTask> getByName(@Parameter(description = "任务名称") @PathVariable String name) {
        return deploymentTaskService.findByName(name)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * 根据服务器ID查询部署任务列表
     */
    @GetMapping("/server/{serverId}")
    @Operation(summary = "查询服务器部署任务", description = "根据服务器ID查询部署任务列表")
    public ResponseEntity<List<DeploymentTask>> getByServerId(@Parameter(description = "服务器ID") @PathVariable Long serverId) {
        List<DeploymentTask> tasks = deploymentTaskService.findByServerId(serverId);
        return ResponseEntity.ok(tasks);
    }

    /**
     * 根据服务ID查询部署任务列表
     */
    @GetMapping("/service/{serviceId}")
    @Operation(summary = "查询服务部署任务", description = "根据服务ID查询部署任务列表")
    public ResponseEntity<List<DeploymentTask>> getByServiceId(@Parameter(description = "服务ID") @PathVariable Long serviceId) {
        List<DeploymentTask> tasks = deploymentTaskService.findByServiceId(serviceId);
        return ResponseEntity.ok(tasks);
    }

    /**
     * 分页查询部署任务
     */
    @GetMapping
    @Operation(summary = "分页查询部署任务", description = "根据条件分页查询部署任务列表")
    public ResponseEntity<DeploymentTaskListResponse> getTasks(
            @Parameter(description = "服务器ID") @RequestParam(required = false) Long serverId,
            @Parameter(description = "服务ID") @RequestParam(required = false) Long serviceId,
            @Parameter(description = "名称") @RequestParam(required = false) String name,
            @Parameter(description = "任务类型") @RequestParam(required = false) DeploymentTask.TaskType taskType,
            @Parameter(description = "状态") @RequestParam(required = false) DeploymentTask.TaskStatus status,
            @Parameter(description = "优先级") @RequestParam(required = false) DeploymentTask.Priority priority,
            @Parameter(description = "创建者") @RequestParam(required = false) String createdBy,
            @Parameter(description = "页码，从0开始") @RequestParam(defaultValue = "0") Integer page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "排序字段") @RequestParam(defaultValue = "id") String sortBy,
            @Parameter(description = "排序方向") @RequestParam(defaultValue = "desc") String sortDir) {

        Sort.Direction direction = "desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

        DeploymentTaskListResponse response = deploymentTaskService.getTaskList(
                serverId, serviceId, name, taskType, status, priority, createdBy, page, size);

        return ResponseEntity.ok(response);
    }

    /**
     * 执行部署任务
     */
    @PostMapping("/{id}/execute")
    @Operation(summary = "执行部署任务", description = "执行指定的部署任务")
    public ResponseEntity<Map<String, Object>> execute(@Parameter(description = "任务ID") @PathVariable Long id) {
        Map<String, Object> result = deploymentTaskService.execute(id);
        return ResponseEntity.ok(result);
    }

    /**
     * 停止部署任务
     */
    @PostMapping("/{id}/stop")
    @Operation(summary = "停止部署任务", description = "停止正在执行的部署任务")
    public ResponseEntity<Map<String, Object>> stop(@Parameter(description = "任务ID") @PathVariable Long id) {
        Map<String, Object> result = deploymentTaskService.stop(id);
        return ResponseEntity.ok(result);
    }

    /**
     * 暂停部署任务
     */
    @PostMapping("/{id}/pause")
    @Operation(summary = "暂停部署任务", description = "暂停正在执行的部署任务")
    public ResponseEntity<Map<String, Object>> pause(@Parameter(description = "任务ID") @PathVariable Long id) {
        Map<String, Object> result = deploymentTaskService.pause(id);
        return ResponseEntity.ok(result);
    }

    /**
     * 恢复部署任务
     */
    @PostMapping("/{id}/resume")
    @Operation(summary = "恢复部署任务", description = "恢复暂停的部署任务")
    public ResponseEntity<Map<String, Object>> resume(@Parameter(description = "任务ID") @PathVariable Long id) {
        Map<String, Object> result = deploymentTaskService.resume(id);
        return ResponseEntity.ok(result);
    }

    /**
     * 重试部署任务
     */
    @PostMapping("/{id}/retry")
    @Operation(summary = "重试部署任务", description = "重试失败的部署任务")
    public ResponseEntity<Map<String, Object>> retry(@Parameter(description = "任务ID") @PathVariable Long id) {
        Map<String, Object> result = deploymentTaskService.retry(id);
        return ResponseEntity.ok(result);
    }

    /**
     * 回滚部署任务
     */
    @PostMapping("/{id}/rollback")
    @Operation(summary = "回滚部署任务", description = "回滚已完成的部署任务")
    public ResponseEntity<Map<String, Object>> rollback(@Parameter(description = "任务ID") @PathVariable Long id) {
        Map<String, Object> result = deploymentTaskService.rollback(id);
        return ResponseEntity.ok(result);
    }

    /**
     * 获取任务执行日志
     */
    @GetMapping("/{id}/logs")
    @Operation(summary = "获取任务执行日志", description = "获取部署任务的执行日志")
    public ResponseEntity<String> getTaskLogs(
            @Parameter(description = "任务ID") @PathVariable Long id,
            @Parameter(description = "日志行数") @RequestParam(defaultValue = "100") Integer lines) {
        String logs = deploymentTaskService.getTaskLogs(id, lines);
        return ResponseEntity.ok(logs);
    }

    /**
     * 获取任务执行进度
     */
    @GetMapping("/{id}/progress")
    @Operation(summary = "获取任务执行进度", description = "获取部署任务的执行进度")
    public ResponseEntity<Map<String, Object>> getTaskProgress(@Parameter(description = "任务ID") @PathVariable Long id) {
        Map<String, Object> progress = deploymentTaskService.getTaskProgress(id);
        return ResponseEntity.ok(progress);
    }

    /**
     * 获取任务执行历史
     */
    @GetMapping("/{id}/history")
    @Operation(summary = "获取任务执行历史", description = "获取部署任务的执行历史")
    public ResponseEntity<List<Map<String, Object>>> getTaskHistory(@Parameter(description = "任务ID") @PathVariable Long id) {
        List<Map<String, Object>> history = deploymentTaskService.getTaskHistory(id);
        return ResponseEntity.ok(history);
    }

    /**
     * 创建操作系统安装任务
     */
    @PostMapping("/os-install")
    @Operation(summary = "创建操作系统安装任务", description = "创建操作系统安装部署任务")
    public ResponseEntity<Long> createOsInstallTask(@RequestBody Map<String, Object> request) {
        Long serverId = Long.valueOf(request.get("serverId").toString());
        String osType = (String) request.get("osType");
        String osVersion = (String) request.get("osVersion");
        String isoPath = (String) request.get("isoPath");
        Map<String, Object> diskConfig = (Map<String, Object>) request.get("diskConfig");
        Map<String, Object> networkConfig = (Map<String, Object>) request.get("networkConfig");
        String rootPassword = (String) request.get("rootPassword");
        String timezone = (String) request.get("timezone");
        String keyboard = (String) request.get("keyboard");
        List<String> packages = (List<String>) request.get("packages");

        Long taskId = deploymentTaskService.createOsInstallTask(
                serverId, osType, osVersion, isoPath, diskConfig, networkConfig,
                rootPassword, timezone, keyboard, packages);

        return ResponseEntity.ok(taskId);
    }

    /**
     * 创建服务部署任务
     */
    @PostMapping("/service-deploy")
    @Operation(summary = "创建服务部署任务", description = "创建服务部署任务")
    public ResponseEntity<Long> createServiceDeployTask(@RequestBody Map<String, Object> request) {
        Long serverId = Long.valueOf(request.get("serverId").toString());
        Long serviceId = Long.valueOf(request.get("serviceId").toString());
        String version = (String) request.get("version");
        String packagePath = (String) request.get("packagePath");
        Map<String, Object> installConfig = (Map<String, Object>) request.get("installConfig");
        String postInstallCmd = (String) request.get("postInstallCmd");

        Long taskId = deploymentTaskService.createServiceDeployTask(
                serverId, serviceId, version, packagePath, installConfig, postInstallCmd);

        return ResponseEntity.ok(taskId);
    }

    /**
     * 创建应用部署任务
     */
    @PostMapping("/app-deploy")
    @Operation(summary = "创建应用部署任务", description = "创建应用部署任务")
    public ResponseEntity<Long> createAppDeployTask(@RequestBody Map<String, Object> request) {
        Long serverId = Long.valueOf(request.get("serverId").toString());
        String appName = (String) request.get("appName");
        String version = (String) request.get("version");
        String packagePath = (String) request.get("packagePath");
        Map<String, Object> deployConfig = (Map<String, Object>) request.get("deployConfig");
        String startCommand = (String) request.get("startCommand");
        Map<String, Object> healthCheck = (Map<String, Object>) request.get("healthCheck");

        Long taskId = deploymentTaskService.createAppDeployTask(
                serverId, appName, version, packagePath, deployConfig, startCommand, healthCheck);

        return ResponseEntity.ok(taskId);
    }

    /**
     * 创建配置更新任务
     */
    @PostMapping("/config-update")
    @Operation(summary = "创建配置更新任务", description = "创建配置更新任务")
    public ResponseEntity<Long> createConfigUpdateTask(@RequestBody Map<String, Object> request) {
        Long serverId = Long.valueOf(request.get("serverId").toString());
        Long serviceId = Long.valueOf(request.get("serviceId").toString());
        String configType = (String) request.get("configType");
        String configContent = (String) request.get("configContent");
        Boolean backupConfig = (Boolean) request.get("backupConfig");

        Long taskId = deploymentTaskService.createConfigUpdateTask(
                serverId, serviceId, configType, configContent, backupConfig);

        return ResponseEntity.ok(taskId);
    }

    /**
     * 创建补丁安装任务
     */
    @PostMapping("/patch-install")
    @Operation(summary = "创建补丁安装任务", description = "创建补丁安装任务")
    public ResponseEntity<Long> createPatchInstallTask(@RequestBody Map<String, Object> request) {
        Long serverId = Long.valueOf(request.get("serverId").toString());
        Long serviceId = Long.valueOf(request.get("serviceId").toString());
        String patchType = (String) request.get("patchType");
        String patchPath = (String) request.get("patchPath");
        Map<String, Object> patchConfig = (Map<String, Object>) request.get("patchConfig");

        Long taskId = deploymentTaskService.createPatchInstallTask(
                serverId, serviceId, patchType, patchPath, patchConfig);

        return ResponseEntity.ok(taskId);
    }

    /**
     * 获取部署统计信息
     */
    @GetMapping("/deployment-statistics")
    @Operation(summary = "获取部署统计信息", description = "获取部署统计信息")
    public ResponseEntity<Map<String, Object>> getDeploymentStatistics() {
        Map<String, Object> statistics = deploymentTaskService.getDeploymentStatistics();
        return ResponseEntity.ok(statistics);
    }

    /**
     * 获取任务统计信息
     */
    @GetMapping("/task-statistics")
    @Operation(summary = "获取任务统计信息", description = "获取任务统计信息")
    public ResponseEntity<Map<String, Object>> getTaskStatistics() {
        Map<String, Object> statistics = deploymentTaskService.getTaskStatistics();
        return ResponseEntity.ok(statistics);
    }

    /**
     * 获取正在运行的任务列表
     */
    @GetMapping("/running")
    @Operation(summary = "获取正在运行的任务", description = "获取正在运行的任务列表")
    public ResponseEntity<List<DeploymentTask>> getRunningTasks() {
        List<DeploymentTask> tasks = deploymentTaskService.getRunningTasks();
        return ResponseEntity.ok(tasks);
    }

    /**
     * 获取待执行的任务列表
     */
    @GetMapping("/pending")
    @Operation(summary = "获取待执行的任务", description = "获取待执行的任务列表")
    public ResponseEntity<List<DeploymentTask>> getPendingTasks() {
        List<DeploymentTask> tasks = deploymentTaskService.getPendingTasks();
        return ResponseEntity.ok(tasks);
    }

    /**
     * 获取失败的任务列表
     */
    @GetMapping("/failed")
    @Operation(summary = "获取失败的任务", description = "获取失败的任务列表")
    public ResponseEntity<List<DeploymentTask>> getFailedTasks() {
        List<DeploymentTask> tasks = deploymentTaskService.getFailedTasks();
        return ResponseEntity.ok(tasks);
    }

    /**
     * 获取超时的任务列表
     */
    @GetMapping("/timeout")
    @Operation(summary = "获取超时的任务", description = "获取超时的任务列表")
    public ResponseEntity<List<DeploymentTask>> getTimeoutTasks() {
        List<DeploymentTask> tasks = deploymentTaskService.getTimeoutTasks();
        return ResponseEntity.ok(tasks);
    }

    /**
     * 清理任务历史
     */
    @PostMapping("/clean-history")
    @Operation(summary = "清理任务历史", description = "清理指定天数之前的任务历史")
    public ResponseEntity<Map<String, Object>> cleanTaskHistory(@RequestBody Map<String, Integer> request) {
        Integer days = request.get("days");
        Map<String, Object> result = deploymentTaskService.cleanTaskHistory(days);
        return ResponseEntity.ok(result);
    }
}