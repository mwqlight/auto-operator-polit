package com.opolis.controller;

import com.opolis.dto.request.RaidPartitionCreateRequest;
import com.opolis.dto.request.RaidPartitionUpdateRequest;
import com.opolis.dto.request.PartitionOperationRequest;
import com.opolis.dto.response.RaidPartitionResponse;
import com.opolis.dto.response.RaidPartitionListResponse;
import com.opolis.entity.RaidPartition;
import com.opolis.service.RaidPartitionService;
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
 * RAID分区控制器
 */
@RestController
@RequestMapping("/api/v1/raid-partitions")
@Tag(name = "RAID分区管理", description = "RAID分区相关接口")
public class RaidPartitionController {

    private final RaidPartitionService raidPartitionService;

    @Autowired
    public RaidPartitionController(RaidPartitionService raidPartitionService) {
        this.raidPartitionService = raidPartitionService;
    }

    @PostMapping
    @Operation(summary = "创建RAID分区", description = "创建一个新的RAID分区")
    public ResponseEntity<RaidPartitionResponse> createRaidPartition(
            @Valid @RequestBody RaidPartitionCreateRequest request) {
        RaidPartitionResponse response = raidPartitionService.createRaidPartition(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新RAID分区", description = "更新指定ID的RAID分区信息")
    public ResponseEntity<RaidPartitionResponse> updateRaidPartition(
            @Parameter(description = "RAID分区ID") @PathVariable Long id,
            @Valid @RequestBody RaidPartitionUpdateRequest request) {
        request.setId(id);
        RaidPartitionResponse response = raidPartitionService.updateRaidPartition(request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除RAID分区", description = "删除指定ID的RAID分区")
    public ResponseEntity<Void> deleteRaidPartition(
            @Parameter(description = "RAID分区ID") @PathVariable Long id) {
        raidPartitionService.deleteRaidPartition(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取RAID分区详情", description = "根据ID获取RAID分区详细信息")
    public ResponseEntity<RaidPartitionResponse> getRaidPartitionById(
            @Parameter(description = "RAID分区ID") @PathVariable Long id) {
        RaidPartitionResponse response = raidPartitionService.getRaidPartitionById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/name/{name}")
    @Operation(summary = "根据名称获取RAID分区", description = "根据名称获取RAID分区信息")
    public ResponseEntity<RaidPartitionResponse> getRaidPartitionByName(
            @Parameter(description = "RAID分区名称") @PathVariable String name) {
        RaidPartitionResponse response = raidPartitionService.getRaidPartitionByName(name);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/path/{path}")
    @Operation(summary = "根据路径获取RAID分区", description = "根据路径获取RAID分区信息")
    public ResponseEntity<RaidPartitionResponse> getRaidPartitionByPath(
            @Parameter(description = "RAID分区路径") @PathVariable String path) {
        RaidPartitionResponse response = raidPartitionService.getRaidPartitionByPath(path);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/mount-point/{mountPoint}")
    @Operation(summary = "根据挂载点获取RAID分区", description = "根据挂载点获取RAID分区信息")
    public ResponseEntity<RaidPartitionResponse> getRaidPartitionByMountPoint(
            @Parameter(description = "挂载点") @PathVariable String mountPoint) {
        RaidPartitionResponse response = raidPartitionService.getRaidPartitionByMountPoint(mountPoint);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/raid-group/{raidGroupId}")
    @Operation(summary = "获取RAID组分区列表", description = "根据RAID组ID获取分区列表")
    public ResponseEntity<List<RaidPartitionResponse>> getRaidPartitionsByRaidGroupId(
            @Parameter(description = "RAID组ID") @PathVariable Long raidGroupId) {
        List<RaidPartitionResponse> response = raidPartitionService.getRaidPartitionsByRaidGroupId(raidGroupId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/raid-group/{raidGroupId}/status/{status}")
    @Operation(summary = "根据RAID组ID和状态获取分区列表", description = "根据RAID组ID和状态获取分区列表")
    public ResponseEntity<List<RaidPartitionResponse>> getRaidPartitionsByRaidGroupIdAndStatus(
            @Parameter(description = "RAID组ID") @PathVariable Long raidGroupId,
            @Parameter(description = "RAID分区状态") @PathVariable RaidPartition.RaidPartitionStatus status) {
        List<RaidPartitionResponse> response = raidPartitionService.getRaidPartitionsByRaidGroupIdAndStatus(raidGroupId, status);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/raid-group/{raidGroupId}/mounted")
    @Operation(summary = "获取RAID组已挂载的分区列表", description = "根据RAID组ID获取已挂载的分区列表")
    public ResponseEntity<List<RaidPartitionResponse>> getMountedRaidPartitionsByRaidGroupId(
            @Parameter(description = "RAID组ID") @PathVariable Long raidGroupId) {
        List<RaidPartitionResponse> response = raidPartitionService.getMountedRaidPartitionsByRaidGroupId(raidGroupId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/raid-group/{raidGroupId}/unmounted")
    @Operation(summary = "获取RAID组未挂载的分区列表", description = "根据RAID组ID获取未挂载的分区列表")
    public ResponseEntity<List<RaidPartitionResponse>> getUnmountedRaidPartitionsByRaidGroupId(
            @Parameter(description = "RAID组ID") @PathVariable Long raidGroupId) {
        List<RaidPartitionResponse> response = raidPartitionService.getUnmountedRaidPartitionsByRaidGroupId(raidGroupId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/file-system/{fileSystem}")
    @Operation(summary = "根据文件系统类型获取分区列表", description = "根据文件系统类型获取分区列表")
    public ResponseEntity<List<RaidPartitionResponse>> getRaidPartitionsByFileSystem(
            @Parameter(description = "文件系统类型") @PathVariable String fileSystem) {
        List<RaidPartitionResponse> response = raidPartitionService.getRaidPartitionsByFileSystem(fileSystem);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/raid-group/{raidGroupId}/file-system/{fileSystem}")
    @Operation(summary = "根据RAID组ID和文件系统类型获取分区列表", description = "根据RAID组ID和文件系统类型获取分区列表")
    public ResponseEntity<List<RaidPartitionResponse>> getRaidPartitionsByRaidGroupIdAndFileSystem(
            @Parameter(description = "RAID组ID") @PathVariable Long raidGroupId,
            @Parameter(description = "文件系统类型") @PathVariable String fileSystem) {
        List<RaidPartitionResponse> response = raidPartitionService.getRaidPartitionsByRaidGroupIdAndFileSystem(raidGroupId, fileSystem);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/raid-group/{raidGroupId}/available-capacity/{capacity}")
    @Operation(summary = "根据RAID组ID和可用容量获取分区列表", description = "根据RAID组ID获取可用容量大于指定值的分区列表")
    public ResponseEntity<List<RaidPartitionResponse>> getRaidPartitionsByRaidGroupIdAndAvailableCapacityGreaterThan(
            @Parameter(description = "RAID组ID") @PathVariable Long raidGroupId,
            @Parameter(description = "容量阈值(GB)") @PathVariable Long capacity) {
        List<RaidPartitionResponse> response = raidPartitionService.getRaidPartitionsByRaidGroupIdAndAvailableCapacityGreaterThan(raidGroupId, capacity);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/raid-group/{raidGroupId}/total-capacity/{capacity}")
    @Operation(summary = "根据RAID组ID和总容量获取分区列表", description = "根据RAID组ID获取总容量大于指定值的分区列表")
    public ResponseEntity<List<RaidPartitionResponse>> getRaidPartitionsByRaidGroupIdAndTotalCapacityGreaterThan(
            @Parameter(description = "RAID组ID") @PathVariable Long raidGroupId,
            @Parameter(description = "容量阈值(GB)") @PathVariable Long capacity) {
        List<RaidPartitionResponse> response = raidPartitionService.getRaidPartitionsByRaidGroupIdAndTotalCapacityGreaterThan(raidGroupId, capacity);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/raid-group/{raidGroupId}/usage-gt/{percentage}")
    @Operation(summary = "根据RAID组ID和使用率获取分区列表", description = "根据RAID组ID获取使用率大于指定值的分区列表")
    public ResponseEntity<List<RaidPartitionResponse>> getRaidPartitionsByRaidGroupIdAndUsagePercentageGreaterThan(
            @Parameter(description = "RAID组ID") @PathVariable Long raidGroupId,
            @Parameter(description = "使用率阈值(%)") @PathVariable Double percentage) {
        List<RaidPartitionResponse> response = raidPartitionService.getRaidPartitionsByRaidGroupIdAndUsagePercentageGreaterThan(raidGroupId, percentage);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/raid-group/{raidGroupId}/usage-lt/{percentage}")
    @Operation(summary = "根据RAID组ID和使用率获取分区列表", description = "根据RAID组ID获取使用率小于指定值的分区列表")
    public ResponseEntity<List<RaidPartitionResponse>> getRaidPartitionsByRaidGroupIdAndUsagePercentageLessThan(
            @Parameter(description = "RAID组ID") @PathVariable Long raidGroupId,
            @Parameter(description = "使用率阈值(%)") @PathVariable Double percentage) {
        List<RaidPartitionResponse> response = raidPartitionService.getRaidPartitionsByRaidGroupIdAndUsagePercentageLessThan(raidGroupId, percentage);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "分页查询RAID分区", description = "分页查询RAID分区列表")
    public ResponseEntity<RaidPartitionListResponse> getRaidPartitionList(
            @Parameter(description = "RAID组ID") @RequestParam(required = false) Long raidGroupId,
            @Parameter(description = "RAID分区状态") @RequestParam(required = false) RaidPartition.RaidPartitionStatus status,
            @Parameter(description = "文件系统类型") @RequestParam(required = false) String fileSystem,
            @Parameter(description = "名称关键词") @RequestParam(required = false) String name,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size) {
        RaidPartitionListResponse response = raidPartitionService.getRaidPartitionList(raidGroupId, status, fileSystem, name, page, size);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/operation")
    @Operation(summary = "执行分区操作", description = "执行指定的分区操作")
    public ResponseEntity<String> performPartitionOperation(
            @Valid @RequestBody PartitionOperationRequest request) {
        String response = raidPartitionService.performPartitionOperation(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/create")
    @Operation(summary = "创建分区", description = "在指定RAID组上创建新分区")
    public ResponseEntity<RaidPartitionResponse> createPartition(
            @Parameter(description = "RAID组ID") @RequestParam Long raidGroupId,
            @Parameter(description = "分区名称") @RequestParam String name,
            @Parameter(description = "分区大小(GB)") @RequestParam Long size,
            @Parameter(description = "文件系统类型") @RequestParam String fileSystem) {
        RaidPartitionResponse response = raidPartitionService.createPartition(raidGroupId, name, size, fileSystem);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/format")
    @Operation(summary = "格式化分区", description = "格式化指定的分区")
    public ResponseEntity<String> formatPartition(
            @Parameter(description = "分区ID") @PathVariable Long id,
            @Parameter(description = "文件系统类型") @RequestParam String fileSystem) {
        String response = raidPartitionService.formatPartition(id, fileSystem);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/mount")
    @Operation(summary = "挂载分区", description = "挂载指定的分区")
    public ResponseEntity<String> mountPartition(
            @Parameter(description = "分区ID") @PathVariable Long id,
            @Parameter(description = "挂载点") @RequestParam String mountPoint,
            @Parameter(description = "挂载选项") @RequestParam(required = false) String options) {
        String response = raidPartitionService.mountPartition(id, mountPoint, options);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/unmount")
    @Operation(summary = "卸载分区", description = "卸载指定的分区")
    public ResponseEntity<String> unmountPartition(
            @Parameter(description = "分区ID") @PathVariable Long id) {
        String response = raidPartitionService.unmountPartition(id);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/expand")
    @Operation(summary = "扩展分区", description = "扩展指定分区的大小")
    public ResponseEntity<RaidPartitionResponse> expandPartition(
            @Parameter(description = "分区ID") @PathVariable Long id,
            @Parameter(description = "新大小(GB)") @RequestParam Long newSize) {
        RaidPartitionResponse response = raidPartitionService.expandPartition(id, newSize);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/shrink")
    @Operation(summary = "收缩分区", description = "收缩指定分区的大小")
    public ResponseEntity<RaidPartitionResponse> shrinkPartition(
            @Parameter(description = "分区ID") @PathVariable Long id,
            @Parameter(description = "新大小(GB)") @RequestParam Long newSize) {
        RaidPartitionResponse response = raidPartitionService.shrinkPartition(id, newSize);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/check-status")
    @Operation(summary = "检查分区状态", description = "检查指定分区的状态")
    public ResponseEntity<RaidPartitionResponse> checkPartitionStatus(
            @Parameter(description = "分区ID") @PathVariable Long id) {
        RaidPartitionResponse response = raidPartitionService.checkPartitionStatus(id);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/refresh")
    @Operation(summary = "刷新分区信息", description = "刷新指定分区的信息")
    public ResponseEntity<RaidPartitionResponse> refreshPartition(
            @Parameter(description = "分区ID") @PathVariable Long id) {
        RaidPartitionResponse response = raidPartitionService.refreshPartition(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/detail")
    @Operation(summary = "获取分区详细信息", description = "获取指定分区的详细信息")
    public ResponseEntity<String> getPartitionDetail(
            @Parameter(description = "分区ID") @PathVariable Long id) {
        String response = raidPartitionService.getPartitionDetail(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/usage")
    @Operation(summary = "获取分区使用情况", description = "获取指定分区的使用情况")
    public ResponseEntity<String> getPartitionUsage(
            @Parameter(description = "分区ID") @PathVariable Long id) {
        String response = raidPartitionService.getPartitionUsage(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/filesystem-info")
    @Operation(summary = "获取分区文件系统信息", description = "获取指定分区的文件系统信息")
    public ResponseEntity<String> getPartitionFileSystemInfo(
            @Parameter(description = "分区ID") @PathVariable Long id) {
        String response = raidPartitionService.getPartitionFileSystemInfo(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/statuses")
    @Operation(summary = "获取RAID分区状态列表", description = "获取所有支持的RAID分区状态")
    public ResponseEntity<List<RaidPartition.RaidPartitionStatus>> getRaidPartitionStatuses() {
        List<RaidPartition.RaidPartitionStatus> response = raidPartitionService.getRaidPartitionStatuses();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/filesystems")
    @Operation(summary = "获取支持的文件系统列表", description = "获取所有支持的文件系统类型")
    public ResponseEntity<List<String>> getSupportedFileSystems() {
        List<String> response = raidPartitionService.getSupportedFileSystems();
        return ResponseEntity.ok(response);
    }
}