package com.opolis.service.impl;

import com.opolis.dto.request.MonitoringMetricCreateRequest;
import com.opolis.dto.response.MonitoringMetricListResponse;
import com.opolis.dto.response.MonitoringMetricResponse;
import com.opolis.entity.MonitoringMetric;
import com.opolis.repository.MonitoringMetricRepository;
import com.opolis.service.MonitoringMetricService;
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
 * 监控指标服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MonitoringMetricServiceImpl implements MonitoringMetricService {

    private final MonitoringMetricRepository monitoringMetricRepository;

    @Override
    @Transactional
    @CacheEvict(value = {"metrics", "metricStatistics"}, allEntries = true)
    public MonitoringMetricResponse createMetric(MonitoringMetricCreateRequest request) {
        MonitoringMetric metric = MonitoringMetric.builder()
                .name(request.getName())
                .type(request.getType())
                .value(request.getValue())
                .unit(request.getUnit())
                .serverId(request.getServerId())
                .serviceId(request.getServiceId())
                .tags(request.getTags())
                .description(request.getDescription())
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();
        
        MonitoringMetric savedMetric = monitoringMetricRepository.save(metric);
        log.info("Created monitoring metric: {}", savedMetric.getId());
        
        return convertToResponse(savedMetric);
    }

    @Override
    @Transactional
    @CacheEvict(value = {"metrics", "metricStatistics"}, allEntries = true)
    public MonitoringMetricResponse updateMetric(Long id, MonitoringMetricCreateRequest request) {
        MonitoringMetric metric = monitoringMetricRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Metric not found with id: " + id));
        
        metric.setName(request.getName());
        metric.setType(request.getType());
        metric.setValue(request.getValue());
        metric.setUnit(request.getUnit());
        metric.setServerId(request.getServerId());
        metric.setServiceId(request.getServiceId());
        metric.setTags(request.getTags());
        metric.setDescription(request.getDescription());
        metric.setUpdateTime(LocalDateTime.now());
        
        MonitoringMetric savedMetric = monitoringMetricRepository.save(metric);
        log.info("Updated monitoring metric: {}", savedMetric.getId());
        
        return convertToResponse(savedMetric);
    }

    @Override
    @Transactional
    @CacheEvict(value = {"metrics", "metricStatistics"}, allEntries = true)
    public void deleteMetric(Long id) {
        if (!monitoringMetricRepository.existsById(id)) {
            throw new RuntimeException("Metric not found with id: " + id);
        }
        monitoringMetricRepository.deleteById(id);
        log.info("Deleted monitoring metric: {}", id);
    }

    @Override
    @Cacheable(value = "metrics", key = "#id")
    public MonitoringMetricResponse getMetricById(Long id) {
        MonitoringMetric metric = monitoringMetricRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Metric not found with id: " + id));
        return convertToResponse(metric);
    }

    @Override
    public MonitoringMetricResponse getMetricByName(String name) {
        MonitoringMetric metric = monitoringMetricRepository.findByName(name)
                .orElseThrow(() -> new RuntimeException("Metric not found with name: " + name));
        return convertToResponse(metric);
    }

    @Override
    public MonitoringMetricListResponse getMetricsByPage(int page, int size, Long serverId, Long serviceId, 
                                                        String type, LocalDateTime startTime, LocalDateTime endTime) {
        Sort sort = Sort.by(Sort.Direction.DESC, "updateTime");
        Pageable pageable = PageRequest.of(page - 1, size, sort);
        
        Page<MonitoringMetric> metricPage;
        if (serverId != null && serviceId != null && type != null && startTime != null && endTime != null) {
            metricPage = monitoringMetricRepository.findByServerIdAndServiceIdAndTypeAndCreateTimeBetween(
                    serverId, serviceId, type, startTime, endTime, pageable);
        } else if (serverId != null && serviceId != null && type != null) {
            metricPage = monitoringMetricRepository.findByServerIdAndServiceIdAndType(serverId, serviceId, type, pageable);
        } else if (serverId != null && serviceId != null) {
            metricPage = monitoringMetricRepository.findByServerIdAndServiceId(serverId, serviceId, pageable);
        } else if (serverId != null) {
            metricPage = monitoringMetricRepository.findByServerId(serverId, pageable);
        } else if (serviceId != null) {
            metricPage = monitoringMetricRepository.findByServiceId(serviceId, pageable);
        } else if (type != null) {
            metricPage = monitoringMetricRepository.findByType(type, pageable);
        } else if (startTime != null && endTime != null) {
            metricPage = monitoringMetricRepository.findByCreateTimeBetween(startTime, endTime, pageable);
        } else {
            metricPage = monitoringMetricRepository.findAll(pageable);
        }
        
        List<MonitoringMetricResponse> metricResponses = metricPage.getContent().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        
        Map<String, Object> statistics = getMetricStatistics(serverId, serviceId, startTime, endTime);
        
        return MonitoringMetricListResponse.builder()
                .items(metricResponses)
                .pagination(Map.of(
                        "current", page,
                        "size", size,
                        "total", metricPage.getTotalElements(),
                        "pages", metricPage.getTotalPages()
                ))
                .statistics(statistics)
                .build();
    }

    @Override
    public List<MonitoringMetricResponse> getMetricsByServerId(Long serverId) {
        List<MonitoringMetric> metrics = monitoringMetricRepository.findByServerId(serverId);
        return metrics.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<MonitoringMetricResponse> getMetricsByServiceId(Long serviceId) {
        List<MonitoringMetric> metrics = monitoringMetricRepository.findByServiceId(serviceId);
        return metrics.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<MonitoringMetricResponse> getMetricsByType(String type) {
        List<MonitoringMetric> metrics = monitoringMetricRepository.findByType(type);
        return metrics.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<MonitoringMetricResponse> getMetricsByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        List<MonitoringMetric> metrics = monitoringMetricRepository.findByCreateTimeBetween(startTime, endTime);
        return metrics.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<MonitoringMetricResponse> getLatestMetricsByServer(Long serverId) {
        List<MonitoringMetric> metrics = monitoringMetricRepository.findLatestByServerId(serverId);
        return metrics.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<MonitoringMetricResponse> getLatestMetricsByService(Long serviceId) {
        List<MonitoringMetric> metrics = monitoringMetricRepository.findLatestByServiceId(serviceId);
        return metrics.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<MonitoringMetricResponse> getLatestMetricsByType(String type) {
        List<MonitoringMetric> metrics = monitoringMetricRepository.findLatestByType(type);
        return metrics.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Cacheable(value = "metricStatistics")
    public Map<String, Object> getMetricStatistics(Long serverId, Long serviceId, 
                                                  LocalDateTime startTime, LocalDateTime endTime) {
        Map<String, Object> statistics = new HashMap<>();
        
        // 总数统计
        long totalCount;
        if (serverId != null && serviceId != null && startTime != null && endTime != null) {
            totalCount = monitoringMetricRepository.countByServerIdAndServiceIdAndCreateTimeBetween(
                    serverId, serviceId, startTime, endTime);
        } else if (serverId != null && serviceId != null) {
            totalCount = monitoringMetricRepository.countByServerIdAndServiceId(serverId, serviceId);
        } else if (serverId != null) {
            totalCount = monitoringMetricRepository.countByServerId(serverId);
        } else if (serviceId != null) {
            totalCount = monitoringMetricRepository.countByServiceId(serviceId);
        } else if (startTime != null && endTime != null) {
            totalCount = monitoringMetricRepository.countByCreateTimeBetween(startTime, endTime);
        } else {
            totalCount = monitoringMetricRepository.count();
        }
        statistics.put("totalCount", totalCount);
        
        // 类型分布
        List<Map<String, Object>> typeDistribution = monitoringMetricRepository.getTypeDistribution();
        statistics.put("typeDistribution", typeDistribution);
        
        // 名称分布
        List<Map<String, Object>> nameDistribution = monitoringMetricRepository.getNameDistribution();
        statistics.put("nameDistribution", nameDistribution);
        
        // 服务器分布
        List<Map<String, Object>> serverDistribution = monitoringMetricRepository.getServerDistribution();
        statistics.put("serverDistribution", serverDistribution);
        
        // 服务分布
        List<Map<String, Object>> serviceDistribution = monitoringMetricRepository.getServiceDistribution();
        statistics.put("serviceDistribution", serviceDistribution);
        
        return statistics;
    }

    @Override
    public List<String> getMetricNames() {
        return monitoringMetricRepository.getMetricNames();
    }

    @Override
    public List<String> getMetricTypes() {
        return monitoringMetricRepository.getMetricTypes();
    }

    @Override
    public List<Map<String, Object>> getMetricAggregation(String metricName, String aggregationType,
                                                           LocalDateTime startTime, LocalDateTime endTime) {
        return monitoringMetricRepository.getMetricAggregation(metricName, aggregationType, startTime, endTime);
    }

    @Override
    public List<Map<String, Object>> getMetricTrend(String metricName, LocalDateTime startTime, LocalDateTime endTime, int interval) {
        return monitoringMetricRepository.getMetricTrend(metricName, startTime, endTime, interval);
    }

    @Override
    public List<Map<String, Object>> getMetricAnomalies(String metricName, LocalDateTime startTime, LocalDateTime endTime) {
        return monitoringMetricRepository.getMetricAnomalies(metricName, startTime, endTime);
    }

    @Override
    @Transactional
    @CacheEvict(value = {"metrics", "metricStatistics"}, allEntries = true)
    public List<MonitoringMetricResponse> batchCreateMetrics(List<MonitoringMetricCreateRequest> requests) {
        List<MonitoringMetric> metrics = requests.stream()
                .map(request -> MonitoringMetric.builder()
                        .name(request.getName())
                        .type(request.getType())
                        .value(request.getValue())
                        .unit(request.getUnit())
                        .serverId(request.getServerId())
                        .serviceId(request.getServiceId())
                        .tags(request.getTags())
                        .description(request.getDescription())
                        .createTime(LocalDateTime.now())
                        .updateTime(LocalDateTime.now())
                        .build())
                .collect(Collectors.toList());
        
        List<MonitoringMetric> savedMetrics = monitoringMetricRepository.saveAll(metrics);
        log.info("Batch created {} monitoring metrics", savedMetrics.size());
        
        return savedMetrics.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    @CacheEvict(value = {"metrics", "metricStatistics"}, allEntries = true)
    public int cleanExpiredMetrics(LocalDateTime beforeTime) {
        return monitoringMetricRepository.deleteByUpdateTimeBefore(beforeTime);
    }

    @Override
    public byte[] exportMetrics(Long serverId, Long serviceId, LocalDateTime startTime, LocalDateTime endTime) {
        // 实现导出逻辑，这里简化处理
        List<MonitoringMetric> metrics;
        if (serverId != null && serviceId != null && startTime != null && endTime != null) {
            metrics = monitoringMetricRepository.findByServerIdAndServiceIdAndCreateTimeBetween(
                    serverId, serviceId, startTime, endTime);
        } else if (serverId != null && serviceId != null) {
            metrics = monitoringMetricRepository.findByServerIdAndServiceId(serverId, serviceId);
        } else if (serverId != null) {
            metrics = monitoringMetricRepository.findByServerId(serverId);
        } else if (serviceId != null) {
            metrics = monitoringMetricRepository.findByServiceId(serviceId);
        } else if (startTime != null && endTime != null) {
            metrics = monitoringMetricRepository.findByCreateTimeBetween(startTime, endTime);
        } else {
            metrics = monitoringMetricRepository.findAll();
        }
        
        // 转换为CSV格式
        StringBuilder sb = new StringBuilder();
        sb.append("ID,Name,Type,Value,Unit,ServerId,ServiceId,Tags,Description,CreateTime,UpdateTime\n");
        
        for (MonitoringMetric metric : metrics) {
            sb.append(metric.getId()).append(",")
              .append(metric.getName()).append(",")
              .append(metric.getType()).append(",")
              .append(metric.getValue()).append(",")
              .append(metric.getUnit()).append(",")
              .append(metric.getServerId()).append(",")
              .append(metric.getServiceId()).append(",")
              .append(metric.getTags()).append(",")
              .append(metric.getDescription()).append(",")
              .append(metric.getCreateTime()).append(",")
              .append(metric.getUpdateTime()).append("\n");
        }
        
        return sb.toString().getBytes();
    }

    /**
     * 转换为响应DTO
     */
    private MonitoringMetricResponse convertToResponse(MonitoringMetric metric) {
        return MonitoringMetricResponse.builder()
                .id(metric.getId())
                .name(metric.getName())
                .type(metric.getType())
                .value(metric.getValue())
                .unit(metric.getUnit())
                .serverId(metric.getServerId())
                .serviceId(metric.getServiceId())
                .tags(metric.getTags())
                .description(metric.getDescription())
                .createTime(metric.getCreateTime())
                .updateTime(metric.getUpdateTime())
                .build();
    }
}