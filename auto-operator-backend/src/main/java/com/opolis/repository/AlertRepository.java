package com.opolis.repository;

import com.opolis.entity.Alert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 告警数据访问层接口
 * 
 * @author Auto Operator Team
 */
@Repository
public interface AlertRepository extends JpaRepository<Alert, Long> {
    
    /**
     * 根据服务器ID查找告警
     * 
     * @param serverId 服务器ID
     * @return 告警列表
     */
    List<Alert> findByServerId(Long serverId);
    
    /**
     * 根据告警级别查找告警
     * 
     * @param level 告警级别
     * @return 告警列表
     */
    List<Alert> findByLevel(Alert.AlertLevel level);
    
    /**
     * 根据是否已解决查找告警
     * 
     * @param isResolved 是否已解决
     * @return 告警列表
     */
    List<Alert> findByIsResolved(Boolean isResolved);
    
    /**
     * 根据服务器ID和是否已解决查找告警
     * 
     * @param serverId 服务器ID
     * @param isResolved 是否已解决
     * @return 告警列表
     */
    List<Alert> findByServerIdAndIsResolved(Long serverId, Boolean isResolved);
    
    /**
     * 根据告警级别和是否已解决查找告警
     * 
     * @param level 告警级别
     * @param isResolved 是否已解决
     * @return 告警列表
     */
    List<Alert> findByLevelAndIsResolved(Alert.AlertLevel level, Boolean isResolved);
    
    /**
     * 查找指定时间之后创建的告警
     * 
     * @param after 时间点
     * @return 告警列表
     */
    List<Alert> findByCreatedAtAfter(LocalDateTime after);
    
    /**
     * 查找未解决的告警，按创建时间倒序
     * 
     * @return 未解决的告警列表
     */
    List<Alert> findByIsResolvedFalseOrderByCreatedAtDesc();
    
    /**
     * 查找最新的N条未解决告警
     * 
     * @param limit 限制数量
     * @return 告警列表
     */
    @Query(value = "SELECT * FROM alerts WHERE is_resolved = false ORDER BY created_at DESC LIMIT :limit", nativeQuery = true)
    List<Alert> findTopUnresolvedAlerts(@Param("limit") int limit);
    
    /**
     * 统计未解决的告警数量
     * 
     * @return 未解决的告警数量
     */
    @Query("SELECT COUNT(a) FROM Alert a WHERE a.isResolved = false")
    Long countUnresolvedAlerts();
    
    /**
     * 根据告警级别统计未解决的告警数量
     * 
     * @return 级别统计结果
     */
    @Query("SELECT a.level, COUNT(a) FROM Alert a WHERE a.isResolved = false GROUP BY a.level")
    List<Object[]> countUnresolvedAlertsByLevel();
}