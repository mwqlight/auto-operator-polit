package com.opolis.service;

import com.opolis.dto.request.AlertRecordRequest;
import com.opolis.dto.request.AlertRuleRequest;
import com.opolis.dto.request.MonitoringDashboardRequest;
import com.opolis.dto.request.MonitoringMetricRequest;
import com.opolis.dto.response.AlertRecordListResponse;
import com.opolis.dto.response.AlertRecordResponse;
import com.opolis.dto.response.AlertRuleListResponse;
import com.opolis.dto.response.AlertRuleResponse;
import com.opolis.dto.response.MonitoringDashboardListResponse;
import com.opolis.dto.response.MonitoringDashboardResponse;
import com.opolis.dto.response.MonitoringMetricListResponse;
import com.opolis.dto.response.MonitoringMetricResponse;

/**
 * 监控服务接口
 */
public interface MonitoringService {

    /**
     * 创建监控指标
     */
    MonitoringMetricResponse createMetric(MonitoringMetricRequest request);

    /**
     * 更新监控指标
     */
    MonitoringMetricResponse updateMetric(Long id, MonitoringMetricRequest request);

    /**
     * 删除监控指标
     */
    void deleteMetric(Long id);

    /**
     * 获取监控指标详情
     */
    MonitoringMetricResponse getMetric(Long id);

    /**
     * 分页查询监控指标
     */
    MonitoringMetricListResponse listMetrics(int page, int size, String keyword);

    /**
     * 创建预警规则
     */
    AlertRuleResponse createAlertRule(AlertRuleRequest request);

    /**
     * 更新预警规则
     */
    AlertRuleResponse updateAlertRule(Long id, AlertRuleRequest request);

    /**
     * 删除预警规则
     */
    void deleteAlertRule(Long id);

    /**
     * 获取预警规则详情
     */
    AlertRuleResponse getAlertRule(Long id);

    /**
     * 分页查询预警规则
     */
    AlertRuleListResponse listAlertRules(int page, int size, String keyword);

    /**
     * 启用/禁用预警规则
     */
    void toggleAlertRule(Long id, boolean enabled);

    /**
     * 创建预警记录
     */
    AlertRecordResponse createAlertRecord(AlertRecordRequest request);

    /**
     * 更新预警记录
     */
    AlertRecordResponse updateAlertRecord(Long id, AlertRecordRequest request);

    /**
     * 获取预警记录详情
     */
    AlertRecordResponse getAlertRecord(Long id);

    /**
     * 分页查询预警记录
     */
    AlertRecordListResponse listAlertRecords(int page, int size, String status, Long ruleId, Long serverId, Long serviceId);

    /**
     * 解决预警记录
     */
    void resolveAlertRecord(Long id, String resolver, String resolveRemark);

    /**
     * 抑制预警记录
     */
    void suppressAlertRecord(Long id, String suppressor, String suppressRemark, int suppressHours);

    /**
     * 创建监控仪表板
     */
    MonitoringDashboardResponse createDashboard(MonitoringDashboardRequest request);

    /**
     * 更新监控仪表板
     */
    MonitoringDashboardResponse updateDashboard(Long id, MonitoringDashboardRequest request);

    /**
     * 删除监控仪表板
     */
    void deleteDashboard(Long id);

    /**
     * 获取监控仪表板详情
     */
    MonitoringDashboardResponse getDashboard(Long id);

    /**
     * 分页查询监控仪表板
     */
    MonitoringDashboardListResponse listDashboards(int page, int size, String keyword, String type);

    /**
     * 收藏/取消收藏监控仪表板
     */
    void toggleDashboardFavorite(Long id, String userId);

    /**
     * 查询监控指标数据
     */
    Object queryMetricData(Long metricId, Long serverId, Long serviceId, String startTime, String endTime, String interval);

    /**
     * 获取监控统计信息
     */
    Object getMonitoringStatistics();
}