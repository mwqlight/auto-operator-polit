package com.opolis.service;

import com.opolis.dto.request.MonitoringMetricCreateRequest;
import com.opolis.dto.response.MonitoringMetricListResponse;
import com.opolis.dto.response.MonitoringMetricResponse;
import com.opolis.entity.MonitoringMetric;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 监控指标服务接口
 */
public interface MonitoringMetricService {

    /**
     * 创建监控指标
     *
     * @param request 创建请求
     * @return 监控指标响应
     */
    MonitoringMetricResponse createMetric(MonitoringMetricCreateRequest request);

    /**
     * 更新监控指标
     *
     * @param id      监控指标ID
     * @param request 更新请求
     * @return 监控指标响应
     */
    MonitoringMetricResponse updateMetric(Long id, MonitoringMetricCreateRequest request);

    /**
     * 删除监控指标
     *
     * @param id 监控指标ID
     */
    void deleteMetric(Long id);

    /**
     * 根据ID获取监控指标
     *
     * @param id 监控指标ID
     * @return 监控指标响应
     */
    MonitoringMetricResponse getMetricById(Long id);

    /**
     * 根据名称获取监控指标
     *
     * @param name 监控指标名称
     * @return 监控指标响应
     */
    MonitoringMetricResponse getMetricByName(String name);

    /**
     * 分页查询监控指标
     *
     * @param page     页码
     * @param size     每页大小
     * @param serverId 服务器ID
     * @param serviceId 服务ID
     * @param name     指标名称
     * @param type     指标类型
     * @param tags     标签
     * @return 监控指标列表响应
     */
    MonitoringMetricListResponse getMetricsByPage(int page, int size, Long serverId, Long serviceId, 
                                                   String name, String type, String tags);

    /**
     * 根据服务器ID查询监控指标
     *
     * @param serverId 服务器ID
     * @return 监控指标列表
     */
    List<MonitoringMetricResponse> getMetricsByServerId(Long serverId);

    /**
     * 根据服务ID查询监控指标
     *
     * @param serviceId 服务ID
     * @return 监控指标列表
     */
    List<MonitoringMetricResponse> getMetricsByServiceId(Long serviceId);

    /**
     * 根据指标类型查询监控指标
     *
     * @param type 指标类型
     * @return 监控指标列表
     */
    List<MonitoringMetricResponse> getMetricsByType(String type);

    /**
     * 根据时间范围查询监控指标
     *
     * @param name      指标名称
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 监控指标列表
     */
    List<MonitoringMetricResponse> getMetricsByTimeRange(String name, Long serverId, Long serviceId,
                                                         LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 获取最新的监控指标
     *
     * @param name      指标名称
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @param limit     限制数量
     * @return 监控指标列表
     */
    List<MonitoringMetricResponse> getLatestMetrics(String name, Long serverId, Long serviceId, int limit);

    /**
     * 获取监控指标统计信息
     *
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @return 统计信息
     */
    Map<String, Object> getMetricStatistics(Long serverId, Long serviceId);

    /**
     * 获取监控指标名称列表
     *
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @return 指标名称列表
     */
    List<String> getMetricNames(Long serverId, Long serviceId);

    /**
     * 获取监控指标类型列表
     *
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @return 指标类型列表
     */
    List<String> getMetricTypes(Long serverId, Long serviceId);

    /**
     * 获取监控指标聚合数据
     *
     * @param name      指标名称
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @param interval  聚合间隔(分钟)
     * @return 聚合数据
     */
    List<Map<String, Object>> getAggregatedMetrics(String name, Long serverId, Long serviceId,
                                                   LocalDateTime startTime, LocalDateTime endTime, int interval);

    /**
     * 获取监控指标趋势数据
     *
     * @param name      指标名称
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 趋势数据
     */
    List<Map<String, Object>> getMetricTrendData(String name, Long serverId, Long serviceId,
                                                 LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 获取监控指标异常值
     *
     * @param name      指标名称
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @param threshold 阈值
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 异常值列表
     */
    List<MonitoringMetricResponse> getMetricAnomalies(String name, Long serverId, Long serviceId,
                                                      double threshold, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 批量创建监控指标
     *
     * @param requests 创建请求列表
     * @return 监控指标响应列表
     */
    List<MonitoringMetricResponse> batchCreateMetrics(List<MonitoringMetricCreateRequest> requests);

    /**
     * 清理过期的监控指标
     *
     * @param beforeTime 时间点
     * @return 清理数量
     */
    int cleanExpiredMetrics(LocalDateTime beforeTime);

    /**
     * 导出监控指标数据
     *
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 导出数据
     */
    byte[] exportMetrics(Long serverId, Long serviceId, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 导入监控指标数据
     *
     * @param data 导入数据
     * @return 导入结果
     */
    Map<String, Object> importMetrics(byte[] data);
}