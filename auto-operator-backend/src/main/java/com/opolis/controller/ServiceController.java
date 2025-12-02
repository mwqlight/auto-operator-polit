package com.opolis.controller;

import com.opolis.dto.response.ServiceListResponse;
import com.opolis.dto.response.ServiceResponse;
import com.opolis.entity.Service;
import com.opolis.service.ServiceService;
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
 * 服务控制器
 */
@RestController
@RequestMapping("/api/v1/services")
@Tag(name = "服务管理", description = "服务的增删改查和操作管理")
public class ServiceController {

    @Autowired
    private ServiceService serviceService;

    /**
     * 创建服务
     */
    @PostMapping
    @Operation(summary = "创建服务", description = "创建一个新的服务记录")
    public ResponseEntity<Service> create(@Valid @RequestBody Service service) {
        Service created = serviceService.create(service);
        return ResponseEntity.ok(created);
    }

    /**
     * 更新服务
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新服务", description = "更新指定ID的服务信息")
    public ResponseEntity<Service> update(
            @Parameter(description = "服务ID") @PathVariable Long id,
            @Valid @RequestBody Service service) {
        Service updated = serviceService.update(id, service);
        return ResponseEntity.ok(updated);
    }

    /**
     * 删除服务
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除服务", description = "删除指定ID的服务")
    public ResponseEntity<Void> delete(@Parameter(description = "服务ID") @PathVariable Long id) {
        serviceService.delete(id);
        return ResponseEntity.ok().build();
    }

    /**
     * 根据ID查询服务
     */
    @GetMapping("/{id}")
    @Operation(summary = "查询服务", description = "根据ID查询服务详细信息")
    public ResponseEntity<ServiceResponse> getById(@Parameter(description = "服务ID") @PathVariable Long id) {
        ServiceResponse response = serviceService.getServiceResponse(id);
        return ResponseEntity.ok(response);
    }

    /**
     * 根据名称查询服务
     */
    @GetMapping("/name/{name}")
    @Operation(summary = "根据名称查询服务", description = "根据名称查询服务信息")
    public ResponseEntity<Service> getByName(@Parameter(description = "服务名称") @PathVariable String name) {
        return serviceService.findByName(name)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * 根据操作系统ID查询服务列表
     */
    @GetMapping("/os/{osId}")
    @Operation(summary = "查询操作系统服务", description = "根据操作系统ID查询服务列表")
    public ResponseEntity<List<Service>> getByOsId(@Parameter(description = "操作系统ID") @PathVariable Long osId) {
        List<Service> services = serviceService.findByOsId(osId);
        return ResponseEntity.ok(services);
    }

    /**
     * 根据服务器ID查询服务列表
     */
    @GetMapping("/server/{serverId}")
    @Operation(summary = "查询服务器服务", description = "根据服务器ID查询服务列表")
    public ResponseEntity<List<Service>> getByServerId(@Parameter(description = "服务器ID") @PathVariable Long serverId) {
        List<Service> services = serviceService.findByServerId(serverId);
        return ResponseEntity.ok(services);
    }

    /**
     * 分页查询服务
     */
    @GetMapping
    @Operation(summary = "分页查询服务", description = "根据条件分页查询服务列表")
    public ResponseEntity<ServiceListResponse> getServices(
            @Parameter(description = "服务器ID") @RequestParam(required = false) Long serverId,
            @Parameter(description = "操作系统ID") @RequestParam(required = false) Long osId,
            @Parameter(description = "名称") @RequestParam(required = false) String name,
            @Parameter(description = "服务类型") @RequestParam(required = false) Service.ServiceType serviceType,
            @Parameter(description = "状态") @RequestParam(required = false) Service.ServiceStatus status,
            @Parameter(description = "端口") @RequestParam(required = false) Integer port,
            @Parameter(description = "协议") @RequestParam(required = false) String protocol,
            @Parameter(description = "健康状态") @RequestParam(required = false) Service.HealthStatus healthStatus,
            @Parameter(description = "标签") @RequestParam(required = false) String tags,
            @Parameter(description = "页码，从0开始") @RequestParam(defaultValue = "0") Integer page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "排序字段") @RequestParam(defaultValue = "id") String sortBy,
            @Parameter(description = "排序方向") @RequestParam(defaultValue = "desc") String sortDir) {

        Sort.Direction direction = "desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

        ServiceListResponse response = serviceService.getServiceList(
                serverId, osId, name, serviceType, status, port, protocol, healthStatus, page, size);

        return ResponseEntity.ok(response);
    }

