package com.opolis.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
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
import com.opolis.entity.AlertRecord;
import com.opolis.entity.AlertRule;
import com.opolis.entity.MonitoringDashboard;
import com.opolis.entity.MonitoringMetric;
import com.opolis.repository.AlertRecordRepository;
import com.opolis.repository.AlertRuleRepository;
import com.opolis.repository.MonitoringDashboardRepository;
import com.opolis.repository.MonitoringMetricRepository;
import com.opolis.service.MonitoringService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 监控服务实现类
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MonitoringServiceImpl implements MonitoringService {

    private final MonitoringMetricRepository metricRepository;
    private final AlertRuleRepository alertRuleRepository;
    private final AlertRecordRepository alertRecordRepository;
    private final MonitoringDashboardRepository dashboardRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public MonitoringMetricResponse createMetric(MonitoringMetricRequest request) {
        MonitoringMetric metric = new MonitoringMetric();
        metric.setName(request.getName());
        metric.setDescription(request.getDescription());
        metric.setType(request.getType());
        metric.setUnit(request.getUnit());
        metric.setServerId(request.getServerId());
        metric.setServiceId(request.getServiceId());
        metric.setTags(request.getTags());
        metric.setCollectInterval(request.getCollectInterval());
        metric.setRetentionDays(request.getRetentionDays());
        metric.setEnabled(request.getEnabled());
        metric.setCreator(request.getCreator());

        MonitoringMetric savedMetric = metricRepository.save(metric);
        return convertToMetricResponse(savedMetric);
    }

    @Override
    @Transactional
    public MonitoringMetricResponse updateMetric(Long id, MonitoringMetricRequest request) {
        Optional<MonitoringMetric> metricOpt = metricRepository.findById(id);
        if (!metricOpt.isPresent()) {
            throw new RuntimeException("监控指标不存在");
        }

        MonitoringMetric metric = metricOpt.get();
        metric.setName(request.getName());
        metric.setDescription(request.getDescription());
        metric.setType(request.getType());
        metric.setUnit(request.getUnit());
        metric.setServerId(request.getServerId());
        metric.setServiceId(request.getServiceId());
        metric.setTags(request.getTags());
        metric.setCollectInterval(request.getCollectInterval());
        metric.setRetentionDays(request.getRetentionDays());
        metric.setEnabled(request.getEnabled());

        MonitoringMetric savedMetric = metricRepository.save(metric);
        return convertToMetricResponse(savedMetric);
    }

    @Override
    @Transactional
    public void deleteMetric(Long id) {
        metricRepository.deleteById(id);
    }

    @Override
    public MonitoringMetricResponse getMetric(Long id) {
        Optional<MonitoringMetric> metricOpt = metricRepository.findById(id);
        if (!metricOpt.isPresent()) {
            throw new RuntimeException("监控指标不存在");
        }
        return convertToMetricResponse(metricOpt.get());
    }

    @Override
    public MonitoringMetricListResponse listMetrics(int page, int size, String keyword) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<MonitoringMetric> metricPage;
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            metricPage = metricRepository.findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                    keyword, keyword, pageable);
        } else {
            metricPage = metricRepository.findAll(pageable);
        }

        List<MonitoringMetricResponse> items = metricPage.getContent().stream()
                .map(this::convertToMetricResponse)
                .collect(Collectors.toList());

        MonitoringMetricListResponse response = new MonitoringMetricListResponse();
        response.setItems(items);
        response.setTotal(metricPage.getTotalElements());
        response.setPage(page);
        response.setSize(size);
        response.setTotalPages(metricPage.getTotalPages());

        return response;
    }

    @Override
    @Transactional
    public AlertRuleResponse createAlertRule(AlertRuleRequest request) {
        AlertRule rule = new AlertRule();
        rule.setName(request.getName());
        rule.setDescription(request.getDescription());
        rule.setMetricName(request.getMetricName());
        rule.setCondition(request.getCondition());
        rule.setThreshold(request.getThreshold());
        rule.setSeverity(request.getSeverity());
        rule.setServerId(request.getServerId());
        rule.setServiceId(request.getServiceId());
        rule.setExecuteFrequency(request.getExecuteFrequency());
        rule.setNotificationConfig(request.getNotificationConfig());
        rule.setEnabled(request.getEnabled());
        rule.setCreator(request.getCreator());

        AlertRule savedRule = alertRuleRepository.save(rule);
        return convertToAlertRuleResponse(savedRule);
    }

    @Override
    @Transactional
    public AlertRuleResponse updateAlertRule(Long id, AlertRuleRequest request) {
        Optional<AlertRule> ruleOpt = alertRuleRepository.findById(id);
        if (!ruleOpt.isPresent()) {
            throw new RuntimeException("预警规则不存在");
        }

        AlertRule rule = ruleOpt.get();
        rule.setName(request.getName());
        rule.setDescription(request.getDescription());
        rule.setMetricName(request.getMetricName());
        rule.setCondition(request.getCondition());
        rule.setThreshold(request.getThreshold());
        rule.setSeverity(request.getSeverity());
        rule.setServerId(request.getServerId());
        rule.setServiceId(request.getServiceId());
        rule.setExecuteFrequency(request.getExecuteFrequency());
        rule.setNotificationConfig(request.getNotificationConfig());
        rule.setEnabled(request.getEnabled());

        AlertRule savedRule = alertRuleRepository.save(rule);
        return convertToAlertRuleResponse(savedRule);
    }

    @Override
    @Transactional
    public void deleteAlertRule(Long id) {
        alertRuleRepository.deleteById(id);
    }

    @Override
    public AlertRuleResponse getAlertRule(Long id) {
        Optional<AlertRule> ruleOpt = alertRuleRepository.findById(id);
        if (!ruleOpt.isPresent()) {
            throw new RuntimeException("预警规则不存在");
        }
        return convertToAlertRuleResponse(ruleOpt.get());
    }

    @Override
    public AlertRuleListResponse listAlertRules(int page, int size, String keyword) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<AlertRule> rulePage;
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            rulePage = alertRuleRepository.findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                    keyword, keyword, pageable);
        } else {
            rulePage = alertRuleRepository.findAll(pageable);
        }

        List<AlertRuleResponse> items = rulePage.getContent().stream()
                .map(this::convertToAlertRuleResponse)
                .collect(Collectors.toList());

        AlertRuleListResponse response = new AlertRuleListResponse();
        response.setItems(items);
        response.setTotal(rulePage.getTotalElements());
        response.setPage(page);
        response.setSize(size);
        response.setTotalPages(rulePage.getTotalPages());

        return response;
    }

    @Override
    @Transactional
    public void toggleAlertRule(Long id, boolean enabled) {
        Optional<AlertRule> ruleOpt = alertRuleRepository.findById(id);
        if (!ruleOpt.isPresent()) {
            throw new RuntimeException("预警规则不存在");
        }

        AlertRule rule = ruleOpt.get();
        rule.setEnabled(enabled);
        alertRuleRepository.save(rule);
    }

    @Override
    @Transactional
    public AlertRecordResponse createAlertRecord(AlertRecordRequest request) {
        AlertRecord record = new AlertRecord();
        record.setRuleId(request.getRuleId());
        record.setServerId(request.getServerId());
        record.setServiceId(request.getServiceId());
        record.setMetricName(request.getMetricName());
        record.setCurrentValue(request.getCurrentValue());
        record.setThreshold(request.getThreshold());
        record.setSeverity(request.getSeverity());
        record.setMessage(request.getMessage());
        record.setDetails(request.getDetails());
        record.setNotificationSent(request.getNotificationSent());
        record.setCreator(request.getCreator());

        AlertRecord savedRecord = alertRecordRepository.save(record);
        return convertToAlertRecordResponse(savedRecord);
    }

    @Override
    @Transactional
    public AlertRecordResponse updateAlertRecord(Long id, AlertRecordRequest request) {
        Optional<AlertRecord> recordOpt = alertRecordRepository.findById(id);
        if (!recordOpt.isPresent()) {
            throw new RuntimeException("预警记录不存在");
        }

        AlertRecord record = recordOpt.get();
        record.setRuleId(request.getRuleId());
        record.setServerId(request.getServerId());
        record.setServiceId(request.getServiceId());
        record.setMetricName(request.getMetricName());
        record.setCurrentValue(request.getCurrentValue());
        record.setThreshold(request.getThreshold());
        record.setSeverity(request.getSeverity());
        record.setMessage(request.getMessage());
        record.setDetails(request.getDetails());
        record.setNotificationSent(request.getNotificationSent());

        AlertRecord savedRecord = alertRecordRepository.save(record);
        return convertToAlertRecordResponse(savedRecord);
    }

    @Override
    public AlertRecordResponse getAlertRecord(Long id) {
        Optional<AlertRecord> recordOpt = alertRecordRepository.findById(id);
        if (!recordOpt.isPresent()) {
            throw new RuntimeException("预警记录不存在");
        }
        return convertToAlertRecordResponse(recordOpt.get());
    }

    @Override
    public AlertRecordListResponse listAlertRecords(int page, int size, String status, Long ruleId, Long serverId, Long serviceId) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<AlertRecord> recordPage;
        
        if (status != null || ruleId != null || serverId != null || serviceId != null) {
            recordPage = alertRecordRepository.findByConditions(status, ruleId, serverId, serviceId, pageable);
        } else {
            recordPage = alertRecordRepository.findAll(pageable);
        }

        List<AlertRecordResponse> items = recordPage.getContent().stream()
                .map(this::convertToAlertRecordResponse)
                .collect(Collectors.toList());

        AlertRecordListResponse response = new AlertRecordListResponse();
        response.setItems(items);
        response.setTotal(recordPage.getTotalElements());
        response.setPage(page);
        response.setSize(size);
        response.setTotalPages(recordPage.getTotalPages());

        return response;
    }

    @Override
    @Transactional
    public void resolveAlertRecord(Long id, String resolver, String resolveRemark) {
        Optional<AlertRecord> recordOpt = alertRecordRepository.findById(id);
        if (!recordOpt.isPresent()) {
            throw new RuntimeException("预警记录不存在");
        }

        AlertRecord record = recordOpt.get();
        record.setStatus("RESOLVED");
        record.setResolver(resolver);
        record.setResolveTime(LocalDateTime.now());
        record.setResolveRemark(resolveRemark);
        
        alertRecordRepository.save(record);
    }

    @Override
    @Transactional
    public void suppressAlertRecord(Long id, String suppressor, String suppressRemark, int suppressHours) {
        Optional<AlertRecord> recordOpt = alertRecordRepository.findById(id);
        if (!recordOpt.isPresent()) {
            throw new RuntimeException("预警记录不存在");
        }

        AlertRecord record = recordOpt.get();
        record.setStatus("SUPPRESSED");
        record.setSuppressor(suppressor);
        record.setSuppressTime(LocalDateTime.now());
        record.setSuppressRemark(suppressRemark);
        record.setSuppressExpireTime(LocalDateTime.now().plusHours(suppressHours));
        
        alertRecordRepository.save(record);
    }

    @Override
    @Transactional
    public MonitoringDashboardResponse createDashboard(MonitoringDashboardRequest request) {
        MonitoringDashboard dashboard = new MonitoringDashboard();
        dashboard.setName(request.getName());
        dashboard.setDescription(request.getDescription());
        dashboard.setType(request.getType());
        dashboard.setIsPublic(request.getIsPublic());
        dashboard.setTags(request.getTags());
        dashboard.setConfig(request.getConfig());
        dashboard.setCreator(request.getCreator());

        MonitoringDashboard savedDashboard = dashboardRepository.save(dashboard);
        return convertToDashboardResponse(savedDashboard);
    }

    @Override
    @Transactional
    public MonitoringDashboardResponse updateDashboard(Long id, MonitoringDashboardRequest request) {
        Optional<MonitoringDashboard> dashboardOpt = dashboardRepository.findById(id);
        if (!dashboardOpt.isPresent()) {
            throw new RuntimeException("监控仪表板不存在");
        }

        MonitoringDashboard dashboard = dashboardOpt.get();
        dashboard.setName(request.getName());
        dashboard.setDescription(request.getDescription());
        dashboard.setType(request.getType());
        dashboard.setIsPublic(request.getIsPublic());
        dashboard.setTags(request.getTags());
        dashboard.setConfig(request.getConfig());

        MonitoringDashboard savedDashboard = dashboardRepository.save(dashboard);
        return convertToDashboardResponse(savedDashboard);
    }

    @Override
    @Transactional
    public void deleteDashboard(Long id) {
        dashboardRepository.deleteById(id);
    }

    @Override
    public MonitoringDashboardResponse getDashboard(Long id) {
        Optional<MonitoringDashboard> dashboardOpt = dashboardRepository.findById(id);
        if (!dashboardOpt.isPresent()) {
            throw new RuntimeException("监控仪表板不存在");
        }
        
        // 增加查看次数
        MonitoringDashboard dashboard = dashboardOpt.get();
        dashboard.setViewCount(dashboard.getViewCount() + 1);
        dashboardRepository.save(dashboard);
        
        return convertToDashboardResponse(dashboard);
    }

    @Override
    public MonitoringDashboardListResponse listDashboards(int page, int size, String keyword, String type) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<MonitoringDashboard> dashboardPage;
        
        if (keyword != null && !keyword.trim().isEmpty() && type != null && !type.trim().isEmpty()) {
            dashboardPage = dashboardRepository.findByNameContainingIgnoreCaseAndType(
                    keyword, type, pageable);
        } else if (keyword != null && !keyword.trim().isEmpty()) {
            dashboardPage = dashboardRepository.findByNameContainingIgnoreCase(keyword, pageable);
        } else if (type != null && !type.trim().isEmpty()) {
            dashboardPage = dashboardRepository.findByType(type, pageable);
        } else {
            dashboardPage = dashboardRepository.findAll(pageable);
        }

        List<MonitoringDashboardResponse> items = dashboardPage.getContent().stream()
                .map(this::convertToDashboardResponse)
                .collect(Collectors.toList());

        MonitoringDashboardListResponse response = new MonitoringDashboardListResponse();
        response.setItems(items);
        response.setTotal(dashboardPage.getTotalElements());
        response.setPage(page);
        response.setSize(size);
        response.setTotalPages(dashboardPage.getTotalPages());

        return response;
    }

    @Override
    @Transactional
    public void toggleDashboardFavorite(Long id, String userId) {
        // 这里需要实现收藏/取消收藏逻辑
        // 可能需要额外的关联表来存储用户收藏的仪表板
        log.info("用户 {} 切换仪表板 {} 的收藏状态", userId, id);
    }

    @Override
    public Object queryMetricData(Long metricId, Long serverId, Long serviceId, String startTime, String endTime, String interval) {
        // 这里需要实现查询指标数据的逻辑
        // 可能需要从时序数据库中查询数据
        Map<String, Object> result = new HashMap<>();
        result.put("metricId", metricId);
        result.put("serverId", serverId);
        result.put("serviceId", serviceId);
        result.put("startTime", startTime);
        result.put("endTime", endTime);
        result.put("interval", interval);
        result.put("data", new Object[0]); // 实际数据需要从时序数据库中获取
        
        return result;
    }

    @Override
    public Object getMonitoringStatistics() {
        // 获取监控统计信息
        Map<String, Object> statistics = new HashMap<>();
        
        long totalMetrics = metricRepository.count();
        long enabledMetrics = metricRepository.countByEnabled(true);
        long totalRules = alertRuleRepository.count();
        long enabledRules = alertRuleRepository.countByEnabled(true);
        long activeAlerts = alertRecordRepository.countByStatus("ACTIVE");
        long resolvedAlerts = alertRecordRepository.countByStatus("RESOLVED");
        long suppressedAlerts = alertRecordRepository.countByStatus("SUPPRESSED");
        
        statistics.put("totalMetrics", totalMetrics);
        statistics.put("enabledMetrics", enabledMetrics);
        statistics.put("totalRules", totalRules);
        statistics.put("enabledRules", enabledRules);
        statistics.put("activeAlerts", activeAlerts);
        statistics.put("resolvedAlerts", resolvedAlerts);
        statistics.put("suppressedAlerts", suppressedAlerts);
        
        return statistics;
    }

    /**
     * 转换为监控指标响应DTO
     */
    private MonitoringMetricResponse convertToMetricResponse(MonitoringMetric metric) {
        MonitoringMetricResponse response = new MonitoringMetricResponse();
        response.setId(metric.getId());
        response.setName(metric.getName());
        response.setDescription(metric.getDescription());
        response.setType(metric.getType());
        response.setUnit(metric.getUnit());
        response.setServerId(metric.getServerId());
        response.setServiceId(metric.getServiceId());
        response.setTags(metric.getTags());
        response.setCollectInterval(60); // MonitoringMetric实体类中没有collectInterval字段，使用默认值60秒
        response.setRetentionDays(30); // MonitoringMetric实体类中没有retentionDays字段，使用默认值30天
        response.setEnabled(true); // MonitoringMetric实体类中没有enabled字段，使用默认值true
        response.setCreator("system"); // MonitoringMetric实体类中没有creator字段，使用默认值
        response.setCreatedAt(metric.getCreatedAt());
        response.setUpdatedAt(metric.getUpdatedAt());
        
        return response;
    }

    /**
     * 转换为预警规则响应DTO
     */
    private AlertRuleResponse convertToAlertRuleResponse(AlertRule rule) {
        AlertRuleResponse response = new AlertRuleResponse();
        response.setId(rule.getId());
        response.setName(rule.getName());
        response.setDescription(rule.getDescription());
        response.setMetricName(rule.getMetricName());
        response.setCondition(rule.getOperator().toString());
        response.setThreshold(rule.getThreshold());
        response.setSeverity(rule.getSeverity());
        response.setServerId(rule.getServerId());
        response.setServiceId(rule.getServiceId());
        response.setExecuteFrequency(60); // AlertRule实体类中没有executeFrequency字段，使用默认值60秒
        response.setNotificationConfig(rule.getNotificationConfig());
        response.setEnabled(rule.getStatus() == AlertRule.RuleStatus.ENABLED);
        response.setCreator(rule.getCreatedBy());
        response.setCreatedAt(rule.getCreatedAt());
        response.setUpdatedAt(rule.getUpdatedAt());
        
        return response;
    }

    /**
     * 转换为预警记录响应DTO
     */
    private AlertRecordResponse convertToAlertRecordResponse(AlertRecord record) {
        AlertRecordResponse response = new AlertRecordResponse();
        response.setId(record.getId());
        response.setRuleId(record.getRuleId());
        response.setRuleName(record.getRuleName());
        response.setMetricName(record.getMetricName());
        response.setCurrentValue(record.getCurrentValue());
        response.setThreshold(record.getThreshold());
        response.setOperator(""); // AlertRecord实体类中没有operator字段，使用空字符串
        response.setSeverity(record.getSeverity().toString());
        response.setStatus(record.getStatus().toString());
        response.setServerId(record.getServerId());
        response.setServerName(record.getServerName());
        response.setServiceId(record.getServiceId());
        response.setServiceName(record.getServiceName());
        response.setMessage(record.getMessage());
        response.setAdditionalInfo(null); // AlertRecord实体类中没有additionalInfo字段，使用null
        response.setNotificationStatus(record.getNotified() != null && record.getNotified() ? "SENT" : "PENDING");
        response.setTriggeredAt(record.getCreatedAt());
        response.setResolvedAt(record.getResolvedAt());
        response.setResolvedBy(record.getAcknowledgedBy());
        response.setResolutionNote(""); // AlertRecord实体类中没有resolutionNote字段，使用空字符串
        response.setCreatedAt(record.getCreatedAt());
        response.setUpdatedAt(record.getUpdatedAt());
        
        // 获取规则名称
        if (response.getRuleName() == null && record.getRuleId() != null) {
            AlertRule rule = alertRuleRepository.findById(record.getRuleId()).orElse(null);
            if (rule != null) {
                response.setRuleName(rule.getName());
            }
        }
        
        return response;
    }

    /**
     * 转换为监控仪表板响应DTO
     */
    private MonitoringDashboardResponse convertToDashboardResponse(MonitoringDashboard dashboard) {
        MonitoringDashboardResponse response = new MonitoringDashboardResponse();
        response.setId(dashboard.getId());
        response.setName(dashboard.getName());
        response.setDescription(dashboard.getDescription());
        response.setType(dashboard.getType());
        response.setIsPublic(dashboard.getIsPublic());
        response.setTags(dashboard.getTags());
        response.setConfig(dashboard.getConfig());
        response.setViewCount(0); // MonitoringDashboard实体类中没有viewCount字段，使用默认值0
        response.setFavoriteCount(0); // MonitoringDashboard实体类中没有favoriteCount字段，使用默认值0
        response.setCreator(dashboard.getCreatedBy());
        response.setCreatedAt(dashboard.getCreatedAt());
        response.setUpdatedAt(dashboard.getUpdatedAt());
        
        return response;
    }
}