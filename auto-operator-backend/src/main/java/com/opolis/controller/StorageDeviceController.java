package com.opolis.controller;

import com.opolis.dto.request.StorageDeviceCreateRequest;
import com.opolis.dto.request.StorageDeviceUpdateRequest;
import com.opolis.dto.response.StorageDeviceResponse;
import com.opolis.dto.response.StorageDeviceListResponse;
import com.opolis.entity.StorageDevice;
import com.opolis.service.StorageDeviceService;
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
 * 存储设备控制器
 */
@RestController
@RequestMapping("/api/v1/storage-devices")
@Tag(name = "存储设备管理", description = "存储设备相关接口")
public class StorageDeviceController {

    private final StorageDeviceService storageDeviceService;

    @Autowired
    public StorageDeviceController(StorageDeviceService storageDeviceService) {
        this.storageDeviceService = storageDeviceService;
    }

    @PostMapping
    @Operation(summary = "创建存储设备", description = "创建一个新的存储设备")
    public ResponseEntity<StorageDeviceResponse> createStorageDevice(
            @Valid @RequestBody StorageDeviceCreateRequest request) {
        StorageDeviceResponse response = storageDeviceService.createStorageDevice(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新存储设备", description = "更新指定ID的存储设备信息")
    public ResponseEntity<StorageDeviceResponse> updateStorageDevice(
            @Parameter(description = "存储设备ID") @PathVariable Long id,
            @Valid @RequestBody StorageDeviceUpdateRequest request) {
        request.setId(id);
        StorageDeviceResponse response = storageDeviceService.updateStorageDevice(request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除存储设备", description = "删除指定ID的存储设备")
    public ResponseEntity<Void> deleteStorageDevice(
            @Parameter(description = "存储设备ID") @PathVariable Long id) {
        storageDeviceService.deleteStorageDevice(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取存储设备详情", description = "根据ID获取存储设备详细信息")
    public ResponseEntity<StorageDeviceResponse> getStorageDeviceById(
            @Parameter(description = "存储设备ID") @PathVariable Long id) {
        StorageDeviceResponse response = storageDeviceService.getStorageDeviceById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/name/{name}")
    @Operation(summary = "根据名称获取存储设备", description = "根据名称获取存储设备信息")
    public ResponseEntity<StorageDeviceResponse> getStorageDeviceByName(
            @Parameter(description = "存储设备名称") @PathVariable String name) {
        StorageDeviceResponse response = storageDeviceService.getStorageDeviceByName(name);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/path/{path}")
    @Operation(summary = "根据路径获取存储设备", description = "根据路径获取存储设备信息")
    public ResponseEntity<StorageDeviceResponse> getStorageDeviceByPath(
            @Parameter(description = "存储设备路径") @PathVariable String path) {
        StorageDeviceResponse response = storageDeviceService.getStorageDeviceByPath(path);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/server/{serverId}")
    @Operation(summary = "获取服务器存储设备列表", description = "根据服务器ID获取存储设备列表")
    public ResponseEntity<List<StorageDeviceResponse>> getStorageDevicesByServerId(
            @Parameter(description = "服务器ID") @PathVariable Long serverId) {
        List<StorageDeviceResponse> response = storageDeviceService.getStorageDevicesByServerId(serverId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/server/{serverId}/status/{status}")
    @Operation(summary = "根据服务器ID和状态获取存储设备列表", description = "根据服务器ID和状态获取存储设备列表")
    public ResponseEntity<List<StorageDeviceResponse>> getStorageDevicesByServerIdAndStatus(
            @Parameter(description = "服务器ID") @PathVariable Long serverId,
            @Parameter(description = "存储设备状态") @PathVariable StorageDevice.StorageDeviceStatus status) {
        List<StorageDeviceResponse> response = storageDeviceService.getStorageDevicesByServerIdAndStatus(serverId, status);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/server/{serverId}/type/{type}")
    @Operation(summary = "根据服务器ID和类型获取存储设备列表", description = "根据服务器ID和类型获取存储设备列表")
    public ResponseEntity<List<StorageDeviceResponse>> getStorageDevicesByServerIdAndType(
            @Parameter(description = "服务器ID") @PathVariable Long serverId,
            @Parameter(description = "存储设备类型") @PathVariable StorageDevice.StorageDeviceType type) {
        List<StorageDeviceResponse> response = storageDeviceService.getStorageDevicesByServerIdAndType(serverId, type);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/server/{serverId}/unallocated")
    @Operation(summary = "获取服务器未分配的存储设备列表", description = "根据服务器ID获取未分配的存储设备列表")
    public ResponseEntity<List<StorageDeviceResponse>> getUnallocatedStorageDevicesByServerId(
            @Parameter(description = "服务器ID") @PathVariable Long serverId) {
        List<StorageDeviceResponse> response = storageDeviceService.getUnallocatedStorageDevicesByServerId(serverId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/server/{serverId}/allocated")
    @Operation(summary = "获取服务器已分配的存储设备列表", description = "根据服务器ID获取已分配的存储设备列表")
    public ResponseEntity<List<StorageDeviceResponse>> getAllocatedStorageDevicesByServerId(
            @Parameter(description = "服务器ID") @PathVariable Long serverId) {
        List<StorageDeviceResponse> response = storageDeviceService.getAllocatedStorageDevicesByServerId(serverId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/server/{serverId}/ssd")
    @Operation(summary = "获取服务器SSD设备列表", description = "根据服务器ID获取SSD设备列表")
    public ResponseEntity<List<StorageDeviceResponse>> getSsdStorageDevicesByServerId(
            @Parameter(description = "服务器ID") @PathVariable Long serverId) {
        List<StorageDeviceResponse> response = storageDeviceService.getSsdStorageDevicesByServerId(serverId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/server/{serverId}/hdd")
    @Operation(summary = "获取服务器HDD设备列表", description = "根据服务器ID获取HDD设备列表")
    public ResponseEntity<List<StorageDeviceResponse>> getHddStorageDevicesByServerId(
            @Parameter(description = "服务器ID") @PathVariable Long serverId) {
        List<StorageDeviceResponse> response = storageDeviceService.getHddStorageDevicesByServerId(serverId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/server/{serverId}/nvme")
    @Operation(summary = "获取服务器NVMe设备列表", description = "根据服务器ID获取NVMe设备列表")
    public ResponseEntity<List<StorageDeviceResponse>> getNvmeStorageDevicesByServerId(
            @Parameter(description = "服务器ID") @PathVariable Long serverId) {
        List<StorageDeviceResponse> response = storageDeviceService.getNvmeStorageDevicesByServerId(serverId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/server/{serverId}/failed")
    @Operation(summary = "获取服务器故障设备列表", description = "根据服务器ID获取故障设备列表")
    public ResponseEntity<List<StorageDeviceResponse>> getFailedStorageDevicesByServerId(
            @Parameter(description = "服务器ID") @PathVariable Long serverId) {
        List<StorageDeviceResponse> response = storageDeviceService.getFailedStorageDevicesByServerId(serverId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/server/{serverId}/available-capacity/{capacity}")
    @Operation(summary = "根据服务器ID和可用容量获取设备列表", description = "根据服务器ID获取可用容量大于指定值的设备列表")
    public ResponseEntity<List<StorageDeviceResponse>> getStorageDevicesByServerIdAndAvailableCapacityGreaterThan(
            @Parameter(description = "服务器ID") @PathVariable Long serverId,
            @Parameter(description = "容量阈值(GB)") @PathVariable Long capacity) {
        List<StorageDeviceResponse> response = storageDeviceService.getStorageDevicesByServerIdAndAvailableCapacityGreaterThan(serverId, capacity);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/server/{serverId}/total-capacity/{capacity}")
    @Operation(summary = "根据服务器ID和总容量获取设备列表", description = "根据服务器ID获取总容量大于指定值的设备列表")
    public ResponseEntity<List<StorageDeviceResponse>> getStorageDevicesByServerIdAndTotalCapacityGreaterThan(
            @Parameter(description = "服务器ID") @PathVariable Long serverId,
            @Parameter(description = "容量阈值(GB)") @PathVariable Long capacity) {
        List<StorageDeviceResponse> response = storageDeviceService.getStorageDevicesByServerIdAndTotalCapacityGreaterThan(serverId, capacity);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/server/{serverId}/usage-gt/{percentage}")
    @Operation(summary = "根据服务器ID和使用率获取设备列表", description = "根据服务器ID获取使用率大于指定值的设备列表")
    public ResponseEntity<List<StorageDeviceResponse>> getStorageDevicesByServerIdAndUsagePercentageGreaterThan(
            @Parameter(description = "服务器ID") @PathVariable Long serverId,
            @Parameter(description = "使用率阈值(%)") @PathVariable Double percentage) {
        List<StorageDeviceResponse> response = storageDeviceService.getStorageDevicesByServerIdAndUsagePercentageGreaterThan(serverId, percentage);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/server/{serverId}/usage-lt/{percentage}")
    @Operation(summary = "根据服务器ID和使用率获取设备列表", description = "根据服务器ID获取使用率小于指定值的设备列表")
    public ResponseEntity<List<StorageDeviceResponse>> getStorageDevicesByServerIdAndUsagePercentageLessThan(
            @Parameter(description = "服务器ID") @PathVariable Long serverId,
            @Parameter(description = "使用率阈值(%)") @PathVariable Double percentage) {
        List<StorageDeviceResponse> response = storageDeviceService.getStorageDevicesByServerIdAndUsagePercentageLessThan(serverId, percentage);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "分页查询存储设备", description = "分页查询存储设备列表")
    public ResponseEntity<StorageDeviceListResponse> getStorageDeviceList(
            @Parameter(description = "服务器ID") @RequestParam(required = false) Long serverId,
            @Parameter(description = "存储设备类型") @RequestParam(required = false) StorageDevice.StorageDeviceType type,
            @Parameter(description = "存储设备状态") @RequestParam(required = false) StorageDevice.StorageDeviceStatus status,
            @Parameter(description = "名称关键词") @RequestParam(required = false) String name,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size) {
        StorageDeviceListResponse response = storageDeviceService.getStorageDeviceList(serverId, type, status, name, page, size);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/scan/{serverId}")
    @Operation(summary = "扫描服务器存储设备", description = "扫描指定服务器上的存储设备")
    public ResponseEntity<List<StorageDeviceResponse>> scanStorageDevices(
            @Parameter(description = "服务器ID") @PathVariable Long serverId) {
        List<StorageDeviceResponse> response = storageDeviceService.scanStorageDevices(serverId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/refresh")
    @Operation(summary = "刷新存储设备信息", description = "刷新指定存储设备的信息")
    public ResponseEntity<StorageDeviceResponse> refreshStorageDevice(
            @Parameter(description = "存储设备ID") @PathVariable Long id) {
        StorageDeviceResponse response = storageDeviceService.refreshStorageDevice(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/smart")
    @Operation(summary = "获取存储设备SMART信息", description = "获取指定存储设备的SMART信息")
    public ResponseEntity<String> getStorageDeviceSmartInfo(
            @Parameter(description = "存储设备ID") @PathVariable Long id) {
        String response = storageDeviceService.getStorageDeviceSmartInfo(id);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/performance-test")
    @Operation(summary = "测试存储设备性能", description = "测试指定存储设备的性能")
    public ResponseEntity<String> testStorageDevicePerformance(
            @Parameter(description = "存储设备ID") @PathVariable Long id) {
        String response = storageDeviceService.testStorageDevicePerformance(id);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/format")
    @Operation(summary = "格式化存储设备", description = "格式化指定的存储设备")
    public ResponseEntity<String> formatStorageDevice(
            @Parameter(description = "存储设备ID") @PathVariable Long id,
            @Parameter(description = "文件系统类型") @RequestParam String fileSystem) {
        String response = storageDeviceService.formatStorageDevice(id, fileSystem);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/wipe")
    @Operation(summary = "擦除存储设备", description = "擦除指定的存储设备")
    public ResponseEntity<String> wipeStorageDevice(
            @Parameter(description = "存储设备ID") @PathVariable Long id,
            @Parameter(description = "是否强制擦除") @RequestParam(defaultValue = "false") Boolean force) {
        String response = storageDeviceService.wipeStorageDevice(id, force);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/types")
    @Operation(summary = "获取存储设备类型列表", description = "获取所有支持的存储设备类型")
    public ResponseEntity<List<StorageDevice.StorageDeviceType>> getStorageDeviceTypes() {
        List<StorageDevice.StorageDeviceType> response = storageDeviceService.getStorageDeviceTypes();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/statuses")
    @Operation(summary = "获取存储设备状态列表", description = "获取所有支持的存储设备状态")
    public ResponseEntity<List<StorageDevice.StorageDeviceStatus>> getStorageDeviceStatuses() {
        List<StorageDevice.StorageDeviceStatus> response = storageDeviceService.getStorageDeviceStatuses();
        return ResponseEntity.ok(response);
    }
}