package com.opolis.repository;

import com.opolis.entity.AlertRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 预警记录数据访问接口
 */
@Repository
public interface AlertRecordRepository extends JpaRepository<AlertRecord, Long> {

    /**
     * 根据预警规则ID查询预警记录列表
     *
     * @param ruleId 预警规则ID
     * @return 预警记录列表
     */
    List<AlertRecord> findByRuleId(Long ruleId);

    /**
     * 根据预警规则名称查询预警记录列表
     *
     * @param ruleName 预警规则名称
     * @return 预警记录列表
     */
    List<AlertRecord> findByRuleName(String ruleName);

    /**
     * 根据指标名称查询预警记录列表
     *
     * @param metricName 指标名称
     * @return 预警记录列表
     */
    List<AlertRecord> findByMetricName(String metricName);

    /**
     * 根据服务器ID查询预警记录列表
     *
     * @param serverId 服务器ID
     * @return 预警记录列表
     */
    List<AlertRecord> findByServerId(Long serverId);

    /**
     * 根据服务ID查询预警记录列表
     *
     * @param serviceId 服务ID
     * @return 预警记录列表
     */
    List<AlertRecord> findByServiceId(Long serviceId);

    /**
     * 根据严重级别查询预警记录列表
     *
     * @param severity 严重级别
     * @return 预警记录列表
     */
    List<AlertRecord> findBySeverity(String severity);

    /**
     * 根据状态查询预警记录列表
     *
     * @param status 预警状态
     * @return 预警记录列表
     */
    List<AlertRecord> findByStatus(String status);

    /**
     * 根据多条件分页查询预警记录
     *
     * @param serverId   服务器ID
     * @param serviceId  服务ID
     * @param ruleName   规则名称
     * @param metricName 指标名称
     * @param status     预警状态
     * @param severity   严重级别
     * @param startTime  开始时间
     * @param endTime    结束时间
     * @param pageable   分页参数
     * @return 预警记录分页列表
     */
    Page<AlertRecord> findByConditions(Long serverId, Long serviceId, String ruleName, String metricName, 
                                       String status, String severity, LocalDateTime startTime, 
                                       LocalDateTime endTime, Pageable pageable);

