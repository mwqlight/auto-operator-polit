package com.opolis.controller;

import com.opolis.dto.request.MonitoringDashboardRequest;
import com.opolis.dto.response.MonitoringDashboardListResponse;
import com.opolis.dto.response.MonitoringDashboardResponse;
import com.opolis.service.MonitoringDashboardService;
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
 * 监控仪表板控制器
 */
@RestController
@RequestMapping("/api/v1/monitoring-dashboards")
@RequiredArgsConstructor
@Tag(name = "监控仪表板管理", description = "监控仪表板相关接口")
public class MonitoringDashboardController {

    private final MonitoringDashboardService monitoringDashboardService;

    @PostMapping
    @Operation(summary = "创建监控仪表板", description = "创建新的监控仪表板")
    public ResponseEntity<MonitoringDashboardResponse> createDashboard(@Valid @RequestBody MonitoringDashboardRequest request) {
        MonitoringDashboardResponse response = monitoringDashboardService.createDashboard(
                request.getName(),
                request.getDescription(),
                request.getType(),
                request.getIsPublic(),
                request.getTags(),
                request.getConfig(),
                request.getCreator()
        );
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新监控仪表板", description = "更新指定ID的监控仪表板")
    public ResponseEntity<MonitoringDashboardResponse> updateDashboard(
            @Parameter(description = "仪表板ID") @PathVariable Long id,
            @Valid @RequestBody MonitoringDashboardRequest request) {
        MonitoringDashboardResponse response = monitoringDashboardService.updateDashboard(
                id,
                request.getName(),
                request.getDescription(),
                request.getType(),
                request.getIsPublic(),
                request.getTags(),
                request.getConfig()
        );
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除监控仪表板", description = "删除指定ID的监控仪表板")
    public ResponseEntity<Void> deleteDashboard(@Parameter(description = "仪表板ID") @PathVariable Long id) {
        monitoringDashboardService.deleteDashboard(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取监控仪表板详情", description = "根据ID获取监控仪表板详情")
    public ResponseEntity<MonitoringDashboardResponse> getDashboardById(@Parameter(description = "仪表板ID") @PathVariable Long id) {
        MonitoringDashboardResponse response = monitoringDashboardService.getDashboardById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/name/{name}")
    @Operation(summary = "根据名称获取监控仪表板", description = "根据名称获取监控仪表板")
    public ResponseEntity<MonitoringDashboardResponse> getDashboardByName(@Parameter(description = "仪表板名称") @PathVariable String name) {
        MonitoringDashboardResponse response = monitoringDashboardService.getDashboardByName(name);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/page")
    @Operation(summary = "分页获取监控仪表板", description = "分页获取监控仪表板列表")
    public ResponseEntity<MonitoringDashboardListResponse> getDashboardsByPage(
            @Parameter(description = "页码，从1开始") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "仪表板名称") @RequestParam(required = false) String name,
            @Parameter(description = "仪表板类型") @RequestParam(required = false) String type,
            @Parameter(description = "是否公开") @RequestParam(required = false) Boolean isPublic,
            @Parameter(description = "创建者") @RequestParam(required = false) String creator,
            @Parameter(description = "标签") @RequestParam(required = false) List<String> tags) {
        
        Sort sort = Sort.by(Sort.Direction.DESC, "updateTime");
        Pageable pageable = PageRequest.of(page - 1, size, sort);
        
        MonitoringDashboardListResponse response = monitoringDashboardService.getDashboardsByPage(
                page, size, name, type, isPublic, creator, tags);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/type/{type}")
    @Operation(summary = "根据类型获取监控仪表板", description = "根据类型获取监控仪表板列表")
    public ResponseEntity<List<MonitoringDashboardResponse>> getDashboardsByType(
            @Parameter(description = "仪表板类型") @PathVariable String type) {
        List<MonitoringDashboardResponse> response = monitoringDashboardService.getDashboardsByType(type);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/public")
    @Operation(summary = "获取公开监控仪表板", description = "获取公开的监控仪表板列表")
    public ResponseEntity<List<MonitoringDashboardResponse>> getPublicDashboards() {
        List<MonitoringDashboardResponse> response = monitoringDashboardService.getPublicDashboards();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/creator/{creator}")
    @Operation(summary = "根据创建者获取监控仪表板", description = "根据创建者获取监控仪表板列表")
    public ResponseEntity<List<MonitoringDashboardResponse>> getDashboardsByCreator(
            @Parameter(description = "创建者") @PathVariable String creator) {
        List<MonitoringDashboardResponse> response = monitoringDashboardService.getDashboardsByCreator(creator);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/tags/{tag}")
    @Operation(summary = "根据标签获取监控仪表板", description = "根据标签获取监控仪表板列表")
    public ResponseEntity<List<MonitoringDashboardResponse>> getDashboardsByTag(
            @Parameter(description = "标签") @PathVariable String tag) {
        List<MonitoringDashboardResponse> response = monitoringDashboardService.getDashboardsByTag(tag);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/popular")
    @Operation(summary = "获取热门监控仪表板", description = "获取热门的监控仪表板列表")
    public ResponseEntity<List<MonitoringDashboardResponse>> getPopularDashboards(
            @Parameter(description = "限制数量") @RequestParam(defaultValue = "10") int limit) {
        List<MonitoringDashboardResponse> response = monitoringDashboardService.getPopularDashboards(limit);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/recent")
    @Operation(summary = "获取最近创建的监控仪表板", description = "获取最近创建的监控仪表板列表")
    public ResponseEntity<List<MonitoringDashboardResponse>> getRecentDashboards(
            @Parameter(description = "限制数量") @RequestParam(defaultValue = "10") int limit) {
        List<MonitoringDashboardResponse> response = monitoringDashboardService.getRecentDashboards(limit);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/view")
    @Operation(summary = "增加监控仪表板查看次数", description = "增加指定ID的监控仪表板查看次数")
    public ResponseEntity<Void> increaseViewCount(@Parameter(description = "仪表板ID") @PathVariable Long id) {
        monitoringDashboardService.increaseViewCount(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/favorite")
    @Operation(summary = "收藏监控仪表板", description = "收藏指定ID的监控仪表板")
    public ResponseEntity<Void> favoriteDashboard(
            @Parameter(description = "仪表板ID") @PathVariable Long id,
            @Parameter(description = "用户ID") @RequestParam String userId) {
        monitoringDashboardService.favoriteDashboard(id, userId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}/favorite")
    @Operation(summary = "取消收藏监控仪表板", description = "取消收藏指定ID的监控仪表板")
    public ResponseEntity<Void> unfavoriteDashboard(
            @Parameter(description = "仪表板ID") @PathVariable Long id,
            @Parameter(description = "用户ID") @RequestParam String userId) {
        monitoringDashboardService.unfavoriteDashboard(id, userId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/favorite/{userId}")
    @Operation(summary = "获取用户收藏的监控仪表板", description = "获取指定用户收藏的监控仪表板列表")
    public ResponseEntity<List<MonitoringDashboardResponse>> getFavoriteDashboards(
            @Parameter(description = "用户ID") @PathVariable String userId) {
        List<MonitoringDashboardResponse> response = monitoringDashboardService.getFavoriteDashboards(userId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/copy")
    @Operation(summary = "复制监控仪表板", description = "复制指定ID的监控仪表板")
    public ResponseEntity<MonitoringDashboardResponse> copyDashboard(
            @Parameter(description = "仪表板ID") @PathVariable Long id,
            @Parameter(description = "新仪表板名称") @RequestParam String newName,
            @Parameter(description = "创建者") @RequestParam String creator) {
        MonitoringDashboardResponse response = monitoringDashboardService.copyDashboard(id, newName, creator);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/export")
    @Operation(summary = "导出监控仪表板", description = "导出监控仪表板为JSON格式")
    public ResponseEntity<String> exportDashboards(
            @Parameter(description = "开始时间") @RequestParam(required = false) LocalDateTime startTime,
            @Parameter(description = "结束时间") @RequestParam(required = false) LocalDateTime endTime,
            @Parameter(description = "仪表板类型") @RequestParam(required = false) String type,
            @Parameter(description = "创建者") @RequestParam(required = false) String creator) {
        String response = monitoringDashboardService.exportDashboards(startTime, endTime, type, creator);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/import")
    @Operation(summary = "导入监控仪表板", description = "从JSON格式导入监控仪表板")
    public ResponseEntity<Map<String, Object>> importDashboards(
            @Parameter(description = "JSON格式的监控仪表板数据") @RequestParam String data,
            @Parameter(description = "创建者") @RequestParam String creator) {
        Map<String, Object> response = monitoringDashboardService.importDashboards(data, creator);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/statistics")
    @Operation(summary = "获取监控仪表板统计信息", description = "获取监控仪表板的统计信息")
    public ResponseEntity<Map<String, Object>> getDashboardStatistics() {
        Map<String, Object> response = monitoringDashboardService.getDashboardStatistics();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/type-statistics")
    @Operation(summary = "获取监控仪表板类型统计", description = "获取监控仪表板的类型统计信息")
    public ResponseEntity<Map<String, Object>> getDashboardTypeStatistics() {
        Map<String, Object> response = monitoringDashboardService.getDashboardTypeStatistics();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/creator-statistics")
    @Operation(summary = "获取监控仪表板创建者统计", description = "获取监控仪表板的创建者统计信息")
    public ResponseEntity<Map<String, Object>> getDashboardCreatorStatistics() {
        Map<String, Object> response = monitoringDashboardService.getDashboardCreatorStatistics();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/tag-statistics")
    @Operation(summary = "获取监控仪表板标签统计", description = "获取监控仪表板的标签统计信息")
    public ResponseEntity<Map<String, Object>> getDashboardTagStatistics() {
        Map<String, Object> response = monitoringDashboardService.getDashboardTagStatistics();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/view-statistics")
    @Operation(summary = "获取监控仪表板查看统计", description = "获取监控仪表板的查看统计信息")
    public ResponseEntity<Map<String, Object>> getDashboardViewStatistics() {
        Map<String, Object> response = monitoringDashboardService.getDashboardViewStatistics();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/favorite-statistics")
    @Operation(summary = "获取监控仪表板收藏统计", description = "获取监控仪表板的收藏统计信息")
    public ResponseEntity<Map<String, Object>> getDashboardFavoriteStatistics() {
        Map<String, Object> response = monitoringDashboardService.getDashboardFavoriteStatistics();
        return ResponseEntity.ok(response);
    }

    @PostMapping("/batch-delete")
    @Operation(summary = "批量删除监控仪表板", description = "批量删除指定的监控仪表板")
    public ResponseEntity<Map<String, Object>> batchDeleteDashboards(
            @Parameter(description = "仪表板ID列表") @RequestParam List<Long> ids) {
        Map<String, Object> response = monitoringDashboardService.batchDeleteDashboards(ids);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/batch-update-visibility")
    @Operation(summary = "批量更新监控仪表板可见性", description = "批量更新指定监控仪表板的可见性")
    public ResponseEntity<Map<String, Object>> batchUpdateVisibility(
            @Parameter(description = "仪表板ID列表") @RequestParam List<Long> ids,
            @Parameter(description = "是否公开") @RequestParam Boolean isPublic) {
        Map<String, Object> response = monitoringDashboardService.batchUpdateVisibility(ids, isPublic);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    @Operation(summary = "搜索监控仪表板", description = "根据关键词搜索监控仪表板")
    public ResponseEntity<List<MonitoringDashboardResponse>> searchDashboards(
            @Parameter(description = "搜索关键词") @RequestParam String keyword,
            @Parameter(description = "限制数量") @RequestParam(defaultValue = "20") int limit) {
        List<MonitoringDashboardResponse> response = monitoringDashboardService.searchDashboards(keyword, limit);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/recommend/{userId}")
    @Operation(summary = "推荐监控仪表板", description = "为指定用户推荐监控仪表板")
    public ResponseEntity<List<MonitoringDashboardResponse>> recommendDashboards(
            @Parameter(description = "用户ID") @PathVariable String userId,
            @Parameter(description = "限制数量") @RequestParam(defaultValue = "10") int limit) {
        List<MonitoringDashboardResponse> response = monitoringDashboardService.recommendDashboards(userId, limit);
        return ResponseEntity.ok(response);
    }
}