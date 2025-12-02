package com.opolis.repository;

import com.opolis.entity.OsSystem;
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
 * 操作系统数据访问接口
 */
@Repository
public interface OsSystemRepository extends JpaRepository<OsSystem, Long> {

    /**
     * 根据名称查询操作系统
     *
     * @param name 操作系统名称
     * @return 操作系统
     */
    Optional<OsSystem> findByName(String name);

    /**
     * 根据服务器ID查询操作系统列表
     *
     * @param serverId 服务器ID
     * @return 操作系统列表
     */
    List<OsSystem> findByServerId(Long serverId);

    /**
     * 根据服务器ID和状态查询操作系统列表
     *
     * @param serverId 服务器ID
     * @param status   状态
     * @return 操作系统列表
     */
    List<OsSystem> findByServerIdAndStatus(Long serverId, OsSystem.OsStatus status);

    /**
     * 根据类型查询操作系统列表
     *
     * @param osType 操作系统类型
     * @return 操作系统列表
     */
    List<OsSystem> findByOsType(OsSystem.OsType osType);

    /**
     * 根据类型和状态查询操作系统列表
     *
     * @param osType 操作系统类型
     * @param status 状态
     * @return 操作系统列表
     */
    List<OsSystem> findByOsTypeAndStatus(OsSystem.OsType osType, OsSystem.OsStatus status);

    /**
     * 根据架构查询操作系统列表
     *
     * @param architecture 操作系统架构
     * @return 操作系统列表
     */
    List<OsSystem> findByArchitecture(OsSystem.OsArchitecture architecture);

    /**
     * 根据版本查询操作系统列表
     *
     * @param version 版本
     * @return 操作系统列表
     */
    List<OsSystem> findByVersion(String version);

    /**
     * 根据主机名查询操作系统
     *
     * @param hostname 主机名
     * @return 操作系统
     */
    Optional<OsSystem> findByHostname(String hostname);

    /**
     * 根据IP地址查询操作系统
     *
     * @param ipAddress IP地址
     * @return 操作系统
     */
    Optional<OsSystem> findByIpAddress(String ipAddress);

    /**
     * 根据多条件分页查询操作系统
     *
     * @param serverId    服务器ID
     * @param name        名称
     * @param osType      操作系统类型
     * @param architecture 架构
     * @param status      状态
     * @param hostname    主机名
     * @param ipAddress   IP地址
     * @param pageable    分页参数
     * @return 操作系统分页列表
     */
    @Query("SELECT o FROM OsSystem o WHERE " +
           "(:serverId IS NULL OR o.serverId = :serverId) AND " +
           "(:name IS NULL OR o.name LIKE %:name%) AND " +
           "(:osType IS NULL OR o.osType = :osType) AND " +
           "(:architecture IS NULL OR o.architecture = :architecture) AND " +
           "(:status IS NULL OR o.status = :status) AND " +
           "(:hostname IS NULL OR o.hostname LIKE %:hostname%) AND " +
           "(:ipAddress IS NULL OR o.ipAddress LIKE %:ipAddress%)")
    Page<OsSystem> findByConditions(@Param("serverId") Long serverId,
                                   @Param("name") String name,
                                   @Param("osType") OsSystem.OsType osType,
                                   @Param("architecture") OsSystem.OsArchitecture architecture,
                                   @Param("status") OsSystem.OsStatus status,
                                   @Param("hostname") String hostname,
                                   @Param("ipAddress") String ipAddress,
                                   Pageable pageable);

    /**
     * 根据标签查询操作系统列表
     *
     * @param tag 标签
     * @return 操作系统列表
     */
    @Query("SELECT o FROM OsSystem o WHERE o.tags LIKE %:tag%")
    List<OsSystem> findByTag(@Param("tag") String tag);

    /**
     * 根据状态统计操作系统数量
     *
     * @return 状态统计结果
     */
    @Query("SELECT o.status, COUNT(o) FROM OsSystem o GROUP BY o.status")
    List<Object[]> countByStatus();

    /**
     * 根据类型统计操作系统数量
     *
     * @return 类型统计结果
     */
    @Query("SELECT o.osType, COUNT(o) FROM OsSystem o GROUP BY o.osType")
    List<Object[]> countByOsType();

    /**
     * 根据架构统计操作系统数量
     *
     * @return 架构统计结果
     */
    @Query("SELECT o.architecture, COUNT(o) FROM OsSystem o GROUP BY o.architecture")
    List<Object[]> countByArchitecture();

    /**
     * 查询最近更新的操作系统列表
     *
     * @param since 时间点
     * @param limit 限制数量
     * @return 操作系统列表
     */
    @Query("SELECT o FROM OsSystem o WHERE o.lastUpdateTime >= :since ORDER BY o.lastUpdateTime DESC")
    List<OsSystem> findRecentlyUpdated(@Param("since") LocalDateTime since, int limit);

    /**
     * 查询长时间运行的操作系统列表
     *
     * @param hours 运行小时数
     * @return 操作系统列表
     */
    @Query("SELECT o FROM OsSystem o WHERE o.uptime >= :hours * 3600 ORDER BY o.uptime DESC")
    List<OsSystem> findLongRunning(@Param("hours") Long hours);

    /**
     * 查询需要更新的操作系统列表
     *
     * @return 操作系统列表
     */
    @Query("SELECT o FROM OsSystem o WHERE o.autoUpdateEnabled = true AND o.status = 'RUNNING'")
    List<OsSystem> findNeedUpdate();

    /**
     * 检查操作系统名称是否存在
     *
     * @param name 操作系统名称
     * @param excludeId 排除的ID
     * @return 是否存在
     */
    @Query("SELECT CASE WHEN COUNT(o) > 0 THEN true ELSE false END FROM OsSystem o WHERE o.name = :name AND (:excludeId IS NULL OR o.id != :excludeId)")
    boolean existsByName(@Param("name") String name, @Param("excludeId") Long excludeId);

    /**
     * 检查主机名是否存在
     *
     * @param hostname 主机名
     * @param excludeId 排除的ID
     * @return 是否存在
     */
    @Query("SELECT CASE WHEN COUNT(o) > 0 THEN true ELSE false END FROM OsSystem o WHERE o.hostname = :hostname AND (:excludeId IS NULL OR o.id != :excludeId)")
    boolean existsByHostname(@Param("hostname") String hostname, @Param("excludeId") Long excludeId);

    /**
     * 检查IP地址是否存在
     *
     * @param ipAddress IP地址
     * @param excludeId 排除的ID
     * @return 是否存在
     */
    @Query("SELECT CASE WHEN COUNT(o) > 0 THEN true ELSE false END FROM OsSystem o WHERE o.ipAddress = :ipAddress AND (:excludeId IS NULL OR o.id != :excludeId)")
    boolean existsByIpAddress(@Param("ipAddress") String ipAddress, @Param("excludeId") Long excludeId);
}