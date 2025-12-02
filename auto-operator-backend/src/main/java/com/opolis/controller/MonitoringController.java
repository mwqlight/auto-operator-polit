package com.opolis.controller;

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
import com.opolis.service.MonitoringService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

/**
 * 监控控制器
 */
@RestController
@RequestMapping("/api/v1/monitoring")
@RequiredArgsConstructor
@Tag(name = "监控管理", description = "监控指标、预警规则、预警记录和监控仪表板管理")
public class MonitoringController {

    private final MonitoringService monitoringService;

    // ========== 监控指标管理 ==========

    @PostMapping("/metrics")
    @Operation(summary = "创建监控指标", description = "创建新的监控指标")
    public ResponseEntity<MonitoringMetricResponse> createMetric(@Valid @RequestBody MonitoringMetricRequest request) {
        MonitoringMetricResponse response = monitoringService.createMetric(request);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/metrics/{id}")
    @Operation(summary = "更新监控指标", description = "更新指定的监控指标")
    public ResponseEntity<MonitoringMetricResponse> updateMetric(
            @Parameter(description = "指标ID") @PathVariable Long id,
            @Valid @RequestBody MonitoringMetricRequest request) {
        MonitoringMetricResponse response = monitoringService.updateMetric(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/metrics/{id}")
    @Operation(summary = "删除监控指标", description = "删除指定的监控指标")
    public ResponseEntity<Void> deleteMetric(@Parameter(description = "指标ID") @PathVariable Long id) {
        monitoringService.deleteMetric(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/metrics/{id}")
    @Operation(summary = "获取监控指标详情", description = "获取指定监控指标的详细信息")
    public ResponseEntity<MonitoringMetricResponse> getMetric(@Parameter(description = "指标ID") @PathVariable Long id) {
        MonitoringMetricResponse response = monitoringService.getMetric(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/metrics")
    @Operation(summary = "分页查询监控指标", description = "分页查询监控指标列表")
    public ResponseEntity<MonitoringMetricListResponse> listMetrics(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "关键词") @RequestParam(required = false) String keyword) {
        MonitoringMetricListResponse response = monitoringService.listMetrics(page, size, keyword);
        return ResponseEntity.ok(response);
    }

    // ========== 预警规则管理 ==========

    @PostMapping("/alert-rules")
    @Operation(summary = "创建预警规则", description = "创建新的预警规则")
    public ResponseEntity<AlertRuleResponse> createAlertRule(@Valid @RequestBody AlertRuleRequest request) {
        AlertRuleResponse response = monitoringService.createAlertRule(request);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/alert-rules/{id}")
    @Operation(summary = "更新预警规则", description = "更新指定的预警规则")
    public ResponseEntity<AlertRuleResponse> updateAlertRule(
            @Parameter(description = "规则ID") @PathVariable Long id,
            @Valid @RequestBody AlertRuleRequest request) {
        AlertRuleResponse response = monitoringService.updateAlertRule(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/alert-rules/{id}")
    @Operation(summary = "删除预警规则", description = "删除指定的预警规则")
    public ResponseEntity<Void> deleteAlertRule(@Parameter(description = "规则ID") @PathVariable Long id) {
        monitoringService.deleteAlertRule(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/alert-rules/{id}")
    @Operation(summary = "获取预警规则详情", description = "获取指定预警规则的详细信息")
    public ResponseEntity<AlertRuleResponse> getAlertRule(@Parameter(description = "规则ID") @PathVariable Long id) {
        AlertRuleResponse response = monitoringService.getAlertRule(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/alert-rules")
    @Operation(summary = "分页查询预警规则", description = "分页查询预警规则列表")
    public ResponseEntity<AlertRuleListResponse> listAlertRules(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "关键词") @RequestParam(required = false) String keyword) {
        AlertRuleListResponse response = monitoringService.listAlertRules(page, size, keyword);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/alert-rules/{id}/toggle")
    @Operation(summary = "启用/禁用预警规则", description = "启用或禁用指定的预警规则")
    public ResponseEntity<Void> toggleAlertRule(
            @Parameter(description = "规则ID") @PathVariable Long id,
            @Parameter(description = "是否启用") @RequestParam boolean enabled) {
        monitoringService.toggleAlertRule(id, enabled);
        return ResponseEntity.ok().build();
    }

    // ========== 预警记录管理 ==========

    @PostMapping("/alert-records")
    @Operation(summary = "创建预警记录", description = "创建新的预警记录")
    public ResponseEntity<AlertRecordResponse> createAlertRecord(@Valid @RequestBody AlertRecordRequest request) {
        AlertRecordResponse response = monitoringService.createAlertRecord(request);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/alert-records/{id}")
    @Operation(summary = "更新预警记录", description = "更新指定的预警记录")
    public ResponseEntity<AlertRecordResponse> updateAlertRecord(
            @Parameter(description = "记录ID") @PathVariable Long id,
            @Valid @RequestBody AlertRecordRequest request) {
        AlertRecordResponse response = monitoringService.updateAlertRecord(id, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/alert-records/{id}")
    @Operation(summary = "获取预警记录详情", description = "获取指定预警记录的详细信息")
    public ResponseEntity<AlertRecordResponse> getAlertRecord(@Parameter(description = "记录ID") @PathVariable Long id) {
        AlertRecordResponse response = monitoringService.getAlertRecord(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/alert-records")
    @Operation(summary = "分页查询预警记录", description = "分页查询预警记录列表")
    public ResponseEntity<AlertRecordListResponse> listAlertRecords(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "状态") @RequestParam(required = false) String status,
            @Parameter(description = "规则ID") @RequestParam(required = false) Long ruleId,
            @Parameter(description = "服务器ID") @RequestParam(required = false) Long serverId,
            @Parameter(description = "服务ID") @RequestParam(required = false) Long serviceId) {
        AlertRecordListResponse response = monitoringService.listAlertRecords(page, size, status, ruleId, serverId, serviceId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/alert-records/{id}/resolve")
    @Operation(summary = "解决预警记录", description = "标记指定的预警记录为已解决")
    public ResponseEntity<Void> resolveAlertRecord(
            @Parameter(description = "记录ID") @PathVariable Long id,
            @Parameter(description = "解决人") @RequestParam String resolver,
            @Parameter(description = "解决备注") @RequestParam(required = false) String resolveRemark) {
        monitoringService.resolveAlertRecord(id, resolver, resolveRemark);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/alert-records/{id}/suppress")
    @Operation(summary = "抑制预警记录", description = "抑制指定的预警记录，在指定时间内不再触发")
    public ResponseEntity<Void> suppressAlertRecord(
            @Parameter(description = "记录ID") @PathVariable Long id,
            @Parameter(description = "抑制人") @RequestParam String suppressor,
            @Parameter(description = "抑制备注") @RequestParam(required = false) String suppressRemark,
            @Parameter(description = "抑制时长(小时)") @RequestParam int suppressHours) {
        monitoringService.suppressAlertRecord(id, suppressor, suppressRemark, suppressHours);
        return ResponseEntity.ok().build();
    }

    // ========== 监控仪表板管理 ==========

    @PostMapping("/dashboards")
    @Operation(summary = "创建监控仪表板", description = "创建新的监控仪表板")
    public ResponseEntity<MonitoringDashboardResponse> createDashboard(@Valid @RequestBody MonitoringDashboardRequest request) {
        MonitoringDashboardResponse response = monitoringService.createDashboard(request);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/dashboards/{id}")
    @Operation(summary = "更新监控仪表板", description = "更新指定的监控仪表板")
    public ResponseEntity<MonitoringDashboardResponse> updateDashboard(
            @Parameter(description = "仪表板ID") @PathVariable Long id,
            @Valid @RequestBody MonitoringDashboardRequest request) {
        MonitoringDashboardResponse response = monitoringService.updateDashboard(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/dashboards/{id}")
    @Operation(summary = "删除监控仪表板", description = "删除指定的监控仪表板")
    public ResponseEntity<Void> deleteDashboard(@Parameter(description = "仪表板ID") @PathVariable Long id) {
        monitoringService.deleteDashboard(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/dashboards/{id}")
    @Operation(summary = "获取监控仪表板详情", description = "获取指定监控仪表板的详细信息")
    public ResponseEntity<MonitoringDashboardResponse> getDashboard(@Parameter(description = "仪表板ID") @PathVariable Long id) {
        MonitoringDashboardResponse response = monitoringService.getDashboard(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/dashboards")
    @Operation(summary = "分页查询监控仪表板", description = "分页查询监控仪表板列表")
    public ResponseEntity<MonitoringDashboardListResponse> listDashboards(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "关键词") @RequestParam(required = false) String keyword,
            @Parameter(description = "类型") @RequestParam(required = false) String type) {
        MonitoringDashboardListResponse response = monitoringService.listDashboards(page, size, keyword, type);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/dashboards/{id}/favorite")
    @Operation(summary = "收藏/取消收藏监控仪表板", description = "收藏或取消收藏指定的监控仪表板")
    public ResponseEntity<Void> toggleDashboardFavorite(
            @Parameter(description = "仪表板ID") @PathVariable Long id,
            @Parameter(description = "用户ID") @RequestParam String userId) {
        monitoringService.toggleDashboardFavorite(id, userId);
        return ResponseEntity.ok().build();
    }

    // ========== 监控数据查询 ==========

    @GetMapping("/metrics/{metricId}/data")
    @Operation(summary = "查询监控指标数据", description = "查询指定监控指标的历史数据")
    public ResponseEntity<Object> queryMetricData(
            @Parameter(description = "指标ID") @PathVariable Long metricId,
            @Parameter(description = "服务器ID") @RequestParam(required = false) Long serverId,
            @Parameter(description = "服务ID") @RequestParam(required = false) Long serviceId,
            @Parameter(description = "开始时间") @RequestParam String startTime,
            @Parameter(description = "结束时间") @RequestParam String endTime,
            @Parameter(description = "时间间隔") @RequestParam(required = false) String interval) {
        Object data = monitoringService.queryMetricData(metricId, serverId, serviceId, startTime, endTime, interval);
        return ResponseEntity.ok(data);
    }

    @GetMapping("/statistics")
    @Operation(summary = "获取监控统计信息", description = "获取监控相关的统计信息")
    public ResponseEntity<Object> getMonitoringStatistics() {
        Object statistics = monitoringService.getMonitoringStatistics();
        return ResponseEntity.ok(statistics);
    }
}