    /**
     * 安装服务
     */
    @PostMapping("/{id}/install")
    @Operation(summary = "安装服务", description = "安装服务")
    public ResponseEntity<Long> install(
            @Parameter(description = "服务ID") @PathVariable Long id,
            @RequestBody Map<String, Object> installConfig) {
        Long taskId = serviceService.install(serviceService.findById(id).orElseThrow());
        return ResponseEntity.ok(taskId);
    }

    /**
     * 更新服务
     */
    @PostMapping("/{id}/update")
    @Operation(summary = "更新服务", description = "更新服务")
    public ResponseEntity<Long> update(
            @Parameter(description = "服务ID") @PathVariable Long id,
            @RequestBody Map<String, Object> updateConfig) {
        Long taskId = serviceService.updateService(id);
        return ResponseEntity.ok(taskId);
    }

    /**
     * 配置服务
     */
    @PostMapping("/{id}/configure")
    @Operation(summary = "配置服务", description = "配置服务")
    public ResponseEntity<Long> configure(
            @Parameter(description = "服务ID") @PathVariable Long id,
            @RequestBody Map<String, Object> configuration) {
        Long taskId = serviceService.configure(id, configuration);
        return ResponseEntity.ok(taskId);
    }

    /**
     * 启动服务
     */
    @PostMapping("/{id}/start")
    @Operation(summary = "启动服务", description = "启动服务")
    public ResponseEntity<Long> start(@Parameter(description = "服务ID") @PathVariable Long id) {
        Long taskId = serviceService.start(id);
        return ResponseEntity.ok(taskId);
    }

    /**
     * 停止服务
     */
    @PostMapping("/{id}/stop")
    @Operation(summary = "停止服务", description = "停止服务")
    public ResponseEntity<Long> stop(@Parameter(description = "服务ID") @PathVariable Long id) {
        Long taskId = serviceService.stop(id);
        return ResponseEntity.ok(taskId);
    }

    /**
     * 重启服务
     */
    @PostMapping("/{id}/restart")
    @Operation(summary = "重启服务", description = "重启服务")
    public ResponseEntity<Long> restart(@Parameter(description = "服务ID") @PathVariable Long id) {
        Long taskId = serviceService.restart(id);
        return ResponseEntity.ok(taskId);
    }

    /**
     * 卸载服务
     */
    @PostMapping("/{id}/uninstall")
    @Operation(summary = "卸载服务", description = "卸载服务")
    public ResponseEntity<Long> uninstall(@Parameter(description = "服务ID") @PathVariable Long id) {
        Long taskId = serviceService.uninstall(id);
        return ResponseEntity.ok(taskId);
    }

    /**
     * 扫描服务
     */
    @PostMapping("/os/{osId}/scan")
    @Operation(summary = "扫描服务", description = "扫描操作系统上的服务")
    public ResponseEntity<List<Service>> scan(
            @Parameter(description = "操作系统ID") @PathVariable Long osId) {
        List<Service> services = serviceService.scan(osId);
        return ResponseEntity.ok(services);
    }

    /**
     * 刷新服务信息
     */
    @PostMapping("/{id}/refresh")
    @Operation(summary = "刷新服务信息", description = "刷新服务信息")
    public ResponseEntity<Service> refresh(@Parameter(description = "服务ID") @PathVariable Long id) {
        Service service = serviceService.refresh(id);
        return ResponseEntity.ok(service);
    }

    /**
     * 获取服务性能指标
     */
    @GetMapping("/{id}/performance")
    @Operation(summary = "获取性能指标", description = "获取服务性能指标")
    public ResponseEntity<Map<String, Object>> getPerformanceMetrics(
            @Parameter(description = "服务ID") @PathVariable Long id) {
        Map<String, Object> metrics = serviceService.getPerformanceMetrics(id);
        return ResponseEntity.ok(metrics);
    }

    /**
     * 获取服务资源使用情况
     */
    @GetMapping("/{id}/resources")
    @Operation(summary = "获取资源使用情况", description = "获取服务资源使用情况")
    public ResponseEntity<Map<String, Object>> getResourceUsage(
            @Parameter(description = "服务ID") @PathVariable Long id) {
        Map<String, Object> resources = serviceService.getResourceUsage(id);
        return ResponseEntity.ok(resources);
    }

