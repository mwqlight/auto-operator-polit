package com.opolis.repository;

import com.opolis.entity.MonitoringMetric;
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
 * 监控指标数据访问接口
 */
@Repository
public interface MonitoringMetricRepository extends JpaRepository<MonitoringMetric, Long> {

    /**
     * 根据名称查询监控指标
     *
     * @param name 指标名称
     * @return 监控指标
     */
    Optional<MonitoringMetric> findByName(String name);

    /**
     * 根据服务器ID查询监控指标列表
     *
     * @param serverId 服务器ID
     * @return 监控指标列表
     */
    List<MonitoringMetric> findByServerId(Long serverId);

    /**
     * 根据服务ID查询监控指标列表
     *
     * @param serviceId 服务ID
     * @return 监控指标列表
     */
    List<MonitoringMetric> findByServiceId(Long serviceId);

    /**
     * 根据类型查询监控指标列表
     *
     * @param type 指标类型
     * @return 监控指标列表
     */
    List<MonitoringMetric> findByType(String type);

    /**
     * 根据名称和服务器ID查询监控指标列表
     *
     * @param name     指标名称
     * @param serverId 服务器ID
     * @return 监控指标列表
     */
    List<MonitoringMetric> findByNameAndServerId(String name, Long serverId);

    /**
     * 根据名称和服务ID查询监控指标列表
     *
     * @param name     指标名称
     * @param serviceId 服务ID
     * @return 监控指标列表
     */
    List<MonitoringMetric> findByNameAndServiceId(String name, Long serviceId);

    /**
     * 根据多条件分页查询监控指标
     *
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @param name      指标名称
     * @param type      指标类型
     * @param tags      标签
     * @param pageable  分页参数
     * @return 监控指标分页列表
     */
    Page<MonitoringMetric> findByConditions(Long serverId, Long serviceId, String name, String type, String tags, Pageable pageable);

