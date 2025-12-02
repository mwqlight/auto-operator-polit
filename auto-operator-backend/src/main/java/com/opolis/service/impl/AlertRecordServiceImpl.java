package com.opolis.service.impl;

import com.opolis.dto.response.AlertRecordListResponse;
import com.opolis.dto.response.AlertRecordResponse;
import com.opolis.entity.AlertRecord;
import com.opolis.repository.AlertRecordRepository;
import com.opolis.service.AlertRecordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
 * 预警记录服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AlertRecordServiceImpl implements AlertRecordService {

    private final AlertRecordRepository alertRecordRepository;

    @Override
    @Transactional
    @CacheEvict(value = {"alertRecords", "alertRecordStatistics"}, allEntries = true)
    public AlertRecordResponse createRecord(Long ruleId, double currentValue, String message) {
        AlertRecord record = AlertRecord.builder()
                .ruleId(ruleId)
                .currentValue(currentValue)
                .message(message)
                .status("OPEN")
                .triggerTime(LocalDateTime.now())
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();
        
        AlertRecord savedRecord = alertRecordRepository.save(record);
        log.info("Created alert record: {}", savedRecord.getId());
        
        return convertToResponse(savedRecord);
    }

    @Override
    @Transactional
    @CacheEvict(value = {"alertRecords", "alertRecordStatistics"}, allEntries = true)
    public AlertRecordResponse updateRecord(Long id, String message) {
        AlertRecord record = alertRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Alert record not found with id: " + id));
        
        record.setMessage(message);
        record.setUpdateTime(LocalDateTime.now());
        
        AlertRecord savedRecord = alertRecordRepository.save(record);
        log.info("Updated alert record: {}", savedRecord.getId());
        
        return convertToResponse(savedRecord);
    }

    @Override
    @Transactional
    @CacheEvict(value = {"alertRecords", "alertRecordStatistics"}, allEntries = true)
    public void deleteRecord(Long id) {
        if (!alertRecordRepository.existsById(id)) {
            throw new RuntimeException("Alert record not found with id: " + id);
        }
        alertRecordRepository.deleteById(id);
        log.info("Deleted alert record: {}", id);
    }

    @Override
    @Cacheable(value = "alertRecords", key = "#id")
    public AlertRecordResponse getRecordById(Long id) {
        AlertRecord record = alertRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Alert record not found with id: " + id));
        return convertToResponse(record);
    }

    @Override
    public AlertRecordListResponse getRecordsByPage(int page, int size, Long serverId, Long serviceId,
                                                   String ruleName, String metricName, String status, String severity,
                                                   LocalDateTime startTime, LocalDateTime endTime) {
        Sort sort = Sort.by(Sort.Direction.DESC, "triggerTime");
        Pageable pageable = PageRequest.of(page - 1, size, sort);
        
        Page<AlertRecord> recordPage;
        if (serverId != null && serviceId != null && ruleName != null && metricName != null && 
            status != null && severity != null && startTime != null && endTime != null) {
            recordPage = alertRecordRepository.findByServerIdAndServiceIdAndRuleNameAndMetricNameAndStatusAndSeverityAndTriggerTimeBetween(
                    serverId, serviceId, ruleName, metricName, status, severity, startTime, endTime, pageable);
        } else if (serverId != null && serviceId != null && status != null) {
            recordPage = alertRecordRepository.findByServerIdAndServiceIdAndStatus(serverId, serviceId, status, pageable);
        } else if (serverId != null && serviceId != null) {
            recordPage = alertRecordRepository.findByServerIdAndServiceId(serverId, serviceId, pageable);
        } else if (serverId != null) {
            recordPage = alertRecordRepository.findByServerId(serverId, pageable);
        } else if (serviceId != null) {
            recordPage = alertRecordRepository.findByServiceId(serviceId, pageable);
        } else if (status != null) {
            recordPage = alertRecordRepository.findByStatus(status, pageable);
        } else if (severity != null) {
            recordPage = alertRecordRepository.findBySeverity(severity, pageable);
        } else if (startTime != null && endTime != null) {
            recordPage = alertRecordRepository.findByTriggerTimeBetween(startTime, endTime, pageable);
        } else {
            recordPage = alertRecordRepository.findAll(pageable);
        }
        
        List<AlertRecordResponse> recordResponses = recordPage.getContent().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        
        Map<String, Object> statistics = getRecordStatistics(serverId, serviceId, startTime, endTime);
        
        return AlertRecordListResponse.builder()
                .items(recordResponses)
                .pagination(Map.of(
                        "current", page,
                        "size", size,
                        "total", recordPage.getTotalElements(),
                        "pages", recordPage.getTotalPages()
                ))
                .statistics(statistics)
                .build();
    }

    @Override
    public List<AlertRecordResponse> getRecordsByRuleId(Long ruleId) {
        List<AlertRecord> records = alertRecordRepository.findByRuleId(ruleId);
        return records.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<AlertRecordResponse> getRecordsByRuleName(String ruleName) {
        List<AlertRecord> records = alertRecordRepository.findByRuleName(ruleName);
        return records.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<AlertRecordResponse> getRecordsByMetricName(String metricName) {
        List<AlertRecord> records = alertRecordRepository.findByMetricName(metricName);
        return records.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<AlertRecordResponse> getRecordsByServerId(Long serverId) {
        List<AlertRecord> records = alertRecordRepository.findByServerId(serverId);
        return records.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<AlertRecordResponse> getRecordsByServiceId(Long serviceId) {
        List<AlertRecord> records = alertRecordRepository.findByServiceId(serviceId);
        return records.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<AlertRecordResponse> getRecordsBySeverity(String severity) {
        List<AlertRecord> records = alertRecordRepository.findBySeverity(severity);
        return records.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<AlertRecordResponse> getRecordsByStatus(String status) {
        List<AlertRecord> records = alertRecordRepository.findByStatus(status);
        return records.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<AlertRecordResponse> getRecordsByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        List<AlertRecord> records = alertRecordRepository.findByTriggerTimeBetween(startTime, endTime);
        return records.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<AlertRecordResponse> getRecentRecords(Long serverId, Long serviceId, int limit) {
        Sort sort = Sort.by(Sort.Direction.DESC, "triggerTime");
        Pageable pageable = PageRequest.of(0, limit, sort);
        
        Page<AlertRecord> recordPage;
        if (serverId != null && serviceId != null) {
            recordPage = alertRecordRepository.findByServerIdAndServiceId(serverId, serviceId, pageable);
        } else if (serverId != null) {
            recordPage = alertRecordRepository.findByServerId(serverId, pageable);
        } else if (serviceId != null) {
            recordPage = alertRecordRepository.findByServiceId(serviceId, pageable);
        } else {
            recordPage = alertRecordRepository.findAll(pageable);
        }
        
        return recordPage.getContent().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<AlertRecordResponse> getOpenRecords(Long serverId, Long serviceId) {
        List<AlertRecord> records;
        if (serverId != null && serviceId != null) {
            records = alertRecordRepository.findByServerIdAndServiceIdAndStatus(serverId, serviceId, "OPEN");
        } else if (serverId != null) {
            records = alertRecordRepository.findByServerIdAndStatus(serverId, "OPEN");
        } else if (serviceId != null) {
            records = alertRecordRepository.findByServiceIdAndStatus(serviceId, "OPEN");
        } else {
            records = alertRecordRepository.findByStatus("OPEN");
        }
        
        return records.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    @CacheEvict(value = {"alertRecords", "alertRecordStatistics"}, allEntries = true)
    public AlertRecordResponse resolveRecord(Long id, String resolvedBy, String resolutionNote) {
        AlertRecord record = alertRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Alert record not found with id: " + id));
        
        record.setStatus("RESOLVED");
        record.setResolvedBy(resolvedBy);
        record.setResolutionNote(resolutionNote);
        record.setResolveTime(LocalDateTime.now());
        record.setUpdateTime(LocalDateTime.now());
        
        AlertRecord savedRecord = alertRecordRepository.save(record);
        log.info("Resolved alert record: {}", savedRecord.getId());
        
        return convertToResponse(savedRecord);
    }

    @Override
    @Transactional
    @CacheEvict(value = {"alertRecords", "alertRecordStatistics"}, allEntries = true)
    public AlertRecordResponse suppressRecord(Long id, int suppressTime) {
        AlertRecord record = alertRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Alert record not found with id: " + id));
        
        record.setStatus("SUPPRESSED");
        record.setSuppressUntil(LocalDateTime.now().plusMinutes(suppressTime));
        record.setUpdateTime(LocalDateTime.now());
        
        AlertRecord savedRecord = alertRecordRepository.save(record);
        log.info("Suppressed alert record: {} for {} minutes", savedRecord.getId(), suppressTime);
        
        return convertToResponse(savedRecord);
    }

    @Override
    @Cacheable(value = "alertRecordStatistics")
    public Map<String, Object> getRecordStatistics(Long serverId, Long serviceId, LocalDateTime startTime, LocalDateTime endTime) {
        Map<String, Object> statistics = new HashMap<>();
        
        // 总数统计
        long totalCount;
        if (serverId != null && serviceId != null && startTime != null && endTime != null) {
            totalCount = alertRecordRepository.countByServerIdAndServiceIdAndTriggerTimeBetween(
                    serverId, serviceId, startTime, endTime);
        } else if (serverId != null && serviceId != null) {
            totalCount = alertRecordRepository.countByServerIdAndServiceId(serverId, serviceId);
        } else if (serverId != null) {
            totalCount = alertRecordRepository.countByServerId(serverId);
        } else if (serviceId != null) {
            totalCount = alertRecordRepository.countByServiceId(serviceId);
        } else if (startTime != null && endTime != null) {
            totalCount = alertRecordRepository.countByTriggerTimeBetween(startTime, endTime);
        } else {
            totalCount = alertRecordRepository.count();
        }
        statistics.put("totalCount", totalCount);
        
        // 状态分布
        List<Map<String, Object>> statusDistribution = alertRecordRepository.getStatusDistribution();
        statistics.put("statusDistribution", statusDistribution);
        
        // 严重级别分布
        List<Map<String, Object>> severityDistribution = alertRecordRepository.getSeverityDistribution();
        statistics.put("severityDistribution", severityDistribution);
        
        // 指标分布
        List<Map<String, Object>> metricDistribution = alertRecordRepository.getMetricDistribution();
        statistics.put("metricDistribution", metricDistribution);
        
        // 服务器分布
        List<Map<String, Object>> serverDistribution = alertRecordRepository.getServerDistribution();
        statistics.put("serverDistribution", serverDistribution);
        
        // 服务分布
        List<Map<String, Object>> serviceDistribution = alertRecordRepository.getServiceDistribution();
        statistics.put("serviceDistribution", serviceDistribution);
        
        // 今日新增记录数
        LocalDateTime todayStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime todayEnd = todayStart.plusDays(1);
        long todayNewCount = alertRecordRepository.countByTriggerTimeBetween(todayStart, todayEnd);
        statistics.put("todayNewCount", todayNewCount);
        
        // 今日解决记录数
        long todayResolvedCount = alertRecordRepository.countByResolveTimeBetween(todayStart, todayEnd);
        statistics.put("todayResolvedCount", todayResolvedCount);
        
        // 平均解决时间
        double avgResolveTime = alertRecordRepository.getAverageResolveTime();
        statistics.put("avgResolveTime", avgResolveTime);
        
        // 解决率
        long resolvedCount = alertRecordRepository.countByStatus("RESOLVED");
        double resolutionRate = totalCount > 0 ? (double) resolvedCount / totalCount * 100 : 0;
        statistics.put("resolutionRate", resolutionRate);
        
        return statistics;
    }

    @Override
    public Map<String, Object> getRecordMetricStatistics(Long serverId, Long serviceId, LocalDateTime startTime, LocalDateTime endTime) {
        return alertRecordRepository.getMetricStatistics(serverId, serviceId, startTime, endTime);
    }

    @Override
    public List<Map<String, Object>> getRecordTimeTrend(Long serverId, Long serviceId, LocalDateTime startTime, LocalDateTime endTime, int interval) {
        return alertRecordRepository.getTimeTrend(serverId, serviceId, startTime, endTime, interval);
    }

    @Override
    public Map<String, Object> getRecordResolveTimeStatistics(Long serverId, Long serviceId, LocalDateTime startTime, LocalDateTime endTime) {
        return alertRecordRepository.getResolveTimeStatistics(serverId, serviceId, startTime, endTime);
    }

    @Override
    public List<Map<String, Object>> getFrequentAlertMetrics(Long serverId, Long serviceId, LocalDateTime startTime, LocalDateTime endTime, int threshold) {
        return alertRecordRepository.getFrequentAlertMetrics(serverId, serviceId, startTime, endTime, threshold);
    }

    @Override
    public Map<String, Object> getRecordSeverityDistribution(Long serverId, Long serviceId, LocalDateTime startTime, LocalDateTime endTime) {
        return alertRecordRepository.getSeverityDistributionStatistics(serverId, serviceId, startTime, endTime);
    }

    @Override
    public Map<String, Object> getRecordResolutionRateStatistics(Long serverId, Long serviceId, LocalDateTime startTime, LocalDateTime endTime) {
        return alertRecordRepository.getResolutionRateStatistics(serverId, serviceId, startTime, endTime);
    }

    @Override
    @Transactional
    @CacheEvict(value = {"alertRecords", "alertRecordStatistics"}, allEntries = true)
    public Map<String, Object> batchResolveRecords(List<Long> ids, String resolvedBy, String resolutionNote) {
        int successCount = 0;
        List<String> failedIds = new ArrayList<>();
        
        for (Long id : ids) {
            try {
                resolveRecord(id, resolvedBy, resolutionNote);
                successCount++;
            } catch (Exception e) {
                log.error("Failed to resolve alert record: {}", id, e);
                failedIds.add(id.toString());
            }
        }
        
        return Map.of(
                "totalCount", ids.size(),
                "successCount", successCount,
                "failedCount", ids.size() - successCount,
                "failedIds", failedIds
        );
    }

    @Override
    @Transactional
    @CacheEvict(value = {"alertRecords", "alertRecordStatistics"}, allEntries = true)
    public Map<String, Object> batchDeleteRecords(List<Long> ids) {
        int successCount = 0;
        List<String> failedIds = new ArrayList<>();
        
        for (Long id : ids) {
            try {
                deleteRecord(id);
                successCount++;
            } catch (Exception e) {
                log.error("Failed to delete alert record: {}", id, e);
                failedIds.add(id.toString());
            }
        }
        
        return Map.of(
                "totalCount", ids.size(),
                "successCount", successCount,
                "failedCount", ids.size() - successCount,
                "failedIds", failedIds
        );
    }

    @Override
    @Transactional
    @CacheEvict(value = {"alertRecords", "alertRecordStatistics"}, allEntries = true)
    public int cleanExpiredRecords(LocalDateTime beforeTime) {
        return alertRecordRepository.deleteByTriggerTimeBefore(beforeTime);
    }

    @Override
    public byte[] exportRecords(Long serverId, Long serviceId, LocalDateTime startTime, LocalDateTime endTime) {
        List<AlertRecord> records;
        if (serverId != null && serviceId != null && startTime != null && endTime != null) {
            records = alertRecordRepository.findByServerIdAndServiceIdAndTriggerTimeBetween(
                    serverId, serviceId, startTime, endTime);
        } else if (serverId != null && serviceId != null) {
            records = alertRecordRepository.findByServerIdAndServiceId(serverId, serviceId);
        } else if (serverId != null) {
            records = alertRecordRepository.findByServerId(serverId);
        } else if (serviceId != null) {
            records = alertRecordRepository.findByServiceId(serviceId);
        } else if (startTime != null && endTime != null) {
            records = alertRecordRepository.findByTriggerTimeBetween(startTime, endTime);
        } else {
            records = alertRecordRepository.findAll();
        }
        
        // 转换为CSV格式
        StringBuilder sb = new StringBuilder();
        sb.append("ID,RuleId,RuleName,MetricName,CurrentValue,Threshold,Operator,Severity,Status,");
        sb.append("ServerId,ServerName,ServiceId,ServiceName,AlertMessage,AdditionalInfo,");
        sb.append("NotificationStatus,TriggerTime,ResolveTime,ResolvedBy,ResolutionNote,CreateTime,UpdateTime\n");
        
        for (AlertRecord record : records) {
            sb.append(record.getId()).append(",")
              .append(record.getRuleId()).append(",")
              .append(record.getRuleName()).append(",")
              .append(record.getMetricName()).append(",")
              .append(record.getCurrentValue()).append(",")
              .append(record.getThreshold()).append(",")
              .append(record.getOperator()).append(",")
              .append(record.getSeverity()).append(",")
              .append(record.getStatus()).append(",")
              .append(record.getServerId()).append(",")
              .append(record.getServerName()).append(",")
              .append(record.getServiceId()).append(",")
              .append(record.getServiceName()).append(",")
              .append(record.getMessage()).append(",")
              .append(record.getAdditionalInfo()).append(",")
              .append(record.getNotificationStatus()).append(",")
              .append(record.getTriggerTime()).append(",")
              .append(record.getResolveTime()).append(",")
              .append(record.getResolvedBy()).append(",")
              .append(record.getResolutionNote()).append(",")
              .append(record.getCreateTime()).append(",")
              .append(record.getUpdateTime()).append("\n");
        }
        
        return sb.toString().getBytes();
    }

    /**
     * 转换为响应DTO
     */
    private AlertRecordResponse convertToResponse(AlertRecord record) {
        return AlertRecordResponse.builder()
                .id(record.getId())
                .ruleId(record.getRuleId())
                .ruleName(record.getRuleName())
                .metricName(record.getMetricName())
                .currentValue(record.getCurrentValue())
                .threshold(record.getThreshold())
                .operator(record.getOperator())
                .severity(record.getSeverity())
                .status(record.getStatus())
                .serverId(record.getServerId())
                .serverName(record.getServerName())
                .serviceId(record.getServiceId())
                .serviceName(record.getServiceName())
                .message(record.getMessage())
                .additionalInfo(record.getAdditionalInfo())
                .notificationStatus(record.getNotificationStatus())
                .triggerTime(record.getTriggerTime())
                .resolveTime(record.getResolveTime())
                .resolvedBy(record.getResolvedBy())
                .resolutionNote(record.getResolutionNote())
                .createTime(record.getCreateTime())
                .updateTime(record.getUpdateTime())
                .build();
    }
}