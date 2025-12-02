package com.opolis.repository;

import com.opolis.entity.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 服务数据访问接口
 */
@Repository
public interface ServiceRepository extends JpaRepository<Service, Long> {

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
     * 根据操作系统ID和状态查询服务列表
     *
     * @param osId   操作系统ID
     * @param status 状态
     * @return 服务列表
     */
    List<Service> findByOsIdAndStatus(Long osId, Service.ServiceStatus status);

    /**
     * 根据服务器ID查询服务列表
     *
     * @param serverId 服务器ID
     * @return 服务列表
     */
    List<Service> findByServerId(Long serverId);

    /**
     * 根据服务器ID和状态查询服务列表
     *
     * @param serverId 服务器ID
     * @param status    状态
     * @return 服务列表
     */
    List<Service> findByServerIdAndStatus(Long serverId, Service.ServiceStatus status);

    /**
     * 根据类型查询服务列表
     *
     * @param serviceType 服务类型
     * @return 服务列表
     */
    List<Service> findByServiceType(Service.ServiceType serviceType);

    /**
     * 根据类型和状态查询服务列表
     *
     * @param serviceType 服务类型
     * @param status      状态
     * @return 服务列表
     */
    List<Service> findByServiceTypeAndStatus(Service.ServiceType serviceType, Service.ServiceStatus status);

    /**
     * 根据端口查询服务列表
     *
     * @param port 端口号
     * @return 服务列表
     */
    List<Service> findByPort(Integer port);

    /**
     * 根据进程ID查询服务
     *
     * @param processId 进程ID
     * @return 服务
     */
    Optional<Service> findByProcessId(Integer processId);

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
    @Query("SELECT s FROM Service s WHERE " +
           "(:serverId IS NULL OR s.serverId = :serverId) AND " +
           "(:osId IS NULL OR s.osId = :osId) AND " +
           "(:name IS NULL OR s.name LIKE %:name%) AND " +
           "(:serviceType IS NULL OR s.serviceType = :serviceType) AND " +
           "(:status IS NULL OR s.status = :status) AND " +
           "(:port IS NULL OR s.port = :port) AND " +
           "(:protocol IS NULL OR s.protocol = :protocol) AND " +
           "(:healthStatus IS NULL OR s.healthStatus = :healthStatus)")
    Page<Service> findByConditions(@Param("serverId") Long serverId,
                                   @Param("osId") Long osId,
                                   @Param("name") String name,
                                   @Param("serviceType") Service.ServiceType serviceType,
                                   @Param("status") Service.ServiceStatus status,
                                   @Param("port") Integer port,
                                   @Param("protocol") String protocol,
                                   @Param("healthStatus") Service.HealthStatus healthStatus,
                                   Pageable pageable);

    /**
     * 根据标签查询服务列表
     *
     * @param tag 标签
     * @return 服务列表
     */
    @Query("SELECT s FROM Service s WHERE s.tags LIKE %:tag%")
    List<Service> findByTag(@Param("tag") String tag);

    /**
     * 根据状态统计服务数量
     *
     * @return 状态统计结果
     */
    @Query("SELECT s.status, COUNT(s) FROM Service s GROUP BY s.status")
    List<Object[]> countByStatus();

    /**
     * 根据类型统计服务数量
     *
     * @return 类型统计结果
     */
    @Query("SELECT s.serviceType, COUNT(s) FROM Service s GROUP BY s.serviceType")
    List<Object[]> countByServiceType();

    /**
     * 根据健康状态统计服务数量
     *
     * @return 健康状态统计结果
     */
    @Query("SELECT s.healthStatus, COUNT(s) FROM Service s GROUP BY s.healthStatus")
    List<Object[]> countByHealthStatus();

    /**
     * 查询最近更新的服务列表
     *
     * @param since 时间点
     * @param limit 限制数量
     * @return 服务列表
     */
    @Query("SELECT s FROM Service s WHERE s.lastUpdateTime >= :since ORDER BY s.lastUpdateTime DESC")
    List<Service> findRecentlyUpdated(@Param("since") LocalDateTime since, int limit);

    /**
     * 查询长时间运行的服务列表
     *
     * @param hours 运行小时数
     * @return 服务列表
     */
    @Query("SELECT s FROM Service s WHERE s.uptime >= :hours * 3600 ORDER BY s.uptime DESC")
    List<Service> findLongRunning(@Param("hours") Long hours);

    /**
     * 查询高CPU使用率的服务列表
     *
     * @param threshold CPU使用率阈值（百分比）
     * @return 服务列表
     */
    @Query("SELECT s FROM Service s WHERE s.cpuUsage >= :threshold ORDER BY s.cpuUsage DESC")
    List<Service> findHighCpuUsage(@Param("threshold") Double threshold);

    /**
     * 查询高内存使用率的服务列表
     *
     * @param threshold 内存使用量阈值（MB）
     * @return 服务列表
     */
    @Query("SELECT s FROM Service s WHERE s.memoryUsage >= :threshold ORDER BY s.memoryUsage DESC")
    List<Service> findHighMemoryUsage(@Param("threshold") Long threshold);

    /**
     * 查询需要监控的服务列表
     *
     * @return 服务列表
     */
    @Query("SELECT s FROM Service s WHERE s.monitoringEnabled = true AND s.status = 'RUNNING'")
    List<Service> findNeedMonitoring();

    /**
     * 查询需要备份的服务列表
     *
     * @return 服务列表
     */
    @Query("SELECT s FROM Service s WHERE s.backupEnabled = true AND s.status = 'RUNNING'")
    List<Service> findNeedBackup();

    /**
     * 检查服务名称是否存在
     *
     * @param name      服务名称
     * @param osId      操作系统ID
     * @param excludeId 排除的ID
     * @return 是否存在
     */
    @Query("SELECT CASE WHEN COUNT(s) > 0 THEN true ELSE false END FROM Service s WHERE s.name = :name AND s.osId = :osId AND (:excludeId IS NULL OR s.id != :excludeId)")
    boolean existsByNameAndOsId(@Param("name") String name, @Param("osId") Long osId, @Param("excludeId") Long excludeId);

    /**
     * 检查端口是否被占用
     *
     * @param port      端口号
     * @param protocol  协议
     * @param osId      操作系统ID
     * @param excludeId 排除的ID
     * @return 是否被占用
     */
    @Query("SELECT CASE WHEN COUNT(s) > 0 THEN true ELSE false END FROM Service s WHERE s.port = :port AND s.protocol = :protocol AND s.osId = :osId AND (:excludeId IS NULL OR s.id != :excludeId)")
    boolean existsPortAndProtocol(@Param("port") Integer port, @Param("protocol") String protocol, @Param("osId") Long osId, @Param("excludeId") Long excludeId);

    /**
     * 根据依赖关系查询服务列表
     *
     * @param dependencyId 依赖服务ID
     * @return 服务列表
     */
    @Query("SELECT s FROM Service s JOIN s.dependencies d WHERE d = :dependencyId")
    List<Service> findByDependency(@Param("dependencyId") Long dependencyId);
}