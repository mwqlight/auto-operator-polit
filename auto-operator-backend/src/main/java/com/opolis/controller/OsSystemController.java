package com.opolis.controller;

import com.opolis.dto.response.OsSystemListResponse;
import com.opolis.dto.response.OsSystemResponse;
import com.opolis.entity.OsSystem;
import com.opolis.service.OsSystemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 操作系统控制器
 */
@RestController
@RequestMapping("/api/v1/os-systems")
@Tag(name = "操作系统管理", description = "操作系统的增删改查和操作管理")
public class OsSystemController {

    @Autowired
    private OsSystemService osSystemService;

    /**
     * 创建操作系统
     */
    @PostMapping
    @Operation(summary = "创建操作系统", description = "创建一个新的操作系统记录")
    public ResponseEntity<OsSystem> create(@Valid @RequestBody OsSystem osSystem) {
        OsSystem created = osSystemService.create(osSystem);
        return ResponseEntity.ok(created);
    }

    /**
     * 更新操作系统
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新操作系统", description = "更新指定ID的操作系统信息")
    public ResponseEntity<OsSystem> update(
            @Parameter(description = "操作系统ID") @PathVariable Long id,
            @Valid @RequestBody OsSystem osSystem) {
        OsSystem updated = osSystemService.update(id, osSystem);
        return ResponseEntity.ok(updated);
    }

    /**
     * 删除操作系统
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除操作系统", description = "删除指定ID的操作系统")
    public ResponseEntity<Void> delete(@Parameter(description = "操作系统ID") @PathVariable Long id) {
        osSystemService.delete(id);
        return ResponseEntity.ok().build();
    }

    /**
     * 根据ID查询操作系统
     */
    @GetMapping("/{id}")
    @Operation(summary = "查询操作系统", description = "根据ID查询操作系统详细信息")
    public ResponseEntity<OsSystemResponse> getById(@Parameter(description = "操作系统ID") @PathVariable Long id) {
        OsSystemResponse response = osSystemService.getOsSystemResponse(id);
        return ResponseEntity.ok(response);
    }

    /**
     * 根据名称查询操作系统
     */
    @GetMapping("/name/{name}")
    @Operation(summary = "根据名称查询操作系统", description = "根据名称查询操作系统信息")
    public ResponseEntity<OsSystem> getByName(@Parameter(description = "操作系统名称") @PathVariable String name) {
        return osSystemService.findByName(name)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * 根据服务器ID查询操作系统列表
     */
    @GetMapping("/server/{serverId}")
    @Operation(summary = "查询服务器操作系统", description = "根据服务器ID查询操作系统列表")
    public ResponseEntity<List<OsSystem>> getByServerId(@Parameter(description = "服务器ID") @PathVariable Long serverId) {
        List<OsSystem> osSystems = osSystemService.findByServerId(serverId);
        return ResponseEntity.ok(osSystems);
    }

    /**
     * 分页查询操作系统
     */
    @GetMapping
    @Operation(summary = "分页查询操作系统", description = "根据条件分页查询操作系统列表")
    public ResponseEntity<OsSystemListResponse> getOsSystems(
            @Parameter(description = "服务器ID") @RequestParam(required = false) Long serverId,
            @Parameter(description = "名称") @RequestParam(required = false) String name,
            @Parameter(description = "操作系统类型") @RequestParam(required = false) OsSystem.OsType osType,
            @Parameter(description = "架构") @RequestParam(required = false) OsSystem.OsArchitecture architecture,
            @Parameter(description = "版本") @RequestParam(required = false) String version,
            @Parameter(description = "主机名") @RequestParam(required = false) String hostname,
            @Parameter(description = "IP地址") @RequestParam(required = false) String ipAddress,
            @Parameter(description = "状态") @RequestParam(required = false) OsSystem.OsStatus status,
            @Parameter(description = "标签") @RequestParam(required = false) String tags,
            @Parameter(description = "页码，从0开始") @RequestParam(defaultValue = "0") Integer page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "排序字段") @RequestParam(defaultValue = "id") String sortBy,
            @Parameter(description = "排序方向") @RequestParam(defaultValue = "desc") String sortDir) {

        Sort.Direction direction = "desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

        OsSystemListResponse response = osSystemService.getOsSystemList(
                serverId, name, osType, architecture, version, hostname, ipAddress, status, tags, page, size);

        return ResponseEntity.ok(response);
    }

    /**
     * 安装操作系统
     */
    @PostMapping("/{id}/install")
    @Operation(summary = "安装操作系统", description = "在指定服务器上安装操作系统")
    public ResponseEntity<Long> install(
            @Parameter(description = "操作系统ID") @PathVariable Long id,
            @RequestBody Map<String, Object> installConfig) {
        Long taskId = osSystemService.install(id, installConfig);
        return ResponseEntity.ok(taskId);
    }

    /**
     * 更新操作系统
     */
    @PostMapping("/{id}/update")
    @Operation(summary = "更新操作系统", description = "更新操作系统")
    public ResponseEntity<Long> update(
            @Parameter(description = "操作系统ID") @PathVariable Long id,
            @RequestBody Map<String, Object> updateConfig) {
        Long taskId = osSystemService.updateSystem(id, updateConfig);
        return ResponseEntity.ok(taskId);
    }

    /**
     * 配置操作系统
     */
    @PostMapping("/{id}/configure")
    @Operation(summary = "配置操作系统", description = "配置操作系统")
    public ResponseEntity<Long> configure(
            @Parameter(description = "操作系统ID") @PathVariable Long id,
            @RequestBody Map<String, Object> configuration) {
        Long taskId = osSystemService.configure(id, configuration);
        return ResponseEntity.ok(taskId);
    }

