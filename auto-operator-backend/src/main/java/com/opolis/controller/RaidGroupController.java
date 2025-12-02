package com.opolis.controller;

import com.opolis.dto.request.RaidGroupCreateRequest;
import com.opolis.dto.request.RaidGroupUpdateRequest;
import com.opolis.dto.request.RaidOperationRequest;
import com.opolis.dto.response.RaidGroupResponse;
import com.opolis.dto.response.RaidGroupListResponse;
import com.opolis.entity.RaidGroup;
import com.opolis.service.RaidGroupService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * RAID组控制器
 */
@RestController
@RequestMapping("/api/v1/raid-groups")
@Tag(name = "RAID组管理", description = "RAID组相关接口")
public class RaidGroupController {

    private final RaidGroupService raidGroupService;

    @Autowired
    public RaidGroupController(RaidGroupService raidGroupService) {
        this.raidGroupService = raidGroupService;
    }

    @PostMapping
    @Operation(summary = "创建RAID组", description = "创建一个新的RAID组")
    public ResponseEntity<RaidGroupResponse> createRaidGroup(
            @Valid @RequestBody RaidGroupCreateRequest request) {
        RaidGroupResponse response = raidGroupService.createRaidGroup(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新RAID组", description = "更新指定ID的RAID组信息")
    public ResponseEntity<RaidGroupResponse> updateRaidGroup(
            @Parameter(description = "RAID组ID") @PathVariable Long id,
            @Valid @RequestBody RaidGroupUpdateRequest request) {
        request.setId(id);
        RaidGroupResponse response = raidGroupService.updateRaidGroup(request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除RAID组", description = "删除指定ID的RAID组")
    public ResponseEntity<Void> deleteRaidGroup(
            @Parameter(description = "RAID组ID") @PathVariable Long id) {
        raidGroupService.deleteRaidGroup(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取RAID组详情", description = "根据ID获取RAID组详细信息")
    public ResponseEntity<RaidGroupResponse> getRaidGroupById(
            @Parameter(description = "RAID组ID") @PathVariable Long id) {
        RaidGroupResponse response = raidGroupService.getRaidGroupById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/name/{name}")
    @Operation(summary = "根据名称获取RAID组", description = "根据名称获取RAID组信息")
    public ResponseEntity<RaidGroupResponse> getRaidGroupByName(
            @Parameter(description = "RAID组名称") @PathVariable String name) {
        RaidGroupResponse response = raidGroupService.getRaidGroupByName(name);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/server/{serverId}")
    @Operation(summary = "获取服务器RAID组列表", description = "根据服务器ID获取RAID组列表")
    public ResponseEntity<List<RaidGroupResponse>> getRaidGroupsByServerId(
            @Parameter(description = "服务器ID") @PathVariable Long serverId) {
        List<RaidGroupResponse> response = raidGroupService.getRaidGroupsByServerId(serverId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/server/{serverId}/status/{status}")
    @Operation(summary = "根据服务器ID和状态获取RAID组列表", description = "根据服务器ID和状态获取RAID组列表")
    public ResponseEntity<List<RaidGroupResponse>> getRaidGroupsByServerIdAndStatus(
            @Parameter(description = "服务器ID") @PathVariable Long serverId,
            @Parameter(description = "RAID组状态") @PathVariable RaidGroup.RaidGroupStatus status) {
        List<RaidGroupResponse> response = raidGroupService.getRaidGroupsByServerIdAndStatus(serverId, status);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/server/{serverId}/level/{level}")
    @Operation(summary = "根据服务器ID和RAID级别获取RAID组列表", description = "根据服务器ID和RAID级别获取RAID组列表")
    public ResponseEntity<List<RaidGroupResponse>> getRaidGroupsByServerIdAndLevel(
            @Parameter(description = "服务器ID") @PathVariable Long serverId,
            @Parameter(description = "RAID级别") @PathVariable RaidGroup.RaidLevel level) {
        List<RaidGroupResponse> response = raidGroupService.getRaidGroupsByServerIdAndLevel(serverId, level);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/server/{serverId}/system")
    @Operation(summary = "获取服务器系统RAID组列表", description = "根据服务器ID获取系统RAID组列表")
    public ResponseEntity<List<RaidGroupResponse>> getSystemRaidGroupsByServerId(
            @Parameter(description = "服务器ID") @PathVariable Long serverId) {
        List<RaidGroupResponse> response = raidGroupService.getSystemRaidGroupsByServerId(serverId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/server/{serverId}/non-system")
    @Operation(summary = "获取服务器非系统RAID组列表", description = "根据服务器ID获取非系统RAID组列表")
    public ResponseEntity<List<RaidGroupResponse>> getNonSystemRaidGroupsByServerId(
            @Parameter(description = "服务器ID") @PathVariable Long serverId) {
        List<RaidGroupResponse> response = raidGroupService.getNonSystemRaidGroupsByServerId(serverId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/server/{serverId}/degraded")
    @Operation(summary = "获取服务器降级状态的RAID组列表", description = "根据服务器ID获取降级状态的RAID组列表")
    public ResponseEntity<List<RaidGroupResponse>> getDegradedRaidGroupsByServerId(
            @Parameter(description = "服务器ID") @PathVariable Long serverId) {
        List<RaidGroupResponse> response = raidGroupService.getDegradedRaidGroupsByServerId(serverId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/server/{serverId}/rebuilding")
    @Operation(summary = "获取服务器重建中的RAID组列表", description = "根据服务器ID获取重建中的RAID组列表")
    public ResponseEntity<List<RaidGroupResponse>> getRebuildingRaidGroupsByServerId(
            @Parameter(description = "服务器ID") @PathVariable Long serverId) {
        List<RaidGroupResponse> response = raidGroupService.getRebuildingRaidGroupsByServerId(serverId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/server/{serverId}/available-capacity/{capacity}")
    @Operation(summary = "根据服务器ID和可用容量获取RAID组列表", description = "根据服务器ID获取可用容量大于指定值的RAID组列表")
    public ResponseEntity<List<RaidGroupResponse>> getRaidGroupsByServerIdAndAvailableCapacityGreaterThan(
            @Parameter(description = "服务器ID") @PathVariable Long serverId,
            @Parameter(description = "容量阈值(GB)") @PathVariable Long capacity) {
        List<RaidGroupResponse> response = raidGroupService.getRaidGroupsByServerIdAndAvailableCapacityGreaterThan(serverId, capacity);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/server/{serverId}/total-capacity/{capacity}")
    @Operation(summary = "根据服务器ID和总容量获取RAID组列表", description = "根据服务器ID获取总容量大于指定值的RAID组列表")
    public ResponseEntity<List<RaidGroupResponse>> getRaidGroupsByServerIdAndTotalCapacityGreaterThan(
            @Parameter(description = "服务器ID") @PathVariable Long serverId,
            @Parameter(description = "容量阈值(GB)") @PathVariable Long capacity) {
        List<RaidGroupResponse> response = raidGroupService.getRaidGroupsByServerIdAndTotalCapacityGreaterThan(serverId, capacity);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/server/{serverId}/usage-gt/{percentage}")
    @Operation(summary = "根据服务器ID和使用率获取RAID组列表", description = "根据服务器ID获取使用率大于指定值的RAID组列表")
    public ResponseEntity<List<RaidGroupResponse>> getRaidGroupsByServerIdAndUsagePercentageGreaterThan(
            @Parameter(description = "服务器ID") @PathVariable Long serverId,
            @Parameter(description = "使用率阈值(%)") @PathVariable Double percentage) {
        List<RaidGroupResponse> response = raidGroupService.getRaidGroupsByServerIdAndUsagePercentageGreaterThan(serverId, percentage);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/server/{serverId}/usage-lt/{percentage}")
    @Operation(summary = "根据服务器ID和使用率获取RAID组列表", description = "根据服务器ID获取使用率小于指定值的RAID组列表")
    public ResponseEntity<List<RaidGroupResponse>> getRaidGroupsByServerIdAndUsagePercentageLessThan(
            @Parameter(description = "服务器ID") @PathVariable Long serverId,
            @Parameter(description = "使用率阈值(%)") @PathVariable Double percentage) {
        List<RaidGroupResponse> response = raidGroupService.getRaidGroupsByServerIdAndUsagePercentageLessThan(serverId, percentage);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "分页查询RAID组", description = "分页查询RAID组列表")
    public ResponseEntity<RaidGroupListResponse> getRaidGroupList(
            @Parameter(description = "服务器ID") @RequestParam(required = false) Long serverId,
            @Parameter(description = "RAID级别") @RequestParam(required = false) RaidGroup.RaidLevel level,
            @Parameter(description = "RAID组状态") @RequestParam(required = false) RaidGroup.RaidGroupStatus status,
            @Parameter(description = "名称关键词") @RequestParam(required = false) String name,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size) {
        RaidGroupListResponse response = raidGroupService.getRaidGroupList(serverId, level, status, name, page, size);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/operation")
    @Operation(summary = "执行RAID操作", description = "执行指定的RAID操作")
    public ResponseEntity<String> performRaidOperation(
            @Valid @RequestBody RaidOperationRequest request) {
        String response = raidGroupService.performRaidOperation(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/create")
    @Operation(summary = "创建RAID", description = "创建一个新的RAID")
    public ResponseEntity<RaidGroupResponse> createRaid(
            @Parameter(description = "RAID组名称") @RequestParam String name,
            @Parameter(description = "RAID级别") @RequestParam RaidGroup.RaidLevel level,
            @Parameter(description = "存储设备ID列表") @RequestParam List<Long> deviceIds,
            @Parameter(description = "服务器ID") @RequestParam Long serverId) {
        RaidGroupResponse response = raidGroupService.createRaid(name, level, deviceIds, serverId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/expand")
    @Operation(summary = "扩展RAID", description = "向指定RAID组添加存储设备")
    public ResponseEntity<RaidGroupResponse> expandRaid(
            @Parameter(description = "RAID组ID") @PathVariable Long id,
            @Parameter(description = "要添加的存储设备ID列表") @RequestParam List<Long> deviceIds) {
        RaidGroupResponse response = raidGroupService.expandRaid(id, deviceIds);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/shrink")
    @Operation(summary = "收缩RAID", description = "从指定RAID组移除存储设备")
    public ResponseEntity<RaidGroupResponse> shrinkRaid(
            @Parameter(description = "RAID组ID") @PathVariable Long id,
            @Parameter(description = "要移除的存储设备ID列表") @RequestParam List<Long> deviceIds) {
        RaidGroupResponse response = raidGroupService.shrinkRaid(id, deviceIds);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/migrate")
    @Operation(summary = "迁移RAID级别", description = "将指定RAID组迁移到新的RAID级别")
    public ResponseEntity<RaidGroupResponse> migrateRaidLevel(
            @Parameter(description = "RAID组ID") @PathVariable Long id,
            @Parameter(description = "目标RAID级别") @RequestParam RaidGroup.RaidLevel targetLevel) {
        RaidGroupResponse response = raidGroupService.migrateRaidLevel(id, targetLevel);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/add-spare")
    @Operation(summary = "添加热备盘", description = "向指定RAID组添加热备盘")
    public ResponseEntity<RaidGroupResponse> addSpareDisk(
            @Parameter(description = "RAID组ID") @PathVariable Long id,
            @Parameter(description = "热备盘设备ID") @RequestParam Long deviceId) {
        RaidGroupResponse response = raidGroupService.addSpareDisk(id, deviceId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/remove-spare")
    @Operation(summary = "移除热备盘", description = "从指定RAID组移除热备盘")
    public ResponseEntity<RaidGroupResponse> removeSpareDisk(
            @Parameter(description = "RAID组ID") @PathVariable Long id,
            @Parameter(description = "热备盘设备ID") @RequestParam Long deviceId) {
        RaidGroupResponse response = raidGroupService.removeSpareDisk(id, deviceId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/rebuild")
    @Operation(summary = "重建RAID", description = "重建指定RAID组中的设备")
    public ResponseEntity<String> rebuildRaid(
            @Parameter(description = "RAID组ID") @PathVariable Long id,
            @Parameter(description = "源设备ID") @RequestParam Long sourceDeviceId,
            @Parameter(description = "目标设备ID") @RequestParam Long targetDeviceId) {
        String response = raidGroupService.rebuildRaid(id, sourceDeviceId, targetDeviceId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/check-status")
    @Operation(summary = "检查RAID组状态", description = "检查指定RAID组的状态")
    public ResponseEntity<RaidGroupResponse> checkRaidGroupStatus(
            @Parameter(description = "RAID组ID") @PathVariable Long id) {
        RaidGroupResponse response = raidGroupService.checkRaidGroupStatus(id);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/refresh")
    @Operation(summary = "刷新RAID组信息", description = "刷新指定RAID组的信息")
    public ResponseEntity<RaidGroupResponse> refreshRaidGroup(
            @Parameter(description = "RAID组ID") @PathVariable Long id) {
        RaidGroupResponse response = raidGroupService.refreshRaidGroup(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/detail")
    @Operation(summary = "获取RAID组详细信息", description = "获取指定RAID组的详细信息")
    public ResponseEntity<String> getRaidGroupDetail(
            @Parameter(description = "RAID组ID") @PathVariable Long id) {
        String response = raidGroupService.getRaidGroupDetail(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/performance")
    @Operation(summary = "获取RAID组性能指标", description = "获取指定RAID组的性能指标")
    public ResponseEntity<String> getRaidGroupPerformanceMetrics(
            @Parameter(description = "RAID组ID") @PathVariable Long id) {
        String response = raidGroupService.getRaidGroupPerformanceMetrics(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/levels")
    @Operation(summary = "获取RAID级别列表", description = "获取所有支持的RAID级别")
    public ResponseEntity<List<RaidGroup.RaidLevel>> getRaidLevels() {
        List<RaidGroup.RaidLevel> response = raidGroupService.getRaidLevels();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/statuses")
    @Operation(summary = "获取RAID组状态列表", description = "获取所有支持的RAID组状态")
    public ResponseEntity<List<RaidGroup.RaidGroupStatus>> getRaidGroupStatuses() {
        List<RaidGroup.RaidGroupStatus> response = raidGroupService.getRaidGroupStatuses();
        return ResponseEntity.ok(response);
    }
}