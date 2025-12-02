package com.opolis.service;

import com.opolis.common.response.PageResponse;
import com.opolis.dto.request.BatchTaskCreateRequest;
import com.opolis.dto.request.BatchTaskExecuteRequest;
import com.opolis.dto.request.BatchTaskUpdateRequest;
import com.opolis.dto.response.BatchTaskDetailResponse;
import com.opolis.dto.response.BatchTaskListResponse;

public interface BatchTaskService {
    
    /**
     * 创建批量任务
     */
    Long createBatchTask(BatchTaskCreateRequest request, String createdBy);
    
    /**
     * 更新批量任务
     */
    void updateBatchTask(Long id, BatchTaskUpdateRequest request);
    
    /**
     * 删除批量任务
     */
    void deleteBatchTask(Long id);
    
    /**
     * 获取批量任务详情
     */
    BatchTaskDetailResponse getBatchTaskDetail(Long id);
    
    /**
     * 分页查询批量任务列表
     */
    PageResponse<BatchTaskListResponse> getBatchTaskList(String name, String type, String status, int page, int size);
    
    /**
     * 执行批量任务
     */
    void executeBatchTask(BatchTaskExecuteRequest request);
    
    /**
     * 停止批量任务
     */
    void stopBatchTask(Long id);
    
    /**
     * 重试批量任务
     */
    void retryBatchTask(Long id);
    
    /**
     * 获取任务执行结果
     */
    BatchTaskDetailResponse getTaskExecutionResult(Long id);
}