    /**
     * 启动操作系统
     */
    @PostMapping("/{id}/start")
    @Operation(summary = "启动操作系统", description = "启动操作系统")
    public ResponseEntity<Long> start(@Parameter(description = "操作系统ID") @PathVariable Long id) {
        Long taskId = osSystemService.start(id);
        return ResponseEntity.ok(taskId);
    }

    /**
     * 停止操作系统
     */
    @PostMapping("/{id}/stop")
    @Operation(summary = "停止操作系统", description = "停止操作系统")
    public ResponseEntity<Long> stop(@Parameter(description = "操作系统ID") @PathVariable Long id) {
        Long taskId = osSystemService.stop(id);
        return ResponseEntity.ok(taskId);
    }

    /**
     * 重启操作系统
     */
    @PostMapping("/{id}/restart")
    @Operation(summary = "重启操作系统", description = "重启操作系统")
    public ResponseEntity<Long> restart(@Parameter(description = "操作系统ID") @PathVariable Long id) {
        Long taskId = osSystemService.restart(id);
        return ResponseEntity.ok(taskId);
    }

    /**
     * 获取操作系统性能指标
     */
    @GetMapping("/{id}/performance")
    @Operation(summary = "获取性能指标", description = "获取操作系统性能指标")
    public ResponseEntity<Map<String, Object>> getPerformanceMetrics(
            @Parameter(description = "操作系统ID") @PathVariable Long id) {
        Map<String, Object> metrics = osSystemService.getPerformanceMetrics(id);
        return ResponseEntity.ok(metrics);
    }

    /**
     * 获取操作系统资源使用情况
     */
    @GetMapping("/{id}/resources")
    @Operation(summary = "获取资源使用情况", description = "获取操作系统资源使用情况")
    public ResponseEntity<Map<String, Object>> getResourceUsage(
            @Parameter(description = "操作系统ID") @PathVariable Long id) {
        Map<String, Object> resources = osSystemService.getResourceUsage(id);
        return ResponseEntity.ok(resources);
    }

    /**
     * 获取操作系统网络配置
     */
    @GetMapping("/{id}/network")
    @Operation(summary = "获取网络配置", description = "获取操作系统网络配置")
    public ResponseEntity<Map<String, Object>> getNetworkConfig(
            @Parameter(description = "操作系统ID") @PathVariable Long id) {
        Map<String, Object> networkConfig = osSystemService.getNetworkConfig(id);
        return ResponseEntity.ok(networkConfig);
    }

    /**
     * 更新网络配置
     */
    @PutMapping("/{id}/network")
    @Operation(summary = "更新网络配置", description = "更新操作系统网络配置")
    public ResponseEntity<Boolean> updateNetworkConfig(
            @Parameter(description = "操作系统ID") @PathVariable Long id,
            @RequestBody Map<String, Object> networkConfig) {
        boolean result = osSystemService.updateNetworkConfig(id, networkConfig);
        return ResponseEntity.ok(result);
    }

    /**
     * 安装软件包
     */
    @PostMapping("/{id}/packages/install")
    @Operation(summary = "安装软件包", description = "在操作系统上安装软件包")
    public ResponseEntity<Long> installPackages(
            @Parameter(description = "操作系统ID") @PathVariable Long id,
            @RequestBody List<String> packages) {
        Long taskId = osSystemService.installPackages(id, packages);
        return ResponseEntity.ok(taskId);
    }

    /**
     * 卸载软件包
     */
    @PostMapping("/{id}/packages/uninstall")
    @Operation(summary = "卸载软件包", description = "在操作系统上卸载软件包")
    public ResponseEntity<Long> uninstallPackages(
            @Parameter(description = "操作系统ID") @PathVariable Long id,
            @RequestBody List<String> packages) {
        Long taskId = osSystemService.uninstallPackages(id, packages);
        return ResponseEntity.ok(taskId);
    }

    /**
     * 更新软件包
     */
    @PostMapping("/{id}/packages/update")
    @Operation(summary = "更新软件包", description = "在操作系统上更新软件包")
    public ResponseEntity<Long> updatePackages(
            @Parameter(description = "操作系统ID") @PathVariable Long id,
            @RequestBody List<String> packages) {
        Long taskId = osSystemService.updatePackages(id, packages);
        return ResponseEntity.ok(taskId);
    }

    /**
     * 上传文件
     */
    @PostMapping("/{id}/files/upload")
    @Operation(summary = "上传文件", description = "上传文件到操作系统")
    public ResponseEntity<Long> uploadFile(
            @Parameter(description = "操作系统ID") @PathVariable Long id,
            @RequestBody Map<String, Object> fileInfo) {
        Long taskId = osSystemService.uploadFile(id, fileInfo);
        return ResponseEntity.ok(taskId);
    }

    /**
     * 下载文件
     */
    @PostMapping("/{id}/files/download")
    @Operation(summary = "下载文件", description = "从操作系统下载文件")
    public ResponseEntity<Long> downloadFile(
            @Parameter(description = "操作系统ID") @PathVariable Long id,
            @RequestBody Map<String, String> fileInfo) {
        Long taskId = osSystemService.downloadFile(id, fileInfo);
        return ResponseEntity.ok(taskId);
    }

    /**
     * 获取操作系统统计信息
     */
    @GetMapping("/statistics")
    @Operation(summary = "获取统计信息", description = "获取操作系统统计信息")
    public ResponseEntity<Map<String, Object>> getStatistics() {
        Map<String, Object> statistics = osSystemService.getStatistics();
        return ResponseEntity.ok(statistics);
    }
}