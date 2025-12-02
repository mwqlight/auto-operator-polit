package com.opolis.repository;

import com.opolis.entity.AlertRule;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 预警规则数据访问接口
 */
@Repository
public interface AlertRuleRepository extends JpaRepository<AlertRule, Long> {

    /**
     * 根据名称查询预警规则
     *
     * @param name 规则名称
     * @return 预警规则
     */
    Optional<AlertRule> findByName(String name);

    /**
     * 根据状态查询预警规则列表
     *
     * @param status 规则状态
     * @return 预警规则列表
     */
    List<AlertRule> findByStatus(String status);

    /**
     * 根据指标名称查询预警规则列表
     *
     * @param metricName 指标名称
     * @return 预警规则列表
     */
    List<AlertRule> findByMetricName(String metricName);

    /**
     * 根据服务器ID查询预警规则列表
     *
     * @param serverId 服务器ID
     * @return 预警规则列表
     */
    List<AlertRule> findByServerId(Long serverId);

    /**
     * 根据服务ID查询预警规则列表
     *
     * @param serviceId 服务ID
     * @return 预警规则列表
     */
    List<AlertRule> findByServiceId(Long serviceId);

    /**
     * 根据严重级别查询预警规则列表
     *
     * @param severity 严重级别
     * @return 预警规则列表
     */
    List<AlertRule> findBySeverity(String severity);

    /**
     * 根据多条件分页查询预警规则
     *
     * @param serverId   服务器ID
     * @param serviceId  服务ID
     * @param name       规则名称
     * @param metricName 指标名称
     * @param status     规则状态
     * @param severity   严重级别
     * @param pageable   分页参数
     * @return 预警规则分页列表
     */
    Page<AlertRule> findByConditions(Long serverId, Long serviceId, String name, String metricName, String status, String severity, Pageable pageable);

    /**
     * 查询启用的预警规则
     *
     * @return 启用的预警规则列表
     */
    List<AlertRule> findByStatusOrderByCreatedAtDesc(String status);

    /**
     * 根据指标名称和服务器ID查询预警规则
     *
     * @param metricName 指标名称
     * @param serverId   服务器ID
     * @return 预警规则列表
     */
    List<AlertRule> findByMetricNameAndServerId(String metricName, Long serverId);

    /**
     * 根据指标名称和服务ID查询预警规则
     *
     * @param metricName 指标名称
     * @param serviceId  服务ID
     * @return 预警规则列表
     */
    List<AlertRule> findByMetricNameAndServiceId(String metricName, Long serviceId);

    /**
     * 获取预警规则统计信息
     *
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @return 统计信息
     */
    @Query("SELECT r.status, r.severity, COUNT(r) FROM AlertRule r WHERE " +
           "(:serverId IS NULL OR r.serverId = :serverId) AND " +
           "(:serviceId IS NULL OR r.serviceId = :serviceId) " +
           "GROUP BY r.status, r.severity")
    List<Object[]> getStatisticsByStatusAndSeverity(
            @Param("serverId") Long serverId,
            @Param("serviceId") Long serviceId);

    /**
     * 获取预警规则指标统计
     *
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @return 指标统计
     */
    @Query("SELECT r.metricName, COUNT(r) FROM AlertRule r WHERE " +
           "(:serverId IS NULL OR r.serverId = :serverId) AND " +
           "(:serviceId IS NULL OR r.serviceId = :serviceId) " +
           "GROUP BY r.metricName ORDER BY COUNT(r) DESC")
    List<Object[]> getStatisticsByMetric(
            @Param("serverId") Long serverId,
            @Param("serviceId") Long serviceId);

    /**
     * 获取最近创建的预警规则
     *
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @param limit     限制数量
     * @return 预警规则列表
     */
    @Query("SELECT r FROM AlertRule r WHERE " +
           "(:serverId IS NULL OR r.serverId = :serverId) AND " +
           "(:serviceId IS NULL OR r.serviceId = :serviceId) " +
           "ORDER BY r.createdAt DESC")
    List<AlertRule> findRecentRules(
            @Param("serverId") Long serverId,
            @Param("serviceId") Long serviceId,
            Pageable pageable);

    /**
     * 检查规则名称是否存在
     *
     * @param name 规则名称
     * @param id   规则ID（排除自身）
     * @return 是否存在
     */
    @Query("SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END FROM AlertRule r WHERE r.name = :name AND (:id IS NULL OR r.id != :id)")
    boolean existsByNameAndIdNot(@Param("name") String name, @Param("id") Long id);

