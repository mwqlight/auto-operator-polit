package com.opolis.service;

import com.opolis.dto.response.ServiceListResponse;
import com.opolis.dto.response.ServiceResponse;
import com.opolis.entity.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 服务服务接口
 */
public interface ServiceService {

    /**
     * 创建服务
     *
     * @param service 服务信息
     * @return 创建的服务
     */
    Service create(Service service);

    /**
     * 更新服务
     *
     * @param id      服务ID
     * @param service 服务信息
     * @return 更新后的服务
     */
    Service update(Long id, Service service);

    /**
     * 删除服务
     *
     * @param id 服务ID
     */
    void delete(Long id);

    /**
     * 根据ID查询服务
     *
     * @param id 服务ID
     * @return 服务
     */
    Optional<Service> findById(Long id);

    /**
     * 根据名称查询服务
     *
     * @param name 服务名称
     * @return 服务
     */
    Optional<Service> findByName(String name);

    /**
     * 根据操作系统ID查询服务列表
     *
     * @param osId 操作系统ID
     * @return 服务列表
     */
    List<Service> findByOsId(Long osId);

    /**
     * 根据服务器ID查询服务列表
     *
     * @param serverId 服务器ID
     * @return 服务列表
     */
    List<Service> findByServerId(Long serverId);

    /**
     * 根据多条件分页查询服务
     *
     * @param serverId     服务器ID
     * @param osId         操作系统ID
     * @param name         名称
     * @param serviceType  服务类型
     * @param status       状态
     * @param port         端口
     * @param protocol     协议
     * @param healthStatus 健康状态
     * @param pageable     分页参数
     * @return 服务分页列表
     */
    Page<Service> findByConditions(Long serverId, Long osId, String name, Service.ServiceType serviceType,
                                   Service.ServiceStatus status, Integer port, String protocol,
                                   Service.HealthStatus healthStatus, Pageable pageable);

    /**
     * 获取服务列表响应
     *
     * @param serverId     服务器ID
     * @param osId         操作系统ID
     * @param name         名称
     * @param serviceType  服务类型
     * @param status       状态
     * @param port         端口
     * @param protocol     协议
     * @param healthStatus 健康状态
     * @param page         页码
     * @param size         每页大小
     * @return 服务列表响应
     */
    ServiceListResponse getServiceList(Long serverId, Long osId, String name, Service.ServiceType serviceType,
                                        Service.ServiceStatus status, Integer port, String protocol,
                                        Service.HealthStatus healthStatus, Integer page, Integer size);

    /**
     * 获取服务响应
     *
     * @param id 服务ID
     * @return 服务响应
     */
    ServiceResponse getServiceResponse(Long id);

    /**
     * 安装服务
     *
     * @param service 服务信息
     * @return 安装任务ID
     */
    Long install(Service service);

    /**
     * 更新服务
     *
     * @param id 服务ID
     * @return 更新任务ID
     */
    Long updateService(Long id);

    /**
     * 配置服务
     *
     * @param id           服务ID
     * @param configuration 配置信息
     * @return 配置任务ID
     */
    Long configure(Long id, Map<String, Object> configuration);

    /**
     * 启动服务
     *
     * @param id 服务ID
     * @return 启动任务ID
     */
    Long start(Long id);

    /**
     * 停止服务
     *
     * @param id 服务ID
     * @return 停止任务ID
     */
    Long stop(Long id);

    /**
     * 重启服务
     *
     * @param id 服务ID
     * @return 重启任务ID
     */
    Long restart(Long id);

    /**
     * 卸载服务
     *
     * @param id 服务ID
     * @return 卸载任务ID
     */
    Long uninstall(Long id);

    /**
     * 扫描服务
     *
     * @param osId 操作系统ID
     * @return 扫描结果
     */
    List<Service> scan(Long osId);

    /**
     * 刷新服务信息
     *
     * @param id 服务ID
     * @return 刷新后的服务
     */
    Service refresh(Long id);

    /**
     * 获取服务性能指标
     *
     * @param id 服务ID
     * @return 性能指标
     */
    Map<String, Object> getPerformanceMetrics(Long id);

    /**
     * 获取服务资源使用情况
     *
     * @param id 服务ID
     * @return 资源使用情况
     */
    Map<String, Object> getResourceUsage(Long id);

    /**
     * 获取服务日志
     *
     * @param id    服务ID
     * @param lines 日志行数
     * @return 日志内容
     */
    String getLogs(Long id, Integer lines);

    /**
     * 获取服务配置
     *
     * @param id 服务ID
     * @return 配置内容
     */
    Map<String, Object> getConfiguration(Long id);

    /**
     * 更新服务配置
     *
     * @param id           服务ID
     * @param configuration 配置信息
     * @return 操作结果
     */
    boolean updateConfiguration(Long id, Map<String, Object> configuration);

    /**
     * 获取服务依赖关系
     *
     * @param id 服务ID
     * @return 依赖关系
     */
    Map<String, Object> getDependencies(Long id);

    /**
     * 添加服务依赖
     *
     * @param id          服务ID
     * @param dependencies 依赖服务ID列表
     * @return 操作结果
     */
    boolean addDependencies(Long id, List<Long> dependencies);

    /**
     * 移除服务依赖
     *
     * @param id          服务ID
     * @param dependencies 依赖服务ID列表
     * @return 操作结果
     */
    boolean removeDependencies(Long id, List<Long> dependencies);

    /**
     * 执行健康检查
     *
     * @param id 服务ID
     * @return 健康检查结果
     */
    Map<String, Object> healthCheck(Long id);

    /**
     * 备份服务
     *
     * @param id 服务ID
     * @return 备份任务ID
     */
    Long backup(Long id);

    /**
     * 恢复服务
     *
     * @param id       服务ID
     * @param backupId 备份ID
     * @return 恢复任务ID
     */
    Long restore(Long id, Long backupId);

    /**
     * 获取服务统计信息
     *
     * @return 统计信息
     */
    Map<String, Object> getStatistics();

    /**
     * 检查服务名称是否存在
     *
     * @param name      服务名称
     * @param osId      操作系统ID
     * @param excludeId 排除的ID
     * @return 是否存在
     */
    boolean existsByNameAndOsId(String name, Long osId, Long excludeId);

    /**
     * 检查端口是否被占用
     *
     * @param port      端口号
     * @param protocol  协议
     * @param osId      操作系统ID
     * @param excludeId 排除的ID
     * @return 是否被占用
     */
    boolean existsPortAndProtocol(Integer port, String protocol, Long osId, Long excludeId);

    /**
     * 根据依赖关系查询服务列表
     *
     * @param dependencyId 依赖服务ID
     * @return 服务列表
     */
    List<Service> findByDependency(Long dependencyId);
}