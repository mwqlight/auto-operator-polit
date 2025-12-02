package com.opolis.service.impl;

import com.opolis.common.error.ResourceNotFoundException;
import com.opolis.common.response.PageResponse;
import com.opolis.dto.request.BatchTaskCreateRequest;
import com.opolis.dto.request.BatchTaskExecuteRequest;
import com.opolis.dto.request.BatchTaskUpdateRequest;
import com.opolis.dto.response.BatchTaskDetailResponse;
import com.opolis.dto.response.BatchTaskExecutionResponse;
import com.opolis.dto.response.BatchTaskListResponse;
import com.opolis.dto.response.ServerResponse;
import com.opolis.entity.*;
import com.opolis.repository.*;
import com.opolis.service.BatchTaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class BatchTaskServiceImpl implements BatchTaskService {
    
    private final BatchTaskRepository batchTaskRepository;
    private final BatchTaskExecutionRepository batchTaskExecutionRepository;
    private final BatchTaskServerRepository batchTaskServerRepository;
    private final ServerRepository serverRepository;
    
    @Override
    @Transactional
    public Long createBatchTask(BatchTaskCreateRequest request, String createdBy) {
        log.info("创建批量任务: {}", request.getName());
        
        BatchTask batchTask = new BatchTask();
        batchTask.setName(request.getName());
        batchTask.setDescription(request.getDescription());
        batchTask.setType(request.getType());
        batchTask.setStatus("PENDING");
        batchTask.setCommand(request.getCommand());
        batchTask.setScript(request.getScript());
        batchTask.setTimeoutSeconds(request.getTimeoutSeconds());
        batchTask.setMaxRetries(request.getMaxRetries());
        batchTask.setParameters(request.getParameters());
        batchTask.setCreatedBy(createdBy);
        
        batchTask = batchTaskRepository.save(batchTask);
        
        // 保存任务关联的服务器
        saveTaskServers(batchTask, request.getServerIds());
        
        log.info("批量任务创建成功，ID: {}", batchTask.getId());
        return batchTask.getId();
    }
    
    @Override
    @Transactional
    public void updateBatchTask(Long id, BatchTaskUpdateRequest request) {
        log.info("更新批量任务: {}", id);
        
        BatchTask batchTask = batchTaskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("批量任务不存在"));
        
        batchTask.setName(request.getName());
        batchTask.setDescription(request.getDescription());
        batchTask.setCommand(request.getCommand());
        batchTask.setScript(request.getScript());
        batchTask.setTimeoutSeconds(request.getTimeoutSeconds());
        batchTask.setMaxRetries(request.getMaxRetries());
        batchTask.setParameters(request.getParameters());
        
        batchTaskRepository.save(batchTask);
        
        // 更新任务关联的服务器
        if (request.getServerIds() != null) {
            batchTaskServerRepository.deleteByBatchTask(batchTask);
            saveTaskServers(batchTask, request.getServerIds());
        }
        
        log.info("批量任务更新成功，ID: {}", id);
    }
    
    @Override
    @Transactional
    public void deleteBatchTask(Long id) {
        log.info("删除批量任务: {}", id);
        
        BatchTask batchTask = batchTaskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("批量任务不存在"));
        
        batchTaskRepository.delete(batchTask);
        
        log.info("批量任务删除成功，ID: {}", id);
    }
    
    @Override
    public BatchTaskDetailResponse getBatchTaskDetail(Long id) {
        BatchTask batchTask = batchTaskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("批量任务不存在"));
        
        BatchTaskDetailResponse response = convertToDetailResponse(batchTask);
        
        // 获取任务执行记录
        List<BatchTaskExecution> executions = batchTaskExecutionRepository.findByBatchTask(batchTask);
        response.setExecutions(executions.stream()
                .map(this::convertToExecutionResponse)
                .collect(Collectors.toList()));
        
        // 获取关联的服务器
        List<BatchTaskServer> taskServers = batchTaskServerRepository.findByBatchTask(batchTask);
        response.setServers(taskServers.stream()
                .map(taskServer -> convertToServerResponse(taskServer.getServer()))
                .collect(Collectors.toList()));
        
        return response;
    }
    
    @Override
    public PageResponse<BatchTaskListResponse> getBatchTaskList(String name, String type, String status, int page, int size) {
        Sort sort = Sort.by(Sort.Direction.DESC, "createTime");
        Pageable pageable = PageRequest.of(page - 1, size, sort);
        
        Page<BatchTask> batchTaskPage;
        if (name != null && !name.isEmpty()) {
            batchTaskPage = batchTaskRepository.findByNameContaining(name, pageable);
        } else if (type != null && !type.isEmpty() && status != null && !status.isEmpty()) {
            batchTaskPage = batchTaskRepository.findByStatusAndType(status, type, pageable);
        } else if (type != null && !type.isEmpty()) {
            batchTaskPage = batchTaskRepository.findByType(type, pageable);
        } else if (status != null && !status.isEmpty()) {
            batchTaskPage = batchTaskRepository.findByStatus(status, pageable);
        } else {
            batchTaskPage = batchTaskRepository.findAll(pageable);
        }
        
        List<BatchTaskListResponse> responses = batchTaskPage.getContent().stream()
                .map(this::convertToListResponse)
                .collect(Collectors.toList());
        
        return new PageResponse<>(responses, batchTaskPage.getTotalElements(), page, size);
    }
    
    @Override
    @Async
    public void executeBatchTask(BatchTaskExecuteRequest request) {
        log.info("开始执行批量任务: {}", request.getTaskId());
        
        BatchTask batchTask = batchTaskRepository.findById(request.getTaskId())
                .orElseThrow(() -> new ResourceNotFoundException("批量任务不存在"));
        
        // 更新任务状态
        batchTask.setStatus("RUNNING");
        batchTask.setExecuteTime(LocalDateTime.now());
        batchTask.setRetryCount(0);
        
        // 如果指定了新的参数，更新任务参数
        if (request.getParameters() != null) {
            batchTask.setParameters(request.getParameters());
        }
        
        batchTaskRepository.save(batchTask);
        
        // 获取要执行的服务器列表
        List<Server> servers;
        if (request.getServerIds() != null && !request.getServerIds().isEmpty()) {
            servers = serverRepository.findAllById(request.getServerIds());
        } else {
            List<BatchTaskServer> taskServers = batchTaskServerRepository.findByBatchTask(batchTask);
            servers = taskServers.stream()
                    .map(BatchTaskServer::getServer)
                    .collect(Collectors.toList());
        }
        
        // 为每个服务器创建执行记录并执行任务
        for (Server server : servers) {
            executeTaskOnServer(batchTask, server);
        }
        
        log.info("批量任务执行启动完成，ID: {}", batchTask.getId());
    }
    
    @Override
    @Transactional
    public void stopBatchTask(Long id) {
        log.info("停止批量任务: {}", id);
        
        BatchTask batchTask = batchTaskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("批量任务不存在"));
        
        batchTask.setStatus("STOPPED");
        batchTask.setCompleteTime(LocalDateTime.now());
        batchTaskRepository.save(batchTask);
        
        // 停止所有正在运行的执行记录
        List<BatchTaskExecution> runningExecutions = batchTaskExecutionRepository.findByBatchTaskAndStatus(batchTask, "RUNNING");
        for (BatchTaskExecution execution : runningExecutions) {
            execution.setStatus("STOPPED");
            execution.setEndTime(LocalDateTime.now());
            execution.setUpdateTime(LocalDateTime.now());
            batchTaskExecutionRepository.save(execution);
        }
        
        log.info("批量任务停止成功，ID: {}", id);
    }
    
    @Override
    @Async
    public void retryBatchTask(Long id) {
        log.info("重试批量任务: {}", id);
        
        BatchTask batchTask = batchTaskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("批量任务不存在"));
        
        // 检查重试次数
        if (batchTask.getRetryCount() >= batchTask.getMaxRetries()) {
            log.warn("批量任务已达到最大重试次数，ID: {}", id);
            batchTask.setStatus("FAILED");
            batchTask.setCompleteTime(LocalDateTime.now());
            batchTaskRepository.save(batchTask);
            return;
        }
        
        // 更新重试次数
        batchTask.setRetryCount(batchTask.getRetryCount() + 1);
        batchTask.setStatus("RUNNING");
        batchTask.setExecuteTime(LocalDateTime.now());
        batchTaskRepository.save(batchTask);
        
        // 获取失败的执行记录
        List<BatchTaskExecution> failedExecutions = batchTaskExecutionRepository.findByBatchTaskAndStatus(batchTask, "FAILED");
        
        // 重试失败的任务
        for (BatchTaskExecution execution : failedExecutions) {
            executeTaskOnServer(batchTask, execution.getServer());
        }
        
        log.info("批量任务重试启动完成，ID: {}", id);
    }
    
    @Override
    public BatchTaskDetailResponse getTaskExecutionResult(Long id) {
        return getBatchTaskDetail(id);
    }
    
    /**
     * 保存任务关联的服务器
     */
    private void saveTaskServers(BatchTask batchTask, List<Long> serverIds) {
        List<Server> servers = serverRepository.findAllById(serverIds);
        for (Server server : servers) {
            BatchTaskServer taskServer = new BatchTaskServer();
            taskServer.setBatchTask(batchTask);
            taskServer.setServer(server);
            batchTaskServerRepository.save(taskServer);
        }
    }
    
    /**
     * 在指定服务器上执行任务
     */
    private void executeTaskOnServer(BatchTask batchTask, Server server) {
        // 创建执行记录
        BatchTaskExecution execution = new BatchTaskExecution();
        execution.setBatchTask(batchTask);
        execution.setServer(server);
        execution.setStatus("RUNNING");
        execution.setExitCode(-1);
        execution.setRetryCount(batchTask.getRetryCount());
        
        execution = batchTaskExecutionRepository.save(execution);
        
        // 模拟执行任务
        try {
            // 这里应该实现实际的远程执行逻辑
            // 例如使用SSH连接到服务器并执行命令
            log.info("在服务器 {} 上执行任务: {}", server.getHost(), batchTask.getName());
            
            // 模拟执行时间
            Thread.sleep(1000);
            
            // 模拟执行结果
            execution.setStatus("SUCCESS");
            execution.setExitCode(0);
            execution.setOutput("任务执行成功");
            
            // 更新任务状态（所有服务器都执行成功）
            long successCount = batchTaskExecutionRepository.countByTaskIdAndStatus(batchTask.getId(), "SUCCESS");
            long totalCount = batchTaskServerRepository.findByBatchTask(batchTask).size();
            
            if (successCount == totalCount) {
                batchTask.setStatus("SUCCESS");
                batchTask.setCompleteTime(LocalDateTime.now());
                batchTaskRepository.save(batchTask);
            }
        } catch (Exception e) {
            log.error("在服务器 {} 上执行任务失败: {}", server.getHost(), e.getMessage());
            
            execution.setStatus("FAILED");
            execution.setExitCode(1);
            execution.setError(e.getMessage());
            
            // 更新任务状态（有服务器执行失败）
            batchTask.setStatus("PARTIAL_FAILED");
            batchTaskRepository.save(batchTask);
        } finally {
            execution.setEndTime(LocalDateTime.now());
            if (execution.getStartTime() != null && execution.getEndTime() != null) {
                execution.setDuration((int) ChronoUnit.SECONDS.between(execution.getStartTime(), execution.getEndTime()));
            }
            batchTaskExecutionRepository.save(execution);
        }
    }
    
    /**
     * 转换为详情响应对象
     */
    private BatchTaskDetailResponse convertToDetailResponse(BatchTask batchTask) {
        BatchTaskDetailResponse response = new BatchTaskDetailResponse();
        response.setId(batchTask.getId());
        response.setName(batchTask.getName());
        response.setDescription(batchTask.getDescription());
        response.setType(batchTask.getType());
        response.setStatus(batchTask.getStatus());
        response.setCommand(batchTask.getCommand());
        response.setScript(batchTask.getScript());
        response.setTimeoutSeconds(batchTask.getTimeoutSeconds());
        response.setRetryCount(batchTask.getRetryCount());
        response.setMaxRetries(batchTask.getMaxRetries());
        response.setParameters(batchTask.getParameters());
        response.setCreateTime(batchTask.getCreateTime());
        response.setUpdateTime(batchTask.getUpdateTime());
        response.setExecuteTime(batchTask.getExecuteTime());
        response.setCompleteTime(batchTask.getCompleteTime());
        response.setCreatedBy(batchTask.getCreatedBy());
        return response;
    }
    
    /**
     * 转换为列表响应对象
     */
    private BatchTaskListResponse convertToListResponse(BatchTask batchTask) {
        BatchTaskListResponse response = new BatchTaskListResponse();
        response.setId(batchTask.getId());
        response.setName(batchTask.getName());
        response.setDescription(batchTask.getDescription());
        response.setType(batchTask.getType());
        response.setStatus(batchTask.getStatus());
        response.setRetryCount(batchTask.getRetryCount());
        response.setMaxRetries(batchTask.getMaxRetries());
        response.setCreateTime(batchTask.getCreateTime());
        response.setExecuteTime(batchTask.getExecuteTime());
        response.setCompleteTime(batchTask.getCompleteTime());
        response.setCreatedBy(batchTask.getCreatedBy());
        
        // 获取执行统计信息
        List<BatchTaskServer> taskServers = batchTaskServerRepository.findByBatchTask(batchTask);
        response.setServerCount(taskServers.size());
        
        long successCount = batchTaskExecutionRepository.countByTaskIdAndStatus(batchTask.getId(), "SUCCESS");
        long failureCount = batchTaskExecutionRepository.countByTaskIdAndStatus(batchTask.getId(), "FAILED");
        long runningCount = batchTaskExecutionRepository.countByTaskIdAndStatus(batchTask.getId(), "RUNNING");
        
        response.setSuccessCount((int) successCount);
        response.setFailureCount((int) failureCount);
        response.setRunningCount((int) runningCount);
        
        return response;
    }
    
    /**
     * 转换为执行记录响应对象
     */
    private BatchTaskExecutionResponse convertToExecutionResponse(BatchTaskExecution execution) {
        BatchTaskExecutionResponse response = new BatchTaskExecutionResponse();
        response.setId(execution.getId());
        response.setTaskId(execution.getBatchTask().getId());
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
     * 转换为服务器响应对象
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
        response.setCreateTime(server.getCreateTime());
        response.setUpdateTime(server.getUpdateTime());
        return response;
    }
}