package com.opolis.controller;

import com.opolis.dto.request.AlertRuleRequest;
import com.opolis.dto.response.AlertRuleListResponse;
import com.opolis.dto.response.AlertRuleResponse;
import com.opolis.service.AlertRuleService;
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
 * 预警规则控制器
 */
@RestController
@RequestMapping("/api/v1/alert-rules")
@RequiredArgsConstructor
@Tag(name = "预警规则管理", description = "预警规则相关接口")
public class AlertRuleController {

    private final AlertRuleService alertRuleService;

    @PostMapping
    @Operation(summary = "创建预警规则", description = "创建新的预警规则")
    public ResponseEntity<AlertRuleResponse> createRule(@Valid @RequestBody AlertRuleRequest request) {
        AlertRuleResponse response = alertRuleService.createRule(
                request.getName(),
                request.getDescription(),
                request.getMetricName(),
                request.getCondition(),
                request.getThreshold(),
                request.getSeverity(),
                request.getServerId(),
                request.getServiceId(),
                request.getExecutionFrequency(),
                request.getNotificationConfig(),
                request.getIsEnabled(),
                request.getCreator()
        );
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新预警规则", description = "更新指定ID的预警规则")
    public ResponseEntity<AlertRuleResponse> updateRule(
            @Parameter(description = "规则ID") @PathVariable Long id,
            @Valid @RequestBody AlertRuleRequest request) {
        AlertRuleResponse response = alertRuleService.updateRule(
                id,
                request.getName(),
                request.getDescription(),
                request.getMetricName(),
                request.getCondition(),
                request.getThreshold(),
                request.getSeverity(),
                request.getServerId(),
                request.getServiceId(),
                request.getExecutionFrequency(),
                request.getNotificationConfig(),
                request.getIsEnabled()
        );
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除预警规则", description = "删除指定ID的预警规则")
    public ResponseEntity<Void> deleteRule(@Parameter(description = "规则ID") @PathVariable Long id) {
        alertRuleService.deleteRule(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取预警规则详情", description = "根据ID获取预警规则详情")
    public ResponseEntity<AlertRuleResponse> getRuleById(@Parameter(description = "规则ID") @PathVariable Long id) {
        AlertRuleResponse response = alertRuleService.getRuleById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/name/{name}")
    @Operation(summary = "根据名称获取预警规则", description = "根据名称获取预警规则")
    public ResponseEntity<AlertRuleResponse> getRuleByName(@Parameter(description = "规则名称") @PathVariable String name) {
        AlertRuleResponse response = alertRuleService.getRuleByName(name);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/page")
    @Operation(summary = "分页获取预警规则", description = "分页获取预警规则列表")
    public ResponseEntity<AlertRuleListResponse> getRulesByPage(
            @Parameter(description = "页码，从1开始") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "规则名称") @RequestParam(required = false) String name,
            @Parameter(description = "服务器ID") @RequestParam(required = false) String serverId,
            @Parameter(description = "服务ID") @RequestParam(required = false) String serviceId,
            @Parameter(description = "规则状态") @RequestParam(required = false) String status,
            @Parameter(description = "严重级别") @RequestParam(required = false) String severity,
            @Parameter(description = "指标名称") @RequestParam(required = false) String metricName) {
        
        Sort sort = Sort.by(Sort.Direction.DESC, "updateTime");
        Pageable pageable = PageRequest.of(page - 1, size, sort);
        
        AlertRuleListResponse response = alertRuleService.getRulesByPage(
                page, size, name, serverId, serviceId, status, severity, metricName);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/server/{serverId}")
    @Operation(summary = "根据服务器ID获取预警规则", description = "根据服务器ID获取预警规则列表")
    public ResponseEntity<List<AlertRuleResponse>> getRulesByServerId(
            @Parameter(description = "服务器ID") @PathVariable String serverId) {
        List<AlertRuleResponse> response = alertRuleService.getRulesByServerId(serverId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/service/{serviceId}")
    @Operation(summary = "根据服务ID获取预警规则", description = "根据服务ID获取预警规则列表")
    public ResponseEntity<List<AlertRuleResponse>> getRulesByServiceId(
            @Parameter(description = "服务ID") @PathVariable String serviceId) {
        List<AlertRuleResponse> response = alertRuleService.getRulesByServiceId(serviceId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "根据状态获取预警规则", description = "根据状态获取预警规则列表")
    public ResponseEntity<List<AlertRuleResponse>> getRulesByStatus(
            @Parameter(description = "规则状态") @PathVariable String status) {
        List<AlertRuleResponse> response = alertRuleService.getRulesByStatus(status);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/severity/{severity}")
    @Operation(summary = "根据严重级别获取预警规则", description = "根据严重级别获取预警规则列表")
    public ResponseEntity<List<AlertRuleResponse>> getRulesBySeverity(
            @Parameter(description = "严重级别") @PathVariable String severity) {
        List<AlertRuleResponse> response = alertRuleService.getRulesBySeverity(severity);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/metric/{metricName}")
    @Operation(summary = "根据指标名称获取预警规则", description = "根据指标名称获取预警规则列表")
    public ResponseEntity<List<AlertRuleResponse>> getRulesByMetricName(
            @Parameter(description = "指标名称") @PathVariable String metricName) {
        List<AlertRuleResponse> response = alertRuleService.getRulesByMetricName(metricName);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/enable")
    @Operation(summary = "启用预警规则", description = "启用指定ID的预警规则")
    public ResponseEntity<Void> enableRule(@Parameter(description = "规则ID") @PathVariable Long id) {
        alertRuleService.enableRule(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/disable")
    @Operation(summary = "禁用预警规则", description = "禁用指定ID的预警规则")
    public ResponseEntity<Void> disableRule(@Parameter(description = "规则ID") @PathVariable Long id) {
        alertRuleService.disableRule(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/statistics")
    @Operation(summary = "获取预警规则统计信息", description = "获取预警规则的统计信息")
    public ResponseEntity<Map<String, Object>> getRuleStatistics() {
        Map<String, Object> response = alertRuleService.getRuleStatistics();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/metric-statistics")
    @Operation(summary = "获取预警规则指标统计", description = "获取预警规则的指标统计信息")
    public ResponseEntity<Map<String, Object>> getRuleMetricStatistics() {
        Map<String, Object> response = alertRuleService.getRuleMetricStatistics();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/execution-frequency-statistics")
    @Operation(summary = "获取预警规则执行频率统计", description = "获取预警规则的执行频率统计信息")
    public ResponseEntity<Map<String, Object>> getRuleExecutionFrequencyStatistics() {
        Map<String, Object> response = alertRuleService.getRuleExecutionFrequencyStatistics();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/severity-distribution")
    @Operation(summary = "获取预警规则严重级别分布", description = "获取预警规则的严重级别分布信息")
    public ResponseEntity<Map<String, Object>> getRuleSeverityDistribution() {
        Map<String, Object> response = alertRuleService.getRuleSeverityDistribution();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/notification-config-statistics")
    @Operation(summary = "获取预警规则通知配置统计", description = "获取预警规则的通知配置统计信息")
    public ResponseEntity<Map<String, Object>> getRuleNotificationConfigStatistics() {
        Map<String, Object> response = alertRuleService.getRuleNotificationConfigStatistics();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/check-name-unique")
    @Operation(summary = "检查规则名称唯一性", description = "检查规则名称是否唯一")
    public ResponseEntity<Boolean> checkRuleNameUnique(
            @Parameter(description = "规则名称") @RequestParam String name,
            @Parameter(description = "规则ID，更新时传入") @RequestParam(required = false) Long id) {
        boolean isUnique = alertRuleService.checkRuleNameUnique(name, id);
        return ResponseEntity.ok(isUnique);
    }

    @GetMapping("/{id}/similar-rules")
    @Operation(summary = "获取相似预警规则", description = "获取与指定规则相似的预警规则")
    public ResponseEntity<List<AlertRuleResponse>> getSimilarRules(@Parameter(description = "规则ID") @PathVariable Long id) {
        List<AlertRuleResponse> response = alertRuleService.getSimilarRules(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/recent-rules")
    @Operation(summary = "获取最近创建的预警规则", description = "获取最近创建的预警规则列表")
    public ResponseEntity<List<AlertRuleResponse>> getRecentRules(
            @Parameter(description = "限制数量") @RequestParam(defaultValue = "10") int limit) {
        List<AlertRuleResponse> response = alertRuleService.getRecentRules(limit);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/batch")
    @Operation(summary = "批量创建预警规则", description = "批量创建预警规则")
    public ResponseEntity<Map<String, Object>> batchCreateRules(
            @Valid @RequestBody List<AlertRuleRequest> requests) {
        Map<String, Object> response = alertRuleService.batchCreateRules(requests);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/test")
    @Operation(summary = "测试预警规则", description = "测试指定ID的预警规则")
    public ResponseEntity<Map<String, Object>> testRule(@Parameter(description = "规则ID") @PathVariable Long id) {
        Map<String, Object> response = alertRuleService.testRule(id);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/copy")
    @Operation(summary = "复制预警规则", description = "复制指定ID的预警规则")
    public ResponseEntity<AlertRuleResponse> copyRule(
            @Parameter(description = "规则ID") @PathVariable Long id,
            @Parameter(description = "新规则名称") @RequestParam String newName,
            @Parameter(description = "创建者") @RequestParam String creator) {
        AlertRuleResponse response = alertRuleService.copyRule(id, newName, creator);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/export")
    @Operation(summary = "导出预警规则", description = "导出预警规则为JSON格式")
    public ResponseEntity<String> exportRules(
            @Parameter(description = "开始时间") @RequestParam(required = false) LocalDateTime startTime,
            @Parameter(description = "结束时间") @RequestParam(required = false) LocalDateTime endTime) {
        String response = alertRuleService.exportRules(startTime, endTime);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/import")
    @Operation(summary = "导入预警规则", description = "从JSON格式导入预警规则")
    public ResponseEntity<Map<String, Object>> importRules(
            @Parameter(description = "JSON格式的预警规则数据") @RequestParam String data,
            @Parameter(description = "创建者") @RequestParam String creator) {
        Map<String, Object> response = alertRuleService.importRules(data, creator);
        return ResponseEntity.ok(response);
    }
}