    /**
     * 获取相似预警规则
     *
     * @param metricName 指标名称
     * @param serverId   服务器ID
     * @param serviceId  服务ID
     * @param threshold  阈值
     * @param operator   操作符
     * @return 相似规则列表
     */
    @Query("SELECT r FROM AlertRule r WHERE r.metricName = :metricName AND " +
           "(:serverId IS NULL OR r.serverId = :serverId) AND " +
           "(:serviceId IS NULL OR r.serviceId = :serviceId) AND " +
           "ABS(r.threshold - :threshold) < 0.1 * :threshold AND " +
           "r.operator = :operator")
    List<AlertRule> findSimilarRules(
            @Param("metricName") String metricName,
            @Param("serverId") Long serverId,
            @Param("serviceId") Long serviceId,
            @Param("threshold") Double threshold,
            @Param("operator") String operator);

    /**
     * 获取预警规则执行频率统计
     *
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @return 执行频率统计
     */
    @Query("SELECT r.metricName, r.duration, COUNT(r) FROM AlertRule r WHERE " +
           "(:serverId IS NULL OR r.serverId = :serverId) AND " +
           "(:serviceId IS NULL OR r.serviceId = :serviceId) AND " +
           "r.status = 'ENABLED' " +
           "GROUP BY r.metricName, r.duration ORDER BY COUNT(r) DESC")
    List<Object[]> getStatisticsByMetricAndDuration(
            @Param("serverId") Long serverId,
            @Param("serviceId") Long serviceId);

    /**
     * 检查规则名称是否存在
     *
     * @param name 规则名称
     * @return 是否存在
     */
    boolean existsByName(String name);

    /**
     * 获取指标分布统计
     *
     * @return 指标分布统计
     */
    @Query("SELECT r.metricName, COUNT(r) FROM AlertRule r GROUP BY r.metricName")
    List<Object[]> getMetricDistribution();

    /**
     * 获取服务器分布统计
     *
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @return 服务器分布统计
     */
    @Query("SELECT r.serverId, COUNT(r) FROM AlertRule r WHERE " +
           "(:serverId IS NULL OR r.serverId = :serverId) AND " +
           "(:serviceId IS NULL OR r.serviceId = :serviceId) " +
           "GROUP BY r.serverId")
    List<Object[]> getServiceDistribution(
            @Param("serverId") Long serverId,
            @Param("serviceId") Long serviceId);

    /**
     * 根据服务器ID和服务ID查询预警规则
     *
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @return 预警规则列表
     */
    List<AlertRule> findByServerIdAndServiceId(Long serverId, Long serviceId);

    /**
     * 获取预警规则严重级别分布
     *
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @return 严重级别分布
     */
    @Query("SELECT r.severity, COUNT(r) FROM AlertRule r WHERE " +
           "(:serverId IS NULL OR r.serverId = :serverId) AND " +
           "(:serviceId IS NULL OR r.serviceId = :serviceId) " +
           "GROUP BY r.severity")
    List<Object[]> getSeverityDistribution(
            @Param("serverId") Long serverId,
            @Param("serviceId") Long serviceId);

    /**
     * 获取预警规则通知配置统计
     *
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @return 通知配置统计
     */
    @Query("SELECT r.notificationConfig, COUNT(r) FROM AlertRule r WHERE " +
           "(:serverId IS NULL OR r.serverId = :serverId) AND " +
           "(:serviceId IS NULL OR r.serviceId = :serviceId) " +
           "GROUP BY r.notificationConfig")
    List<Object[]> getNotificationConfigStatistics(
            @Param("serverId") Long serverId,
            @Param("serviceId") Long serviceId);

    /**
     * 获取预警规则指标统计
     *
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @return 指标统计
     */
    @Query("SELECT r.metricName, COUNT(r) FROM AlertRule r WHERE " +
           "(:serverId IS NULL OR r.serverId = :serverId) AND " +
           "(:serviceId IS NULL OR r.serviceId = :serviceId) " +
           "GROUP BY r.metricName")
    List<Object[]> getMetricStatistics(
            @Param("serverId") Long serverId,
            @Param("serviceId") Long serviceId);

    /**
     * 获取预警规则执行频率统计
     *
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @return 执行频率统计
     */
    @Query("SELECT r.metricName, r.duration, COUNT(r) FROM AlertRule r WHERE " +
           "(:serverId IS NULL OR r.serverId = :serverId) AND " +
           "(:serviceId IS NULL OR r.serviceId = :serviceId) " +
           "GROUP BY r.metricName, r.duration")
    List<Object[]> getExecutionFrequencyStatistics(
            @Param("serverId") Long serverId,
            @Param("serviceId") Long serviceId);

    /**
     * 获取预警规则严重级别分布统计
     *
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @return 严重级别分布统计
     */
    @Query("SELECT r.severity, COUNT(r) FROM AlertRule r WHERE " +
           "(:serverId IS NULL OR r.serverId = :serverId) AND " +
           "(:serviceId IS NULL OR r.serviceId = :serviceId) " +
           "GROUP BY r.severity")
    List<Object[]> getSeverityDistributionStatistics(
            @Param("serverId") Long serverId,
            @Param("serviceId") Long serviceId);
}