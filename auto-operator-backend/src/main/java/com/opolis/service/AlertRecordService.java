package com.opolis.service;

import com.opolis.dto.response.AlertRecordListResponse;
import com.opolis.dto.response.AlertRecordResponse;
import com.opolis.entity.AlertRecord;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 预警记录服务接口
 */
public interface AlertRecordService {

    /**
     * 创建预警记录
     *
     * @param ruleId       预警规则ID
     * @param currentValue 当前值
     * @param message      预警消息
     * @return 预警记录响应
     */
    AlertRecordResponse createRecord(Long ruleId, double currentValue, String message);

    /**
     * 更新预警记录
     *
     * @param id      预警记录ID
     * @param message 预警消息
     * @return 预警记录响应
     */
    AlertRecordResponse updateRecord(Long id, String message);

    /**
     * 删除预警记录
     *
     * @param id 预警记录ID
     */
    void deleteRecord(Long id);

    /**
     * 根据ID获取预警记录
     *
     * @param id 预警记录ID
     * @return 预警记录响应
     */
    AlertRecordResponse getRecordById(Long id);

    /**
     * 分页查询预警记录
     *
     * @param page      页码
     * @param size      每页大小
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @param ruleName  规则名称
     * @param metricName 指标名称
     * @param status    预警状态
     * @param severity  严重级别
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 预警记录列表响应
     */
    AlertRecordListResponse getRecordsByPage(int page, int size, Long serverId, Long serviceId,
                                            String ruleName, String metricName, String status, String severity,
                                            LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 根据预警规则ID查询预警记录
     *
     * @param ruleId 预警规则ID
     * @return 预警记录列表
     */
    List<AlertRecordResponse> getRecordsByRuleId(Long ruleId);

    /**
     * 根据预警规则名称查询预警记录
     *
     * @param ruleName 预警规则名称
     * @return 预警记录列表
     */
    List<AlertRecordResponse> getRecordsByRuleName(String ruleName);

    /**
     * 根据指标名称查询预警记录
     *
     * @param metricName 指标名称
     * @return 预警记录列表
     */
    List<AlertRecordResponse> getRecordsByMetricName(String metricName);

    /**
     * 根据服务器ID查询预警记录
     *
     * @param serverId 服务器ID
     * @return 预警记录列表
     */
    List<AlertRecordResponse> getRecordsByServerId(Long serverId);

    /**
     * 根据服务ID查询预警记录
     *
     * @param serviceId 服务ID
     * @return 预警记录列表
     */
    List<AlertRecordResponse> getRecordsByServiceId(Long serviceId);

    /**
     * 根据严重级别查询预警记录
     *
     * @param severity 严重级别
     * @return 预警记录列表
     */
    List<AlertRecordResponse> getRecordsBySeverity(String severity);

    /**
     * 根据状态查询预警记录
     *
     * @param status 预警状态
     * @return 预警记录列表
     */
    List<AlertRecordResponse> getRecordsByStatus(String status);

    /**
     * 根据时间范围查询预警记录
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 预警记录列表
     */
    List<AlertRecordResponse> getRecordsByTimeRange(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 获取最近的预警记录
     *
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @param limit     限制数量
     * @return 预警记录列表
     */
    List<AlertRecordResponse> getRecentRecords(Long serverId, Long serviceId, int limit);

    /**
     * 获取未解决的预警记录
     *
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @return 未解决的预警记录列表
     */
    List<AlertRecordResponse> getOpenRecords(Long serverId, Long serviceId);

    /**
     * 解决预警记录
     *
     * @param id            预警记录ID
     * @param resolvedBy    解决人
     * @param resolutionNote 解决备注
     * @return 预警记录响应
     */
    AlertRecordResponse resolveRecord(Long id, String resolvedBy, String resolutionNote);

    /**
     * 抑制预警记录
     *
     * @param id          预警记录ID
     * @param suppressTime 抑制时间(分钟)
     * @return 预警记录响应
     */
    AlertRecordResponse suppressRecord(Long id, int suppressTime);

    /**
     * 获取预警记录统计信息
     *
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 统计信息
     */
    Map<String, Object> getRecordStatistics(Long serverId, Long serviceId, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 获取预警记录指标统计
     *
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 指标统计
     */
    Map<String, Object> getRecordMetricStatistics(Long serverId, Long serviceId, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 获取预警记录时间趋势
     *
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @param interval  聚合间隔(分钟)
     * @return 时间趋势数据
     */
    List<Map<String, Object>> getRecordTimeTrend(Long serverId, Long serviceId, LocalDateTime startTime, LocalDateTime endTime, int interval);

    /**
     * 获取预警记录解决时间统计
     *
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 解决时间统计
     */
    Map<String, Object> getRecordResolveTimeStatistics(Long serverId, Long serviceId, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 获取频繁预警的指标
     *
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @param threshold 频率阈值
     * @return 频繁预警的指标列表
     */
    List<Map<String, Object>> getFrequentAlertMetrics(Long serverId, Long serviceId, LocalDateTime startTime, LocalDateTime endTime, int threshold);

    /**
     * 获取预警记录严重级别分布
     *
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 严重级别分布
     */
    Map<String, Object> getRecordSeverityDistribution(Long serverId, Long serviceId, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 获取预警记录解决率统计
     *
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 解决率统计
     */
    Map<String, Object> getRecordResolutionRateStatistics(Long serverId, Long serviceId, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 批量解决预警记录
     *
     * @param ids          预警记录ID列表
     * @param resolvedBy   解决人
     * @param resolutionNote 解决备注
     * @return 解决结果
     */
    Map<String, Object> batchResolveRecords(List<Long> ids, String resolvedBy, String resolutionNote);

    /**
     * 批量删除预警记录
     *
     * @param ids 预警记录ID列表
     * @return 删除结果
     */
    Map<String, Object> batchDeleteRecords(List<Long> ids);

    /**
     * 清理过期的预警记录
     *
     * @param beforeTime 时间点
     * @return 清理数量
     */
    int cleanExpiredRecords(LocalDateTime beforeTime);

    /**
     * 导出预警记录
     *
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 导出数据
     */
    byte[] exportRecords(Long serverId, Long serviceId, LocalDateTime startTime, LocalDateTime endTime);
}