    /**
     * 根据时间范围查询预警记录
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 预警记录列表
     */
    List<AlertRecord> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 根据规则ID和时间范围查询预警记录
     *
     * @param ruleId    预警规则ID
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 预警记录列表
     */
    List<AlertRecord> findByRuleIdAndCreatedAtBetween(Long ruleId, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 获取最近的预警记录
     *
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @param limit     限制数量
     * @return 预警记录列表
     */
    @Query("SELECT a FROM AlertRecord a WHERE " +
           "(:serverId IS NULL OR a.serverId = :serverId) AND " +
           "(:serviceId IS NULL OR a.serviceId = :serviceId) " +
           "ORDER BY a.createdAt DESC")
    List<AlertRecord> findRecentAlerts(
            @Param("serverId") Long serverId,
            @Param("serviceId") Long serviceId,
            Pageable pageable);

    /**
     * 获取未解决的预警记录
     *
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @return 未解决的预警记录列表
     */
    @Query("SELECT a FROM AlertRecord a WHERE " +
           "(:serverId IS NULL OR a.serverId = :serverId) AND " +
           "(:serviceId IS NULL OR a.serviceId = :serviceId) AND " +
           "a.status = 'OPEN' ORDER BY a.severity DESC, a.createdAt DESC")
    List<AlertRecord> findOpenAlerts(
            @Param("serverId") Long serverId,
            @Param("serviceId") Long serviceId);

    /**
     * 获取预警记录统计信息
     *
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 统计信息
     */
    @Query("SELECT a.status, a.severity, COUNT(a) FROM AlertRecord a WHERE " +
           "(:serverId IS NULL OR a.serverId = :serverId) AND " +
           "(:serviceId IS NULL OR a.serviceId = :serviceId) AND " +
           "(:startTime IS NULL OR a.createdAt >= :startTime) AND " +
           "(:endTime IS NULL OR a.createdAt <= :endTime) " +
           "GROUP BY a.status, a.severity")
    List<Object[]> getStatisticsByStatusAndSeverity(
            @Param("serverId") Long serverId,
            @Param("serviceId") Long serviceId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    /**
     * 获取预警记录指标统计
     *
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 指标统计
     */
    @Query("SELECT a.metricName, COUNT(a) FROM AlertRecord a WHERE " +
           "(:serverId IS NULL OR a.serverId = :serverId) AND " +
           "(:serviceId IS NULL OR a.serviceId = :serviceId) AND " +
           "(:startTime IS NULL OR a.createdAt >= :startTime) AND " +
           "(:endTime IS NULL OR a.createdAt <= :endTime) " +
           "GROUP BY a.metricName ORDER BY COUNT(a) DESC")
    List<Object[]> getStatisticsByMetric(
            @Param("serverId") Long serverId,
            @Param("serviceId") Long serviceId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    /**
     * 获取预警记录时间趋势
     *
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @param interval  聚合间隔(分钟)
     * @return 时间趋势数据
     */
    @Query(value = "SELECT DATE_FORMAT(created_at, '%Y-%m-%d %H:%i:00') as time_bucket, " +
           "COUNT(*) as count FROM alert_records WHERE " +
           "(:serverId IS NULL OR server_id = :serverId) AND " +
           "(:serviceId IS NULL OR service_id = :serviceId) AND " +
           "created_at BETWEEN :startTime AND :endTime " +
           "GROUP BY time_bucket ORDER BY time_bucket", nativeQuery = true)
    List<Object[]> getTimeTrend(
            @Param("serverId") Long serverId,
            @Param("serviceId") Long serviceId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("interval") Integer interval);

    /**
     * 获取预警记录解决时间统计
     *
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 解决时间统计
     */
    @Query("SELECT a.metricName, a.severity, AVG(FUNCTION('TIMESTAMPDIFF', 'MINUTE', a.createdAt, a.resolvedAt)) as avgResolveTime " +
           "FROM AlertRecord a WHERE " +
           "(:serverId IS NULL OR a.serverId = :serverId) AND " +
           "(:serviceId IS NULL OR a.serviceId = :serviceId) AND " +
           "a.status = 'RESOLVED' AND " +
           "(:startTime IS NULL OR a.createdAt >= :startTime) AND " +
           "(:endTime IS NULL OR a.createdAt <= :endTime) " +
           "GROUP BY a.metricName, a.severity")
    List<Object[]> getResolveTimeStatistics(
            @Param("serverId") Long serverId,
            @Param("serviceId") Long serviceId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    /**
     * 获取频繁预警的指标
     *
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @param threshold 频率阈值
     * @return 频繁预警的指标列表
     */
    @Query("SELECT a.metricName, COUNT(a) as alertCount FROM AlertRecord a WHERE " +
           "(:serverId IS NULL OR a.serverId = :serverId) AND " +
           "(:serviceId IS NULL OR a.serviceId = :serviceId) AND " +
           "(:startTime IS NULL OR a.createdAt >= :startTime) AND " +
           "(:endTime IS NULL OR a.createdAt <= :endTime) " +
           "GROUP BY a.metricName HAVING COUNT(a) > :threshold ORDER BY alertCount DESC")
    List<Object[]> getFrequentAlertMetrics(
            @Param("serverId") Long serverId,
            @Param("serviceId") Long serviceId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("threshold") Integer threshold);

    /**
     * 获取预警记录严重级别分布
     *
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 严重级别分布
     */
    @Query("SELECT a.severity, COUNT(a) FROM AlertRecord a WHERE " +
           "(:serverId IS NULL OR a.serverId = :serverId) AND " +
           "(:serviceId IS NULL OR a.serviceId = :serviceId) AND " +
           "(:startTime IS NULL OR a.createdAt >= :startTime) AND " +
           "(:endTime IS NULL OR a.createdAt <= :endTime) " +
           "GROUP BY a.severity")
    List<Object[]> getSeverityDistribution(
            @Param("serverId") Long serverId,
            @Param("serviceId") Long serviceId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    /**
     * 删除指定时间之前的预警记录
     *
     * @param beforeTime 时间点
     * @return 删除数量
     */
    @Query("DELETE FROM AlertRecord a WHERE a.createdAt < :beforeTime")
    int deleteByCreatedAtBefore(@Param("beforeTime") LocalDateTime beforeTime);

    /**
     * 获取预警记录解决率统计
     *
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 解决率统计
     */
    @Query("SELECT a.metricName, " +
           "COUNT(a) as totalCount, " +
           "SUM(CASE WHEN a.status = 'RESOLVED' THEN 1 ELSE 0 END) as resolvedCount " +
           "FROM AlertRecord a WHERE " +
           "(:serverId IS NULL OR a.serverId = :serverId) AND " +
           "(:serviceId IS NULL OR a.serviceId = :serviceId) AND " +
           "(:startTime IS NULL OR a.createdAt >= :startTime) AND " +
           "(:endTime IS NULL OR a.createdAt <= :endTime) " +
           "GROUP BY a.metricName")
    List<Object[]> getResolutionRateStatistics(
            @Param("serverId") Long serverId,
            @Param("serviceId") Long serviceId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    /**
     * 获取预警触发次数统计
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 触发次数
     */
    @Query("SELECT COUNT(a) FROM AlertRecord a WHERE " +
           "a.createdAt BETWEEN :startTime AND :endTime")
    long getTriggerCount(
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);
}