    /**
     * 获取服务日志
     */
    @GetMapping("/{id}/logs")
    @Operation(summary = "获取服务日志", description = "获取服务日志")
    public ResponseEntity<String> getLogs(
            @Parameter(description = "服务ID") @PathVariable Long id,
            @Parameter(description = "日志行数") @RequestParam(defaultValue = "100") Integer lines) {
        String logs = serviceService.getLogs(id, lines);
        return ResponseEntity.ok(logs);
    }

    /**
     * 获取服务配置
     */
    @GetMapping("/{id}/configuration")
    @Operation(summary = "获取服务配置", description = "获取服务配置")
    public ResponseEntity<Map<String, Object>> getConfiguration(
            @Parameter(description = "服务ID") @PathVariable Long id) {
        Map<String, Object> configuration = serviceService.getConfiguration(id);
        return ResponseEntity.ok(configuration);
    }

    /**
     * 更新服务配置
     */
    @PutMapping("/{id}/configuration")
    @Operation(summary = "更新服务配置", description = "更新服务配置")
    public ResponseEntity<Boolean> updateConfiguration(
            @Parameter(description = "服务ID") @PathVariable Long id,
            @RequestBody Map<String, Object> configuration) {
        boolean result = serviceService.updateConfiguration(id, configuration);
        return ResponseEntity.ok(result);
    }

    /**
     * 获取服务依赖关系
     */
    @GetMapping("/{id}/dependencies")
    @Operation(summary = "获取服务依赖关系", description = "获取服务依赖关系")
    public ResponseEntity<Map<String, Object>> getDependencies(
            @Parameter(description = "服务ID") @PathVariable Long id) {
        Map<String, Object> dependencies = serviceService.getDependencies(id);
        return ResponseEntity.ok(dependencies);
    }

    /**
     * 添加服务依赖
     */
    @PostMapping("/{id}/dependencies")
    @Operation(summary = "添加服务依赖", description = "添加服务依赖")
    public ResponseEntity<Boolean> addDependencies(
            @Parameter(description = "服务ID") @PathVariable Long id,
            @RequestBody List<Long> dependencies) {
        boolean result = serviceService.addDependencies(id, dependencies);
        return ResponseEntity.ok(result);
    }

    /**
     * 移除服务依赖
     */
    @DeleteMapping("/{id}/dependencies")
    @Operation(summary = "移除服务依赖", description = "移除服务依赖")
    public ResponseEntity<Boolean> removeDependencies(
            @Parameter(description = "服务ID") @PathVariable Long id,
            @RequestBody List<Long> dependencies) {
        boolean result = serviceService.removeDependencies(id, dependencies);
        return ResponseEntity.ok(result);
    }

    /**
     * 执行健康检查
     */
    @PostMapping("/{id}/health-check")
    @Operation(summary = "执行健康检查", description = "执行服务健康检查")
    public ResponseEntity<Map<String, Object>> healthCheck(
            @Parameter(description = "服务ID") @PathVariable Long id) {
        Map<String, Object> result = serviceService.healthCheck(id);
        return ResponseEntity.ok(result);
    }

    /**
     * 备份服务
     */
    @PostMapping("/{id}/backup")
    @Operation(summary = "备份服务", description = "备份服务")
    public ResponseEntity<Long> backup(@Parameter(description = "服务ID") @PathVariable Long id) {
        Long taskId = serviceService.backup(id);
        return ResponseEntity.ok(taskId);
    }

    /**
     * 恢复服务
     */
    @PostMapping("/{id}/restore")
    @Operation(summary = "恢复服务", description = "恢复服务")
    public ResponseEntity<Long> restore(
            @Parameter(description = "服务ID") @PathVariable Long id,
            @RequestBody Map<String, Long> backupInfo) {
        Long backupId = backupInfo.get("backupId");
        Long taskId = serviceService.restore(id, backupId);
        return ResponseEntity.ok(taskId);
    }

    /**
     * 获取服务统计信息
     */
    @GetMapping("/statistics")
    @Operation(summary = "获取统计信息", description = "获取服务统计信息")
    public ResponseEntity<Map<String, Object>> getStatistics() {
        Map<String, Object> statistics = serviceService.getStatistics();
        return ResponseEntity.ok(statistics);
    }
}