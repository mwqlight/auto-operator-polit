package com.opolis.service;

import com.opolis.dto.request.ServerInitTaskCreateRequest;
import com.opolis.dto.request.ServerInitTaskUpdateRequest;
import com.opolis.dto.request.ServerInitTaskExecuteRequest;
import com.opolis.dto.response.ServerInitTaskDetailResponse;
import com.opolis.dto.response.ServerInitTaskListResponse;
import com.opolis.dto.response.ServerInitExecutionResponse;
import com.opolis.dto.response.PageResponse;
import com.opolis.entity.ServerInitTask;

import java.util.List;

/**
 * 服务器初始化任务服务接口
 */
public interface ServerInitTaskService {

    /**
     * 创建服务器初始化任务
     */
    ServerInitTask createTask(ServerInitTaskCreateRequest request, String createdBy);

    /**
     * 更新服务器初始化任务
     */
    ServerInitTask updateTask(Long id, ServerInitTaskUpdateRequest request);

    /**
     * 删除服务器初始化任务
     */
    void deleteTask(Long id);

    /**
     * 获取服务器初始化任务详情
     */
    ServerInitTaskDetailResponse getTaskDetail(Long id);

    /**
     * 分页获取服务器初始化任务列表
     */
    PageResponse<ServerInitTaskListResponse> getTaskList(
            ServerInitTask.InitTaskStatus status,
            ServerInitTask.InitTaskType type,
            String name,
            int page,
            int size);

    /**
     * 执行服务器初始化任务
     */
    void executeTask(ServerInitTaskExecuteRequest request);

    /**
     * 停止服务器初始化任务
     */
    void stopTask(Long id);

    /**
     * 重试服务器初始化任务
     */
    void retryTask(Long id);

    /**
     * 获取任务执行结果
     */
    List<ServerInitExecutionResponse> getTaskExecutions(Long taskId);

    /**
     * 获取服务器执行结果
     */
    List<ServerInitExecutionResponse> getServerExecutions(Long serverId);

    /**
     * 获取所有任务类型
     */
    List<ServerInitTask.InitTaskType> getAllTaskTypes();

    /**
     * 获取所有任务状态
     */
    List<ServerInitTask.InitTaskStatus> getAllTaskStatuses();
}