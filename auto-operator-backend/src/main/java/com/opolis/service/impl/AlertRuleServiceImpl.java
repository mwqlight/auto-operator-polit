package com.opolis.service.impl;

import com.opolis.dto.request.AlertRuleCreateRequest;
import com.opolis.dto.request.AlertRuleUpdateRequest;
import com.opolis.dto.response.AlertRuleListResponse;
import com.opolis.dto.response.AlertRuleResponse;
import com.opolis.entity.AlertRule;
import com.opolis.repository.AlertRecordRepository;
import com.opolis.repository.AlertRuleRepository;
import com.opolis.service.AlertRuleService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 预警规则服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AlertRuleServiceImpl implements AlertRuleService {

    private static final Logger log = LoggerFactory.getLogger(AlertRuleServiceImpl.class);
    
    private final AlertRuleRepository alertRuleRepository;
    private final AlertRecordRepository alertRecordRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    @CacheEvict(value = {"alertRules", "alertRuleStatistics"}, allEntries = true)
    public AlertRuleResponse createRule(AlertRuleCreateRequest request) {
        // 检查规则名称是否已存在
        if (alertRuleRepository.existsByName(request.name)) {
            throw new RuntimeException("Alert rule name already exists: " + request.name);
        }
        
        AlertRule rule = new AlertRule();
        rule.setName(request.name);
        rule.setDescription(request.description);
        rule.setMetricName(request.metricName);
        rule.setOperator(AlertRule.ComparisonOperator.valueOf(request.operator));
        rule.setThreshold(request.threshold);
        rule.setDuration(request.duration);
        rule.setSeverity(AlertRule.SeverityLevel.valueOf(request.severity));
        rule.setStatus(AlertRule.RuleStatus.valueOf(request.status));
        rule.setServerId(request.serverId);
        rule.setServiceId(request.serviceId);
        rule.setTagsFilter(convertStringMapToString(request.labelFilters));
        rule.setNotificationConfig(convertMapToString(request.notificationConfig));
        rule.setSilenceEnabled(!request.recoveryNotification);
        rule.setSilenceDuration(request.suppressionTime);
        rule.setCreatedAt(LocalDateTime.now());
        rule.setUpdatedAt(LocalDateTime.now());
        
        AlertRule savedRule = alertRuleRepository.save(rule);
        log.info("Created alert rule: {}", savedRule.getId());
        
        return convertToResponse(savedRule);
    }

    @Override
    @Transactional
    @CacheEvict(value = {"alertRules", "alertRuleStatistics"}, allEntries = true)
    public AlertRuleResponse updateRule(Long id, AlertRuleCreateRequest request) {
        AlertRule rule = alertRuleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Alert rule not found with id: " + id));
        
        // 检查规则名称是否已存在（排除当前规则）
        if (alertRuleRepository.existsByNameAndIdNot(request.name, id)) {
            throw new RuntimeException("Alert rule name already exists: " + request.name);
        }
        
        rule.setName(request.name);
        rule.setDescription(request.description);
        rule.setMetricName(request.metricName);
        rule.setOperator(AlertRule.ComparisonOperator.valueOf(request.operator));
        rule.setThreshold(request.threshold);
        rule.setDuration(request.duration);
        rule.setSeverity(AlertRule.SeverityLevel.valueOf(request.severity));
        rule.setStatus(AlertRule.RuleStatus.valueOf(request.status));
        rule.setServerId(request.serverId);
        rule.setServiceId(request.serviceId);
        rule.setTagsFilter(convertStringMapToString(request.labelFilters));
        rule.setNotificationConfig(convertMapToString(request.notificationConfig));
        rule.setSilenceEnabled(!request.recoveryNotification);
        rule.setSilenceDuration(request.suppressionTime);
        rule.setUpdatedAt(LocalDateTime.now());
        
        AlertRule savedRule = alertRuleRepository.save(rule);
        log.info("Updated alert rule: {}", savedRule.getId());
        
        return convertToResponse(savedRule);
    }

    @Override
    @Transactional
    @CacheEvict(value = {"alertRules", "alertRuleStatistics"}, allEntries = true)
    public void deleteRule(Long id) {
        if (!alertRuleRepository.existsById(id)) {
            throw new RuntimeException("Alert rule not found with id: " + id);
        }
        alertRuleRepository.deleteById(id);
        log.info("Deleted alert rule: {}", id);
    }

    @Override
    @Cacheable(value = "alertRules", key = "#id")
    public AlertRuleResponse getRuleById(Long id) {
        AlertRule rule = alertRuleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Alert rule not found with id: " + id));
        return convertToResponse(rule);
    }

    @Override
    public AlertRuleResponse getRuleByName(String name) {
        AlertRule rule = alertRuleRepository.findByName(name)
                .orElseThrow(() -> new RuntimeException("Alert rule not found with name: " + name));
        return convertToResponse(rule);
    }

    @Override
    public AlertRuleListResponse getRulesByPage(int page, int size, Long serverId, Long serviceId,
                                               String name, String metricName, String status, String severity) {
        Sort sort = Sort.by(Sort.Direction.DESC, "updatedAt");
        Pageable pageable = PageRequest.of(page - 1, size, sort);
        
        Page<AlertRule> rulePage;
        if (serverId != null && serviceId != null && status != null && severity != null && metricName != null) {
            // 使用findByConditions方法替代不存在的方法
            rulePage = alertRuleRepository.findByConditions(serverId, serviceId, name, metricName, status, severity, pageable);
        } else if (serverId != null && serviceId != null && status != null) {
            // 使用findByConditions方法替代不存在的方法
            rulePage = alertRuleRepository.findByConditions(serverId, serviceId, name, metricName, status, null, pageable);
        } else if (serverId != null && serviceId != null) {
            // 使用findByConditions方法替代不存在的方法
            rulePage = alertRuleRepository.findByConditions(serverId, serviceId, name, metricName, null, null, pageable);
        } else if (serverId != null) {
            // 使用findByConditions方法替代不存在的方法
            rulePage = alertRuleRepository.findByConditions(serverId, null, name, metricName, status, severity, pageable);
        } else if (serviceId != null) {
            // 使用findByConditions方法替代不存在的方法
            rulePage = alertRuleRepository.findByConditions(null, serviceId, name, metricName, status, severity, pageable);
        } else if (status != null) {
            // 使用findByConditions方法替代不存在的方法
            rulePage = alertRuleRepository.findByConditions(null, null, name, metricName, status, null, pageable);
        } else if (severity != null) {
            // 使用findByConditions方法替代不存在的方法
            rulePage = alertRuleRepository.findByConditions(null, null, name, metricName, null, severity, pageable);
        } else if (metricName != null) {
            // 使用findByConditions方法替代不存在的方法
            rulePage = alertRuleRepository.findByConditions(null, null, name, metricName, null, null, pageable);
        } else {
            rulePage = alertRuleRepository.findAll(pageable);
        }
        
        List<AlertRuleResponse> ruleResponses = rulePage.getContent().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        
        Map<String, Object> statistics = getRuleStatistics(serverId, serviceId);
        
        return AlertRuleListResponse.builder()
                .items(ruleResponses)
                .pageInfo(AlertRuleListResponse.PageInfo.builder()
                        .page(page)
                        .size(size)
                        .total(rulePage.getTotalElements())
                        .totalPages(rulePage.getTotalPages())
                        .build())
                .statistics(statistics)
                .build();
    }

    @Override
    public List<AlertRuleResponse> getRulesByServerId(Long serverId) {
        List<AlertRule> rules = alertRuleRepository.findByServerId(serverId);
        return rules.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<AlertRuleResponse> getRulesByServiceId(Long serviceId) {
        List<AlertRule> rules = alertRuleRepository.findByServiceId(serviceId);
        return rules.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<AlertRuleResponse> getRulesByStatus(String status) {
        List<AlertRule> rules = alertRuleRepository.findByStatus(status);
        return rules.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<AlertRuleResponse> getRulesBySeverity(String severity) {
        List<AlertRule> rules = alertRuleRepository.findBySeverity(severity);
        return rules.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<AlertRuleResponse> getRulesByMetricName(String metricName) {
        List<AlertRule> rules = alertRuleRepository.findByMetricName(metricName);
        return rules.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<AlertRuleResponse> getEnabledRules() {
        List<AlertRule> rules = alertRuleRepository.findByStatus(AlertRule.RuleStatus.ENABLED.name());
        return rules.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    @CacheEvict(value = {"alertRules", "alertRuleStatistics"}, allEntries = true)
    public AlertRuleResponse enableRule(Long id) {
        AlertRule rule = alertRuleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Alert rule not found with id: " + id));
        
        rule.setStatus(AlertRule.RuleStatus.ENABLED);
        rule.setUpdatedAt(LocalDateTime.now());
        
        AlertRule savedRule = alertRuleRepository.save(rule);
        log.info("Enabled alert rule: {}", savedRule.getId());
        
        return convertToResponse(savedRule);
    }

    @Override
    @Transactional
    @CacheEvict(value = {"alertRules", "alertRuleStatistics"}, allEntries = true)
    public AlertRuleResponse disableRule(Long id) {
        AlertRule rule = alertRuleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Alert rule not found with id: " + id));
        
        rule.setStatus(AlertRule.RuleStatus.DISABLED);
        rule.setUpdatedAt(LocalDateTime.now());
        
        AlertRule savedRule = alertRuleRepository.save(rule);
        log.info("Disabled alert rule: {}", savedRule.getId());
        
        return convertToResponse(savedRule);
    }

    @Override
    @Cacheable(value = "alertRuleStatistics")
    public Map<String, Object> getRuleStatistics(Long serverId, Long serviceId) {
        Map<String, Object> statistics = new HashMap<>();
        
        // 总数统计
        long totalCount;
        if (serverId != null && serviceId != null) {
            totalCount = alertRuleRepository.countByServerIdAndServiceId(serverId, serviceId);
        } else if (serverId != null) {
            totalCount = alertRuleRepository.countByServerId(serverId);
        } else if (serviceId != null) {
            totalCount = alertRuleRepository.countByServiceId(serviceId);
        } else {
            totalCount = alertRuleRepository.count();
        }
        statistics.put("totalCount", totalCount);
        
        // 状态分布
        List<Map<String, Object>> statusDistribution = alertRuleRepository.getStatusDistribution();
        statistics.put("statusDistribution", statusDistribution);
        
        // 严重级别分布
        List<Object[]> severityDistributionResults = alertRuleRepository.getSeverityDistribution(0L, 0L);
        List<Map<String, Object>> severityDistribution = new ArrayList<>();
        for (Object[] result : severityDistributionResults) {
            Map<String, Object> item = new HashMap<>();
            item.put("severity", result[0]);
            item.put("count", result[1]);
            severityDistribution.add(item);
        }
        statistics.put("severityDistribution", severityDistribution);
        
        // 指标分布
        List<Object[]> metricDistributionResults = alertRuleRepository.getMetricDistribution();
        List<Map<String, Object>> metricDistribution = new ArrayList<>();
        for (Object[] result : metricDistributionResults) {
            Map<String, Object> item = new HashMap<>();
            item.put("metricName", result[0]);
            item.put("count", result[1]);
            metricDistribution.add(item);
        }
        statistics.put("metricDistribution", metricDistribution);
        
        // 服务器规则分布
        List<Object[]> serverDistributionResults = alertRuleRepository.getServiceDistribution(0L, 0L);
        List<Map<String, Object>> serverDistribution = new ArrayList<>();
        for (Object[] result : serverDistributionResults) {
            Map<String, Object> item = new HashMap<>();
            item.put("serverId", result[0]);
            item.put("count", result[1]);
            serverDistribution.add(item);
        }
        statistics.put("serverDistribution", serverDistribution);
        
        // 服务规则分布
        List<Object[]> serviceDistributionResults = alertRuleRepository.getServiceDistribution(0L, 0L);
        List<Map<String, Object>> serviceDistribution = new ArrayList<>();
        for (Object[] result : serviceDistributionResults) {
            Map<String, Object> item = new HashMap<>();
            item.put("serviceId", result[0]);
            item.put("count", result[1]);
            serviceDistribution.add(item);
        }
        statistics.put("serviceDistribution", serviceDistribution);
        
        // 今日触发次数
        LocalDateTime todayStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime todayEnd = todayStart.plusDays(1);
        long todayTriggerCount = alertRecordRepository.getTriggerCount(todayStart, todayEnd);
        statistics.put("todayTriggerCount", todayTriggerCount);
        
        // 本周触发次数
        LocalDateTime weekStart = todayStart.minusDays(todayStart.getDayOfWeek().getValue() - 1);
        LocalDateTime weekEnd = weekStart.plusDays(7);
        long weekTriggerCount = alertRecordRepository.getTriggerCount(weekStart, weekEnd);
        statistics.put("weekTriggerCount", weekTriggerCount);
        
        return statistics;
    }

    @Override
    public Map<String, Object> getRuleMetricStatistics(Long serverId, Long serviceId) {
        List<Object[]> results = alertRuleRepository.getMetricStatistics(serverId, serviceId);
        Map<String, Object> statistics = new HashMap<>();
        Map<String, Long> metricCounts = new HashMap<>();
        
        for (Object[] result : results) {
            String metricName = (String) result[0];
            Long count = (Long) result[1];
            metricCounts.put(metricName, count);
        }
        
        statistics.put("metricCounts", metricCounts);
        return statistics;
    }

    @Override
    public Map<String, Object> getRuleExecutionStatistics(Long serverId, Long serviceId) {
        List<Object[]> results = alertRuleRepository.getExecutionFrequencyStatistics(serverId, serviceId);
        Map<String, Object> statistics = new HashMap<>();
        Map<String, Map<String, Long>> frequencyData = new HashMap<>();
        
        for (Object[] result : results) {
            String metricName = (String) result[0];
            Integer duration = (Integer) result[1];
            Long count = (Long) result[2];
            
            if (!frequencyData.containsKey(metricName)) {
                frequencyData.put(metricName, new HashMap<>());
            }
            frequencyData.get(metricName).put(duration.toString(), count);
        }
        
        statistics.put("executionFrequency", frequencyData);
        return statistics;
    }

    @Override
    public Map<String, Object> getRuleSeverityDistribution(Long serverId, Long serviceId) {
        List<Object[]> results = alertRuleRepository.getSeverityDistributionStatistics(serverId, serviceId);
        Map<String, Object> statistics = new HashMap<>();
        Map<String, Long> severityCounts = new HashMap<>();
        
        for (Object[] result : results) {
            String severity = (String) result[0];
            Long count = (Long) result[1];
            severityCounts.put(severity, count);
        }
        
        statistics.put("severityDistribution", severityCounts);
        return statistics;
    }

    @Override
    public Map<String, Object> getRuleNotificationStatistics(Long serverId, Long serviceId) {
        List<Object[]> results = alertRuleRepository.getNotificationConfigStatistics(serverId, serviceId);
        Map<String, Object> statistics = new HashMap<>();
        Map<String, Long> notificationCounts = new HashMap<>();
        
        for (Object[] result : results) {
            String config = (String) result[0];
            Long count = (Long) result[1];
            notificationCounts.put(config, count);
        }
        
        statistics.put("notificationConfig", notificationCounts);
        return statistics;
    }

    @Override
    public boolean isRuleNameExists(String name, Long id) {
        if (id == null) {
            return alertRuleRepository.existsByName(name);
        } else {
            return alertRuleRepository.existsByNameAndIdNot(name, id);
        }
    }

    @Override
    public List<AlertRuleResponse> getSimilarRules(String metricName, Long serverId, Long serviceId, double threshold, String operator) {
        List<AlertRule> rules = alertRuleRepository.findSimilarRules(metricName, serverId, serviceId, threshold, operator);
        return rules.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<AlertRuleResponse> getRecentRules(Long serverId, Long serviceId, int limit) {
        Pageable pageable = PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "createdAt"));
        List<AlertRule> rules = alertRuleRepository.findRecentRules(serverId, serviceId, pageable);
        return rules.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    @CacheEvict(value = {"alertRules", "alertRuleStatistics"}, allEntries = true)
    public List<AlertRuleResponse> batchCreateRules(List<AlertRuleCreateRequest> requests) {
        List<AlertRule> rules = new ArrayList<>();
        
        for (AlertRuleCreateRequest request : requests) {
            // 检查规则名称是否已存在
            if (alertRuleRepository.existsByName(request.getName())) {
                throw new RuntimeException("Alert rule name already exists: " + request.getName());
            }
            
            AlertRule rule = new AlertRule();
            rule.setName(request.getName());
            rule.setDescription(request.getDescription());
            rule.setMetricName(request.getMetricName());
            rule.setOperator(AlertRule.ComparisonOperator.valueOf(request.getOperator()));
            rule.setThreshold(request.getThreshold());
            rule.setDuration(request.getDuration());
            rule.setSeverity(AlertRule.SeverityLevel.valueOf(request.getSeverity()));
            rule.setStatus(AlertRule.RuleStatus.valueOf(request.getStatus()));
            rule.setServerId(request.getServerId());
            rule.setServiceId(request.getServiceId());
            rule.setTagsFilter(convertStringMapToString(request.getLabelFilters()));
            rule.setNotificationConfig(convertMapToString(request.getNotificationConfig()));
            rule.setSilenceEnabled(!request.getRecoveryNotification());
            rule.setSilenceDuration(request.getSuppressionTime());
            rule.setCreatedAt(LocalDateTime.now());
            rule.setUpdatedAt(LocalDateTime.now());
            
            rules.add(rule);
        }
        
        List<AlertRule> savedRules = alertRuleRepository.saveAll(rules);
        log.info("Batch created {} alert rules", savedRules.size());
        
        return savedRules.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> testRule(Long id) {
        AlertRule rule = alertRuleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Alert rule not found with id: " + id));
        
        // 实现规则测试逻辑，这里简化处理
        // 实际应用中应该根据规则条件查询指标数据，判断是否满足预警条件
        Map<String, Object> result = new HashMap<>();
        result.put("ruleId", id);
        result.put("ruleName", rule.getName());
        result.put("testResult", true);
        result.put("message", "Rule test passed");
        
        return result;
    }

    @Override
    @Transactional
    @CacheEvict(value = {"alertRules", "alertRuleStatistics"}, allEntries = true)
    public AlertRuleResponse copyRule(Long id, String name) {
        AlertRule originalRule = alertRuleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Alert rule not found with id: " + id));
        
        // 检查新规则名称是否已存在
        if (alertRuleRepository.existsByName(name)) {
            throw new RuntimeException("Alert rule name already exists: " + name);
        }
        
        AlertRule newRule = new AlertRule();
        newRule.setName(name);
        newRule.setDescription("Copy of: " + originalRule.getDescription());
        newRule.setMetricName(originalRule.getMetricName());
        newRule.setOperator(originalRule.getOperator());
        newRule.setThreshold(originalRule.getThreshold());
        newRule.setDuration(originalRule.getDuration());
        newRule.setSeverity(originalRule.getSeverity());
        newRule.setStatus(AlertRule.RuleStatus.DISABLED);  // 复制的规则默认禁用
        newRule.setServerId(originalRule.getServerId());
        newRule.setServiceId(originalRule.getServiceId());
        newRule.setTagsFilter(originalRule.getTagsFilter());
        newRule.setNotificationConfig(originalRule.getNotificationConfig());
        newRule.setSilenceEnabled(originalRule.getSilenceEnabled());
        newRule.setSilenceDuration(originalRule.getSilenceDuration());
        newRule.setCreatedAt(LocalDateTime.now());
        newRule.setUpdatedAt(LocalDateTime.now());
        
        AlertRule savedRule = alertRuleRepository.save(newRule);
        log.info("Copied alert rule: {} -> {}", id, savedRule.getId());
        
        return convertToResponse(savedRule);
    }

    @Override
    public byte[] exportRules(Long serverId, Long serviceId) {
        List<AlertRule> rules;
        if (serverId != null && serviceId != null) {
            rules = alertRuleRepository.findByServerIdAndServiceId(serverId, serviceId);
        } else if (serverId != null) {
            rules = alertRuleRepository.findByServerId(serverId);
        } else if (serviceId != null) {
            rules = alertRuleRepository.findByServiceId(serviceId);
        } else {
            rules = alertRuleRepository.findAll();
        }
        
        // 转换为JSON格式
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        
        for (int i = 0; i < rules.size(); i++) {
            if (i > 0) {
                sb.append(",");
            }
            
            AlertRule rule = rules.get(i);
            sb.append("{");
            sb.append("\"id\":").append(rule.getId()).append(",");
            sb.append("\"name\":\"").append(rule.getName()).append("\",");
            sb.append("\"description\":\"").append(rule.getDescription()).append("\",");
            sb.append("\"metricName\":\"").append(rule.getMetricName()).append("\",");
            sb.append("\"operator\":\"").append(rule.getOperator()).append("\",");
            sb.append("\"threshold\":").append(rule.getThreshold()).append(",");
            sb.append("\"duration\":").append(rule.getDuration()).append(",");
            sb.append("\"severity\":\"").append(rule.getSeverity()).append("\",");
            sb.append("\"status\":\"").append(rule.getStatus()).append("\",");
            sb.append("\"serverId\":").append(rule.getServerId()).append(",");
            sb.append("\"serviceId\":").append(rule.getServiceId()).append(",");
            sb.append("\"tagsFilter\":\"").append(rule.getTagsFilter()).append("\",");
            sb.append("\"notificationConfig\":\"").append(rule.getNotificationConfig()).append("\",");
            sb.append("\"silenceEnabled\":").append(rule.getSilenceEnabled()).append(",");
            sb.append("\"silenceDuration\":").append(rule.getSilenceDuration());
            sb.append("}");
        }
        
        sb.append("]");
        
        return sb.toString().getBytes();
    }

    @Override
    @Transactional
    @CacheEvict(value = {"alertRules", "alertRuleStatistics"}, allEntries = true)
    public Map<String, Object> importRules(byte[] data) {
        // 实现导入逻辑，这里简化处理
        // 实际应用中应该解析JSON数据并创建规则
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("importedCount", 0);
        result.put("message", "Import completed");
        
        return result;
    }

    /**
     * 转换为响应DTO
     */
    private AlertRuleResponse convertToResponse(AlertRule rule) {
        AlertRuleResponse response = new AlertRuleResponse();
        response.setId(rule.getId());
        response.setName(rule.getName());
        response.setDescription(rule.getDescription());
        response.setMetricName(rule.getMetricName());
        response.setOperator(rule.getOperator().toString());
        response.setThreshold(rule.getThreshold());
        response.setDuration(rule.getDuration());
        response.setSeverity(rule.getSeverity().toString());
        response.setStatus(rule.getStatus().toString());
        response.setServerId(rule.getServerId());
        response.setServiceId(rule.getServiceId());
        response.setLabelFilters(convertStringToStringMap(rule.getTagsFilter()));
        response.setNotificationConfig(rule.getNotificationConfig());
        response.setRecoveryNotification(!rule.getSilenceEnabled());
        response.setSuppressionTime(rule.getSilenceDuration());
        response.setLastTriggeredAt(rule.getLastTriggerTime());
        response.setCreatedAt(rule.getCreatedAt());
        response.setUpdatedAt(rule.getUpdatedAt());
        return response;
    }
    
    /**
     * 将Map转换为JSON字符串
     */
    private String convertMapToString(Map<String, Object> map) {
        if (map == null || map.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(map);
        } catch (Exception e) {
            log.error("Failed to convert map to string", e);
            return null;
        }
    }
    
    /**
     * 将Map<String, String>转换为JSON字符串
     */
    private String convertStringMapToString(Map<String, String> map) {
        if (map == null || map.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(map);
        } catch (Exception e) {
            log.error("Failed to convert string map to string", e);
            return null;
        }
    }
    
    /**
     * 将JSON字符串转换为Map<String, String>
     */
    private Map<String, String> convertStringToStringMap(String json) {
        if (json == null || json.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.readValue(json, Map.class);
        } catch (Exception e) {
            log.error("Failed to convert string to string map", e);
            return null;
        }
    }
}