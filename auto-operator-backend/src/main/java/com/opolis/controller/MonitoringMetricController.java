package com.opolis.controller;

import com.opolis.dto.request.MonitoringMetricRequest;
import com.opolis.dto.response.MonitoringMetricListResponse;
import com.opolis.dto.response.MonitoringMetricResponse;
import com.opolis.service.MonitoringMetricService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 监控指标控制器
 */
@RestController
@RequestMapping("/api/v1/monitoring-metrics")
@RequiredArgsConstructor
@Tag(name = "监控指标管理", description = "监控指标相关接口")
public class MonitoringMetricController {

    private final MonitoringMetricService monitoringMetricService;

    @PostMapping
    @Operation(summary = "创建监控指标", description = "创建新的监控指标")
    public ResponseEntity<MonitoringMetricResponse> createMetric(@Valid @RequestBody MonitoringMetricRequest request) {
        MonitoringMetricResponse response = monitoringMetricService.createMetric(
                request.getName(),
                request.getType(),
                request.getValue(),
                request.getServerId(),
                request.getServiceId(),
                request.getUnit(),
                request.getTags(),
                request.getDescription()
        );
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新监控指标", description = "更新指定ID的监控指标")
    public ResponseEntity<MonitoringMetricResponse> updateMetric(
            @Parameter(description = "指标ID") @PathVariable Long id,
            @Valid @RequestBody MonitoringMetricRequest request) {
        MonitoringMetricResponse response = monitoringMetricService.updateMetric(
                id,
                request.getName(),
                request.getType(),
                request.getValue(),
                request.getServerId(),
                request.getServiceId(),
                request.getUnit(),
                request.getTags(),
                request.getDescription()
        );
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除监控指标", description = "删除指定ID的监控指标")
    public ResponseEntity<Void> deleteMetric(@Parameter(description = "指标ID") @PathVariable Long id) {
        monitoringMetricService.deleteMetric(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取监控指标详情", description = "根据ID获取监控指标详情")
    public ResponseEntity<MonitoringMetricResponse> getMetricById(@Parameter(description = "指标ID") @PathVariable Long id) {
        MonitoringMetricResponse response = monitoringMetricService.getMetricById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/name/{name}")
    @Operation(summary = "根据名称获取监控指标", description = "根据名称获取监控指标列表")
    public ResponseEntity<List<MonitoringMetricResponse>> getMetricsByName(
            @Parameter(description = "指标名称") @PathVariable String name) {
        List<MonitoringMetricResponse> response = monitoringMetricService.getMetricsByName(name);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/page")
    @Operation(summary = "分页获取监控指标", description = "分页获取监控指标列表")
    public ResponseEntity<MonitoringMetricListResponse> getMetricsByPage(
            @Parameter(description = "页码，从1开始") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "指标名称") @RequestParam(required = false) String name,
            @Parameter(description = "服务器ID") @RequestParam(required = false) String serverId,
            @Parameter(description = "服务ID") @RequestParam(required = false) String serviceId,
            @Parameter(description = "指标类型") @RequestParam(required = false) String type,
            @Parameter(description = "开始时间") @RequestParam(required = false) LocalDateTime startTime,
            @Parameter(description = "结束时间") @RequestParam(required = false) LocalDateTime endTime) {
        
        Sort sort = Sort.by(Sort.Direction.DESC, "timestamp");
        Pageable pageable = PageRequest.of(page - 1, size, sort);
        
        MonitoringMetricListResponse response = monitoringMetricService.getMetricsByPage(
                page, size, name, serverId, serviceId, type, startTime, endTime);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/server/{serverId}")
    @Operation(summary = "根据服务器ID获取监控指标", description = "根据服务器ID获取监控指标列表")
    public ResponseEntity<List<MonitoringMetricResponse>> getMetricsByServerId(
            @Parameter(description = "服务器ID") @PathVariable String serverId) {
        List<MonitoringMetricResponse> response = monitoringMetricService.getMetricsByServerId(serverId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/service/{serviceId}")
    @Operation(summary = "根据服务ID获取监控指标", description = "根据服务ID获取监控指标列表")
    public ResponseEntity<List<MonitoringMetricResponse>> getMetricsByServiceId(
            @Parameter(description = "服务ID") @PathVariable String serviceId) {
        List<MonitoringMetricResponse> response = monitoringMetricService.getMetricsByServiceId(serviceId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/type/{type}")
    @Operation(summary = "根据类型获取监控指标", description = "根据类型获取监控指标列表")
    public ResponseEntity<List<MonitoringMetricResponse>> getMetricsByType(
            @Parameter(description = "指标类型") @PathVariable String type) {
        List<MonitoringMetricResponse> response = monitoringMetricService.getMetricsByType(type);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/time-range")
    @Operation(summary = "根据时间范围获取监控指标", description = "根据时间范围获取监控指标列表")
    public ResponseEntity<List<MonitoringMetricResponse>> getMetricsByTimeRange(
            @Parameter(description = "开始时间") @RequestParam LocalDateTime startTime,
            @Parameter(description = "结束时间") @RequestParam LocalDateTime endTime) {
        List<MonitoringMetricResponse> response = monitoringMetricService.getMetricsByTimeRange(startTime, endTime);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/latest")
    @Operation(summary = "获取最新监控指标", description = "获取所有最新监控指标")
    public ResponseEntity<List<MonitoringMetricResponse>> getLatestMetrics() {
        List<MonitoringMetricResponse> response = monitoringMetricService.getLatestMetrics();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/latest/name/{name}")
    @Operation(summary = "根据名称获取最新监控指标", description = "根据名称获取最新监控指标")
    public ResponseEntity<MonitoringMetricResponse> getLatestMetricByName(
            @Parameter(description = "指标名称") @PathVariable String name) {
        MonitoringMetricResponse response = monitoringMetricService.getLatestMetricByName(name);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/statistics")
    @Operation(summary = "获取监控指标统计信息", description = "获取监控指标的统计信息")
    public ResponseEntity<Map<String, Object>> getMetricStatistics() {
        Map<String, Object> response = monitoringMetricService.getMetricStatistics();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/names")
    @Operation(summary = "获取监控指标名称列表", description = "获取所有监控指标名称列表")
    public ResponseEntity<List<String>> getMetricNames() {
        List<String> response = monitoringMetricService.getMetricNames();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/types")
    @Operation(summary = "获取监控指标类型列表", description = "获取所有监控指标类型列表")
    public ResponseEntity<List<String>> getMetricTypes() {
        List<String> response = monitoringMetricService.getMetricTypes();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/aggregated")
    @Operation(summary = "获取监控指标聚合数据", description = "获取指定指标的聚合数据")
    public ResponseEntity<Map<String, Object>> getAggregatedMetricData(
            @Parameter(description = "指标名称") @RequestParam String name,
            @Parameter(description = "开始时间") @RequestParam LocalDateTime startTime,
            @Parameter(description = "结束时间") @RequestParam LocalDateTime endTime) {
        Map<String, Object> response = monitoringMetricService.getAggregatedMetricData(name, startTime, endTime);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/trend")
    @Operation(summary = "获取监控指标趋势数据", description = "获取指定指标的趋势数据")
    public ResponseEntity<List<Map<String, Object>>> getMetricTrendData(
            @Parameter(description = "指标名称") @RequestParam String name,
            @Parameter(description = "开始时间") @RequestParam LocalDateTime startTime,
            @Parameter(description = "结束时间") @RequestParam LocalDateTime endTime) {
        List<Map<String, Object>> response = monitoringMetricService.getMetricTrendData(name, startTime, endTime);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/anomalies")
    @Operation(summary = "获取监控指标异常值", description = "获取指定指标的异常值")
    public ResponseEntity<List<MonitoringMetricResponse>> getMetricAnomalies(
            @Parameter(description = "指标名称") @RequestParam String name,
            @Parameter(description = "开始时间") @RequestParam LocalDateTime startTime,
            @Parameter(description = "结束时间") @RequestParam LocalDateTime endTime) {
        List<MonitoringMetricResponse> response = monitoringMetricService.getMetricAnomalies(name, startTime, endTime);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/batch")
    @Operation(summary = "批量创建监控指标", description = "批量创建监控指标")
    public ResponseEntity<Map<String, Object>> batchCreateMetrics(
            @Valid @RequestBody List<MonitoringMetricRequest> requests) {
        Map<String, Object> response = monitoringMetricService.batchCreateMetrics(requests);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/cleanup")
    @Operation(summary = "清理过期监控指标", description = "清理指定时间之前的监控指标")
    public ResponseEntity<Map<String, Object>> cleanupExpiredMetrics(
            @Parameter(description = "过期时间点") @RequestParam LocalDateTime expireTime) {
        Map<String, Object> response = monitoringMetricService.cleanupExpiredMetrics(expireTime);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/export")
    @Operation(summary = "导出监控指标数据", description = "导出监控指标数据为JSON格式")
    public ResponseEntity<String> exportMetrics(
            @Parameter(description = "开始时间") @RequestParam(required = false) LocalDateTime startTime,
            @Parameter(description = "结束时间") @RequestParam(required = false) LocalDateTime endTime) {
        String response = monitoringMetricService.exportMetrics(startTime, endTime);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/import")
    @Operation(summary = "导入监控指标数据", description = "从JSON格式导入监控指标数据")
    public ResponseEntity<Map<String, Object>> importMetrics(
            @Parameter(description = "JSON格式的监控指标数据") @RequestParam String data) {
        Map<String, Object> response = monitoringMetricService.importMetrics(data);
        return ResponseEntity.ok(response);
    }
}