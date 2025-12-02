package com.opolis.service.impl;

import com.opolis.dto.request.ServerInitTaskCreateRequest;
import com.opolis.dto.request.ServerInitTaskUpdateRequest;
import com.opolis.dto.request.ServerInitTaskExecuteRequest;
import com.opolis.dto.response.ServerInitTaskDetailResponse;
import com.opolis.dto.response.ServerInitTaskListResponse;
import com.opolis.dto.response.ServerInitExecutionResponse;
import com.opolis.dto.response.ServerResponse;
import com.opolis.dto.response.PageResponse;
import com.opolis.entity.ServerInitTask;
import com.opolis.entity.ServerInitExecution;
import com.opolis.entity.Server;
import com.opolis.repository.ServerInitTaskRepository;
import com.opolis.repository.ServerInitExecutionRepository;
import com.opolis.repository.ServerRepository;
import com.opolis.service.ServerInitTaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 服务器初始化任务服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ServerInitTaskServiceImpl implements ServerInitTaskService {

    private final ServerInitTaskRepository taskRepository;
    private final ServerInitExecutionRepository executionRepository;
    private final ServerRepository serverRepository;

    @Override
    @Transactional
    public ServerInitTask createTask(ServerInitTaskCreateRequest request, String createdBy) {
        log.info("创建服务器初始化任务: {}", request.getName());
        
        // 创建任务
        ServerInitTask task = new ServerInitTask();
        task.setName(request.getName());
        task.setDescription(request.getDescription());
        task.setType(request.getType());
        task.setScript(request.getScript());
        task.setParameters(request.getParameters());
        task.setTimeoutSeconds(request.getTimeoutSeconds());
        task.setMaxRetries(request.getMaxRetries());
        task.setRetryCount(0);
        task.setCreatedBy(createdBy);
        task.setStatus(ServerInitTask.InitTaskStatus.PENDING);
        
        // 关联服务器
        List<Server> servers = serverRepository.findAllById(request.getServerIds());
        if (servers.isEmpty()) {
            throw new IllegalArgumentException("未找到指定的服务器");
        }
        task.setServers(servers);
        
        // 保存任务
        ServerInitTask savedTask = taskRepository.save(task);
        log.info("服务器初始化任务创建成功: {}", savedTask.getId());
        
        return savedTask;
    }

    @Override
    @Transactional
    public ServerInitTask updateTask(Long id, ServerInitTaskUpdateRequest request) {
        log.info("更新服务器初始化任务: {}", id);
        
        // 查询任务
        ServerInitTask task = taskRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("任务不存在"));
        
        // 检查任务状态
        if (task.getStatus() == ServerInitTask.InitTaskStatus.RUNNING) {
            throw new IllegalStateException("运行中的任务不能修改");
        }
        
        // 更新任务信息
        task.setName(request.getName());
        task.setDescription(request.getDescription());
        task.setScript(request.getScript());
        task.setParameters(request.getParameters());
        task.setTimeoutSeconds(request.getTimeoutSeconds());
        task.setMaxRetries(request.getMaxRetries());
        
        // 更新关联服务器
        if (request.getServerIds() != null && !request.getServerIds().isEmpty()) {
            List<Server> servers = serverRepository.findAllById(request.getServerIds());
            if (servers.isEmpty()) {
                throw new IllegalArgumentException("未找到指定的服务器");
            }
            task.setServers(servers);
        }
        
        // 保存任务
        ServerInitTask savedTask = taskRepository.save(task);
        log.info("服务器初始化任务更新成功: {}", savedTask.getId());
        
        return savedTask;
    }

    @Override
    @Transactional
    public void deleteTask(Long id) {
        log.info("删除服务器初始化任务: {}", id);
        
        // 查询任务
        ServerInitTask task = taskRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("任务不存在"));
        
        // 检查任务状态
        if (task.getStatus() == ServerInitTask.InitTaskStatus.RUNNING) {
            throw new IllegalStateException("运行中的任务不能删除");
        }
        
        // 删除任务
        taskRepository.delete(task);
        log.info("服务器初始化任务删除成功: {}", id);
    }

    @Override
    public ServerInitTaskDetailResponse getTaskDetail(Long id) {
        log.info("获取服务器初始化任务详情: {}", id);
        
        // 查询任务
        ServerInitTask task = taskRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("任务不存在"));
        
        // 转换为响应DTO
        ServerInitTaskDetailResponse response = new ServerInitTaskDetailResponse();
        response.setId(task.getId());
        response.setName(task.getName());
        response.setDescription(task.getDescription());
        response.setType(task.getType());
        response.setStatus(task.getStatus());
        response.setScript(task.getScript());
        response.setParameters(task.getParameters());
        response.setTimeoutSeconds(task.getTimeoutSeconds());
        response.setMaxRetries(task.getMaxRetries());
        response.setRetryCount(task.getRetryCount());
        response.setCreatedBy(task.getCreatedBy());
        response.setCreateTime(task.getCreateTime());
        response.setUpdateTime(task.getUpdateTime());
        response.setExecuteTime(task.getExecuteTime());
        response.setCompleteTime(task.getCompleteTime());
        
        // 转换服务器列表
        List<ServerResponse> serverResponses = task.getServers().stream()
                .map(this::convertToServerResponse)
                .collect(Collectors.toList());
        response.setServers(serverResponses);
        response.setServerCount(serverResponses.size());
        
        // 转换执行记录
        List<ServerInitExecutionResponse> executionResponses = task.getExecutions().stream()
                .map(this::convertToExecutionResponse)
                .collect(Collectors.toList());
        response.setExecutions(executionResponses);
        
        // 统计执行状态
        response.setSuccessCount((int) executionResponses.stream()
                .filter(e -> e.getStatus() == ServerInitTask.InitTaskStatus.SUCCESS)
                .count());
        response.setFailureCount((int) executionResponses.stream()
                .filter(e -> e.getStatus() == ServerInitTask.InitTaskStatus.FAILED)
                .count());
        response.setRunningCount((int) executionResponses.stream()
                .filter(e -> e.getStatus() == ServerInitTask.InitTaskStatus.RUNNING)
                .count());
        
        return response;
    }

    @Override
    @Transactional
    public void executeTask(ServerInitTaskExecuteRequest request) {
        log.info("执行服务器初始化任务: {}", request.getTaskId());
        
        // 查询任务
        ServerInitTask task = taskRepository.findById(request.getTaskId())
                .orElseThrow(() -> new IllegalArgumentException("任务不存在"));
        
        // 检查任务状态
        if (task.getStatus() == ServerInitTask.InitTaskStatus.RUNNING) {
            throw new IllegalStateException("任务已在运行中");
        }
        
        // 获取要执行的服务器列表
        List<Server> servers;
        if (request.getServerIds() != null && !request.getServerIds().isEmpty()) {
            servers = serverRepository.findAllById(request.getServerIds());
        } else {
            servers = task.getServers();
        }
        
        if (servers.isEmpty()) {
            throw new IllegalArgumentException("未找到要执行的服务器");
        }
        
        // 更新任务状态
        task.setStatus(ServerInitTask.InitTaskStatus.RUNNING);
        task.setExecuteTime(LocalDateTime.now());
        taskRepository.save(task);
        
        // 创建执行记录
        List<ServerInitExecution> executions = new ArrayList<>();
        for (Server server : servers) {
            ServerInitExecution execution = new ServerInitExecution();
            execution.setInitTask(task);
            execution.setServer(server);
            execution.setStatus(ServerInitTask.InitTaskStatus.RUNNING);
            execution.setRetryCount(0);
            executions.add(execution);
        }
        
        executionRepository.saveAll(executions);
        
        // TODO: 实际执行任务（异步）
        log.info("服务器初始化任务执行已启动: {}", request.getTaskId());
    }

    @Override
    @Transactional
    public void stopTask(Long id) {
        log.info("停止服务器初始化任务: {}", id);
        
        // 查询任务
        ServerInitTask task = taskRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("任务不存在"));
        
        // 检查任务状态
        if (task.getStatus() != ServerInitTask.InitTaskStatus.RUNNING) {
            throw new IllegalStateException("只有运行中的任务可以停止");
        }
        
        // 更新任务状态
        task.setStatus(ServerInitTask.InitTaskStatus.STOPPED);
        if (task.getCompleteTime() == null) {
            task.setCompleteTime(LocalDateTime.now());
        }
        taskRepository.save(task);
        
        // 更新执行记录状态
        List<ServerInitExecution> runningExecutions = executionRepository.findByInitTaskAndStatus(
                task, ServerInitTask.InitTaskStatus.RUNNING);
        
        for (ServerInitExecution execution : runningExecutions) {
            execution.setStatus(ServerInitTask.InitTaskStatus.STOPPED);
            if (execution.getEndTime() == null) {
                execution.setEndTime(LocalDateTime.now());
                if (execution.getStartTime() != null) {
                    execution.setDuration((int) ChronoUnit.SECONDS.between(execution.getStartTime(), execution.getEndTime()));
                }
            }
        }
        
        executionRepository.saveAll(runningExecutions);
        
        log.info("服务器初始化任务已停止: {}", id);
    }

    @Override
    @Transactional
    public void retryTask(Long id) {
        log.info("重试服务器初始化任务: {}", id);
        
        // 查询任务
        ServerInitTask task = taskRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("任务不存在"));
        
        // 检查任务状态
        if (!Arrays.asList(ServerInitTask.InitTaskStatus.FAILED, ServerInitTask.InitTaskStatus.PARTIAL_FAILED)
                .contains(task.getStatus())) {
            throw new IllegalStateException("只有失败或部分失败的任务可以重试");
        }
        
        // 检查重试次数
        if (task.getRetryCount() >= task.getMaxRetries()) {
            throw new IllegalStateException("已达到最大重试次数");
        }
        
        // 更新任务状态和重试次数
        task.setStatus(ServerInitTask.InitTaskStatus.RUNNING);
        task.setRetryCount(task.getRetryCount() + 1);
        task.setExecuteTime(LocalDateTime.now());
        taskRepository.save(task);
        
        // 获取失败的执行记录
        List<ServerInitExecution> failedExecutions = executionRepository.findByInitTaskAndStatus(
                task, ServerInitTask.InitTaskStatus.FAILED);
        
        // 重置执行记录状态
        for (ServerInitExecution execution : failedExecutions) {
            execution.setStatus(ServerInitTask.InitTaskStatus.RUNNING);
            execution.setRetryCount(execution.getRetryCount() + 1);
            execution.setOutput(null);
            execution.setError(null);
            execution.setExitCode(null);
            execution.setEndTime(null);
            execution.setDuration(null);
        }
        
        executionRepository.saveAll(failedExecutions);
        
        // TODO: 实际重试执行任务（异步）
        log.info("服务器初始化任务重试已启动: {}", id);
    }

    @Override
    public List<ServerInitExecutionResponse> getTaskExecutions(Long taskId) {
        log.info("获取任务执行结果: {}", taskId);
        
        // 查询任务
        ServerInitTask task = taskRepository.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("任务不存在"));
        
        // 查询执行记录
        List<ServerInitExecution> executions = executionRepository.findByInitTask(task);
        
        // 转换为响应DTO
        return executions.stream()
                .map(this::convertToExecutionResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<ServerInitExecutionResponse> getServerExecutions(Long serverId) {
        log.info("获取服务器执行结果: {}", serverId);
        
        // 查询服务器
        Server server = serverRepository.findById(serverId)
                .orElseThrow(() -> new IllegalArgumentException("服务器不存在"));
        
        // 查询执行记录
        List<ServerInitExecution> executions = executionRepository.findByServer(server);
        
        // 转换为响应DTO
        return executions.stream()
                .map(this::convertToExecutionResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<ServerInitTask.InitTaskType> getAllTaskTypes() {
        return Arrays.asList(ServerInitTask.InitTaskType.values());
    }

    @Override
    public List<ServerInitTask.InitTaskStatus> getAllTaskStatuses() {
        return Arrays.asList(ServerInitTask.InitTaskStatus.values());
    }

    /**
     * 转换为列表响应DTO
     */
    private ServerInitTaskListResponse convertToListResponse(ServerInitTask task) {
        ServerInitTaskListResponse response = new ServerInitTaskListResponse();
        response.setId(task.getId());
        response.setName(task.getName());
        response.setDescription(task.getDescription());
        response.setType(task.getType());
        response.setStatus(task.getStatus());
        response.setRetryCount(task.getRetryCount());
        response.setMaxRetries(task.getMaxRetries());
        response.setCreateTime(task.getCreateTime());
        response.setExecuteTime(task.getExecuteTime());
        response.setCompleteTime(task.getCompleteTime());
        response.setCreatedBy(task.getCreatedBy());
        
        // 统计服务器数量
        response.setServerCount(task.getServers() != null ? task.getServers().size() : 0);
        
        // 统计执行状态
        if (task.getExecutions() != null) {
            response.setSuccessCount((int) task.getExecutions().stream()
                    .filter(e -> e.getStatus() == ServerInitTask.InitTaskStatus.SUCCESS)
                    .count());
            response.setFailureCount((int) task.getExecutions().stream()
                    .filter(e -> e.getStatus() == ServerInitTask.InitTaskStatus.FAILED)
                    .count());
            response.setRunningCount((int) task.getExecutions().stream()
                    .filter(e -> e.getStatus() == ServerInitTask.InitTaskStatus.RUNNING)
                    .count());
        } else {
            response.setSuccessCount(0);
            response.setFailureCount(0);
            response.setRunningCount(0);
        }
        
        return response;
    }

    /**
     * 转换为执行记录响应DTO
     */
    private ServerInitExecutionResponse convertToExecutionResponse(ServerInitExecution execution) {
        ServerInitExecutionResponse response = new ServerInitExecutionResponse();
        response.setId(execution.getId());
        response.setTaskId(execution.getInitTask().getId());
        response.setTaskName(execution.getInitTask().getName());
        response.setServer(convertToServerResponse(execution.getServer()));
        response.setStatus(execution.getStatus());
        response.setOutput(execution.getOutput());
        response.setError(execution.getError());
        response.setExitCode(execution.getExitCode());
        response.setStartTime(execution.getStartTime());
        response.setUpdateTime(execution.getUpdateTime());
        response.setEndTime(execution.getEndTime());
        response.setDuration(execution.getDuration());
        response.setRetryCount(execution.getRetryCount());
        
        return response;
    }

    /**
     * 转换为服务器响应DTO
     */
    private ServerResponse convertToServerResponse(Server server) {
        ServerResponse response = new ServerResponse();
        response.setId(server.getId());
        response.setName(server.getName());
        response.setHost(server.getHost());
        response.setPort(server.getPort());
        response.setUsername(server.getUsername());
        response.setStatus(server.getStatus());
        response.setOsType(server.getOsType());
        response.setOsVersion(server.getOsVersion());
        response.setCpuCores(server.getCpuCores());
        response.setMemory(server.getMemory());
        response.setDisk(server.getDisk());
        response.setLastCheckTime(server.getLastCheckTime());
        
        return response;
    }
}