package com.opolis.controller;

import com.opolis.dto.request.AlertRecordRequest;
import com.opolis.dto.response.AlertRecordListResponse;
import com.opolis.dto.response.AlertRecordResponse;
import com.opolis.service.AlertRecordService;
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
 * 预警记录控制器
 */
@RestController
@RequestMapping("/api/v1/alert-records")
@RequiredArgsConstructor
@Tag(name = "预警记录管理", description = "预警记录相关接口")
public class AlertRecordController {

    private final AlertRecordService alertRecordService;

    @PostMapping
    @Operation(summary = "创建预警记录", description = "创建新的预警记录")
    public ResponseEntity<AlertRecordResponse> createRecord(@Valid @RequestBody AlertRecordRequest request) {
        AlertRecordResponse response = alertRecordService.createRecord(
                request.getRuleId(),
                request.getServerId(),
                request.getServiceId(),
                request.getMetricName(),
                request.getCurrentValue(),
                request.getThreshold(),
                request.getSeverity(),
                request.getMessage(),
                request.getDetails(),
                request.getNotificationSent(),
                request.getCreator()
        );
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新预警记录", description = "更新指定ID的预警记录")
    public ResponseEntity<AlertRecordResponse> updateRecord(
            @Parameter(description = "记录ID") @PathVariable Long id,
            @Valid @RequestBody AlertRecordRequest request) {
        AlertRecordResponse response = alertRecordService.updateRecord(
                id,
                request.getRuleId(),
                request.getServerId(),
                request.getServiceId(),
                request.getMetricName(),
                request.getCurrentValue(),
                request.getThreshold(),
                request.getSeverity(),
                request.getMessage(),
                request.getDetails(),
                request.getNotificationSent()
        );
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除预警记录", description = "删除指定ID的预警记录")
    public ResponseEntity<Void> deleteRecord(@Parameter(description = "记录ID") @PathVariable Long id) {
        alertRecordService.deleteRecord(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取预警记录详情", description = "根据ID获取预警记录详情")
    public ResponseEntity<AlertRecordResponse> getRecordById(@Parameter(description = "记录ID") @PathVariable Long id) {
        AlertRecordResponse response = alertRecordService.getRecordById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/page")
    @Operation(summary = "分页获取预警记录", description = "分页获取预警记录列表")
    public ResponseEntity<AlertRecordListResponse> getRecordsByPage(
            @Parameter(description = "页码，从1开始") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "规则ID") @RequestParam(required = false) Long ruleId,
            @Parameter(description = "服务器ID") @RequestParam(required = false) String serverId,
            @Parameter(description = "服务ID") @RequestParam(required = false) String serviceId,
            @Parameter(description = "记录状态") @RequestParam(required = false) String status,
            @Parameter(description = "严重级别") @RequestParam(required = false) String severity,
            @Parameter(description = "开始时间") @RequestParam(required = false) LocalDateTime startTime,
            @Parameter(description = "结束时间") @RequestParam(required = false) LocalDateTime endTime) {
        
        Sort sort = Sort.by(Sort.Direction.DESC, "createTime");
        Pageable pageable = PageRequest.of(page - 1, size, sort);
        
        AlertRecordListResponse response = alertRecordService.getRecordsByPage(
                page, size, ruleId, serverId, serviceId, status, severity, startTime, endTime);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/rule/{ruleId}")
    @Operation(summary = "根据规则ID获取预警记录", description = "根据规则ID获取预警记录列表")
    public ResponseEntity<List<AlertRecordResponse>> getRecordsByRuleId(
            @Parameter(description = "规则ID") @PathVariable Long ruleId) {
        List<AlertRecordResponse> response = alertRecordService.getRecordsByRuleId(ruleId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/server/{serverId}")
    @Operation(summary = "根据服务器ID获取预警记录", description = "根据服务器ID获取预警记录列表")
    public ResponseEntity<List<AlertRecordResponse>> getRecordsByServerId(
            @Parameter(description = "服务器ID") @PathVariable String serverId) {
        List<AlertRecordResponse> response = alertRecordService.getRecordsByServerId(serverId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/service/{serviceId}")
    @Operation(summary = "根据服务ID获取预警记录", description = "根据服务ID获取预警记录列表")
    public ResponseEntity<List<AlertRecordResponse>> getRecordsByServiceId(
            @Parameter(description = "服务ID") @PathVariable String serviceId) {
        List<AlertRecordResponse> response = alertRecordService.getRecordsByServiceId(serviceId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "根据状态获取预警记录", description = "根据状态获取预警记录列表")
    public ResponseEntity<List<AlertRecordResponse>> getRecordsByStatus(
            @Parameter(description = "记录状态") @PathVariable String status) {
        List<AlertRecordResponse> response = alertRecordService.getRecordsByStatus(status);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/severity/{severity}")
    @Operation(summary = "根据严重级别获取预警记录", description = "根据严重级别获取预警记录列表")
    public ResponseEntity<List<AlertRecordResponse>> getRecordsBySeverity(
            @Parameter(description = "严重级别") @PathVariable String severity) {
        List<AlertRecordResponse> response = alertRecordService.getRecordsBySeverity(severity);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/time-range")
    @Operation(summary = "根据时间范围获取预警记录", description = "根据时间范围获取预警记录列表")
    public ResponseEntity<List<AlertRecordResponse>> getRecordsByTimeRange(
            @Parameter(description = "开始时间") @RequestParam LocalDateTime startTime,
            @Parameter(description = "结束时间") @RequestParam LocalDateTime endTime) {
        List<AlertRecordResponse> response = alertRecordService.getRecordsByTimeRange(startTime, endTime);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/resolve")
    @Operation(summary = "解决预警记录", description = "解决指定ID的预警记录")
    public ResponseEntity<Void> resolveRecord(
            @Parameter(description = "记录ID") @PathVariable Long id,
            @Parameter(description = "解决人") @RequestParam String resolver,
            @Parameter(description = "解决备注") @RequestParam(required = false) String resolutionNote) {
        alertRecordService.resolveRecord(id, resolver, resolutionNote);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/suppress")
    @Operation(summary = "抑制预警记录", description = "抑制指定ID的预警记录")
    public ResponseEntity<Void> suppressRecord(
            @Parameter(description = "记录ID") @PathVariable Long id,
            @Parameter(description = "抑制人") @RequestParam String suppressor,
            @Parameter(description = "抑制备注") @RequestParam(required = false) String suppressNote,
            @Parameter(description = "抑制时长(分钟)") @RequestParam(required = false) Integer suppressDuration) {
        alertRecordService.suppressRecord(id, suppressor, suppressNote, suppressDuration);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/statistics")
    @Operation(summary = "获取预警记录统计信息", description = "获取预警记录的统计信息")
    public ResponseEntity<Map<String, Object>> getRecordStatistics() {
        Map<String, Object> response = alertRecordService.getRecordStatistics();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/metric-statistics")
    @Operation(summary = "获取预警记录指标统计", description = "获取预警记录的指标统计信息")
    public ResponseEntity<Map<String, Object>> getRecordMetricStatistics() {
        Map<String, Object> response = alertRecordService.getRecordMetricStatistics();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/time-trend")
    @Operation(summary = "获取预警记录时间趋势", description = "获取预警记录的时间趋势信息")
    public ResponseEntity<Map<String, Object>> getRecordTimeTrend(
            @Parameter(description = "开始时间") @RequestParam(required = false) LocalDateTime startTime,
            @Parameter(description = "结束时间") @RequestParam(required = false) LocalDateTime endTime,
            @Parameter(description = "时间间隔(小时)") @RequestParam(defaultValue = "1") int interval) {
        Map<String, Object> response = alertRecordService.getRecordTimeTrend(startTime, endTime, interval);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/resolution-time")
    @Operation(summary = "获取预警记录解决时间", description = "获取预警记录的解决时间统计")
    public ResponseEntity<Map<String, Object>> getRecordResolutionTime() {
        Map<String, Object> response = alertRecordService.getRecordResolutionTime();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/severity-distribution")
    @Operation(summary = "获取预警记录严重级别分布", description = "获取预警记录的严重级别分布信息")
    public ResponseEntity<Map<String, Object>> getRecordSeverityDistribution() {
        Map<String, Object> response = alertRecordService.getRecordSeverityDistribution();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/resolution-rate")
    @Operation(summary = "获取预警记录解决率", description = "获取预警记录的解决率信息")
    public ResponseEntity<Map<String, Object>> getRecordResolutionRate() {
        Map<String, Object> response = alertRecordService.getRecordResolutionRate();
        return ResponseEntity.ok(response);
    }

    @PostMapping("/batch-resolve")
    @Operation(summary = "批量解决预警记录", description = "批量解决指定的预警记录")
    public ResponseEntity<Map<String, Object>> batchResolveRecords(
            @Parameter(description = "记录ID列表") @RequestParam List<Long> ids,
            @Parameter(description = "解决人") @RequestParam String resolver,
            @Parameter(description = "解决备注") @RequestParam(required = false) String resolutionNote) {
        Map<String, Object> response = alertRecordService.batchResolveRecords(ids, resolver, resolutionNote);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/batch-delete")
    @Operation(summary = "批量删除预警记录", description = "批量删除指定的预警记录")
    public ResponseEntity<Map<String, Object>> batchDeleteRecords(
            @Parameter(description = "记录ID列表") @RequestParam List<Long> ids) {
        Map<String, Object> response = alertRecordService.batchDeleteRecords(ids);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/cleanup-expired")
    @Operation(summary = "清理过期预警记录", description = "清理过期的预警记录")
    public ResponseEntity<Map<String, Object>> cleanupExpiredRecords(
            @Parameter(description = "保留天数") @RequestParam(defaultValue = "30") int retentionDays) {
        Map<String, Object> response = alertRecordService.cleanupExpiredRecords(retentionDays);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/export")
    @Operation(summary = "导出预警记录", description = "导出预警记录为JSON格式")
    public ResponseEntity<String> exportRecords(
            @Parameter(description = "开始时间") @RequestParam(required = false) LocalDateTime startTime,
            @Parameter(description = "结束时间") @RequestParam(required = false) LocalDateTime endTime,
            @Parameter(description = "状态") @RequestParam(required = false) String status,
            @Parameter(description = "严重级别") @RequestParam(required = false) String severity) {
        String response = alertRecordService.exportRecords(startTime, endTime, status, severity);
        return ResponseEntity.ok(response);
    }
}