    /**
     * 根据时间范围查询监控指标
     *
     * @param name      指标名称
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 监控指标列表
     */
    @Query("SELECT m FROM MonitoringMetric m WHERE m.name = :name AND " +
           "(:serverId IS NULL OR m.serverId = :serverId) AND " +
           "(:serviceId IS NULL OR m.serviceId = :serviceId) AND " +
           "m.createdAt BETWEEN :startTime AND :endTime ORDER BY m.createdAt DESC")
    List<MonitoringMetric> findByTimeRange(
            @Param("name") String name,
            @Param("serverId") Long serverId,
            @Param("serviceId") Long serviceId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    /**
     * 获取最新的监控指标
     *
     * @param name      指标名称
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @return 最新的监控指标
     */
    @Query("SELECT m FROM MonitoringMetric m WHERE m.name = :name AND " +
           "(:serverId IS NULL OR m.serverId = :serverId) AND " +
           "(:serviceId IS NULL OR m.serviceId = :serviceId) ORDER BY m.createdAt DESC")
    List<MonitoringMetric> findLatestByName(
            @Param("name") String name,
            @Param("serverId") Long serverId,
            @Param("serviceId") Long serviceId,
            Pageable pageable);

    /**
     * 获取监控指标统计信息
     *
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @return 统计信息
     */
    @Query("SELECT m.type, COUNT(m), AVG(m.value), MIN(m.value), MAX(m.value) FROM MonitoringMetric m WHERE " +
           "(:serverId IS NULL OR m.serverId = :serverId) AND " +
           "(:serviceId IS NULL OR m.serviceId = :serviceId) " +
           "GROUP BY m.type")
    List<Object[]> getStatisticsByType(
            @Param("serverId") Long serverId,
            @Param("serviceId") Long serviceId);

    /**
     * 获取监控指标名称列表
     *
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @return 指标名称列表
     */
    @Query("SELECT DISTINCT m.name FROM MonitoringMetric m WHERE " +
           "(:serverId IS NULL OR m.serverId = :serverId) AND " +
           "(:serviceId IS NULL OR m.serviceId = :serviceId)")
    List<String> findDistinctNames(
            @Param("serverId") Long serverId,
            @Param("serviceId") Long serviceId);

    /**
     * 获取监控指标类型列表
     *
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @return 指标类型列表
     */
    @Query("SELECT DISTINCT m.type FROM MonitoringMetric m WHERE " +
           "(:serverId IS NULL OR m.serverId = :serverId) AND " +
           "(:serviceId IS NULL OR m.serviceId = :serviceId)")
    List<String> findDistinctTypes(
            @Param("serverId") Long serverId,
            @Param("serviceId") Long serviceId);

    /**
     * 获取最近的监控指标
     *
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @param limit     限制数量
     * @return 监控指标列表
     */
    @Query("SELECT m FROM MonitoringMetric m WHERE " +
           "(:serverId IS NULL OR m.serverId = :serverId) AND " +
           "(:serviceId IS NULL OR m.serviceId = :serviceId) " +
           "ORDER BY m.createdAt DESC")
    List<MonitoringMetric> findRecentMetrics(
            @Param("serverId") Long serverId,
            @Param("serviceId") Long serviceId,
            Pageable pageable);

    /**
     * 获取监控指标聚合数据
     *
     * @param name      指标名称
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @param interval  聚合间隔(分钟)
     * @return 聚合数据
     */
    @Query(value = "SELECT DATE_FORMAT(created_at, '%Y-%m-%d %H:%i:00') as time_bucket, " +
           "AVG(value) as avg_value, MIN(value) as min_value, MAX(value) as max_value, COUNT(*) as count " +
           "FROM monitoring_metrics WHERE name = :name AND " +
           "(:serverId IS NULL OR server_id = :serverId) AND " +
           "(:serviceId IS NULL OR service_id = :serviceId) AND " +
           "created_at BETWEEN :startTime AND :endTime " +
           "GROUP BY time_bucket ORDER BY time_bucket", nativeQuery = true)
    List<Object[]> getAggregatedMetrics(
            @Param("name") String name,
            @Param("serverId") Long serverId,
            @Param("serviceId") Long serviceId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("interval") Integer interval);

    /**
     * 获取监控指标趋势数据
     *
     * @param name      指标名称
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 趋势数据
     */
    @Query("SELECT m.createdAt, m.value FROM MonitoringMetric m WHERE m.name = :name AND " +
           "(:serverId IS NULL OR m.serverId = :serverId) AND " +
           "(:serviceId IS NULL OR m.serviceId = :serviceId) AND " +
           "m.createdAt BETWEEN :startTime AND :endTime ORDER BY m.createdAt")
    List<Object[]> getTrendData(
            @Param("name") String name,
            @Param("serverId") Long serverId,
            @Param("serviceId") Long serviceId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    /**
     * 获取监控指标异常值
     *
     * @param name      指标名称
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @param threshold 阈值
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 异常值列表
     */
    @Query("SELECT m FROM MonitoringMetric m WHERE m.name = :name AND " +
           "(:serverId IS NULL OR m.serverId = :serverId) AND " +
           "(:serviceId IS NULL OR m.serviceId = :serviceId) AND " +
           "m.value > :threshold AND " +
           "m.createdAt BETWEEN :startTime AND :endTime ORDER BY m.value DESC")
    List<MonitoringMetric> findAnomalies(
            @Param("name") String name,
            @Param("serverId") Long serverId,
            @Param("serviceId") Long serviceId,
            @Param("threshold") Double threshold,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    /**
     * 删除指定时间之前的监控指标
     *
     * @param beforeTime 时间点
     * @return 删除数量
     */
    @Query("DELETE FROM MonitoringMetric m WHERE m.createdAt < :beforeTime")
    int deleteByCreatedAtBefore(@Param("beforeTime") LocalDateTime beforeTime);
}