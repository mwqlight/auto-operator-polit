package com.opolis.repository;

import com.opolis.entity.MonitoringDashboard;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 监控仪表板数据访问接口
 */
@Repository
public interface MonitoringDashboardRepository extends JpaRepository<MonitoringDashboard, Long> {

    /**
     * 根据名称查询监控仪表板
     *
     * @param name 仪表板名称
     * @return 监控仪表板
     */
    Optional<MonitoringDashboard> findByName(String name);
    
    /**
     * 检查仪表板名称是否存在
     *
     * @param name 仪表板名称
     * @return 是否存在
     */
    boolean existsByName(String name);

    /**
     * 根据类型查询监控仪表板列表
     *
     * @param type 仪表板类型
     * @return 监控仪表板列表
     */
    List<MonitoringDashboard> findByType(String type);
    
    /**
     * 根据类型分页查询监控仪表板列表
     *
     * @param type 仪表板类型
     * @param pageable 分页参数
     * @return 监控仪表板分页列表
     */
    Page<MonitoringDashboard> findByType(String type, Pageable pageable);

    /**
     * 根据创建者查询监控仪表板列表
     *
     * @param creator 创建者
     * @return 监控仪表板列表
     */
    List<MonitoringDashboard> findByCreator(String creator);
    
    /**
     * 根据创建者分页查询监控仪表板列表
     *
     * @param creator 创建者
     * @param pageable 分页参数
     * @return 监控仪表板分页列表
     */
    Page<MonitoringDashboard> findByCreator(String creator, Pageable pageable);
    
    /**
     * 根据是否公开分页查询监控仪表板列表
     *
     * @param isPublic 是否公开
     * @param pageable 分页参数
     * @return 监控仪表板分页列表
     */
    Page<MonitoringDashboard> findByIsPublic(Boolean isPublic, Pageable pageable);
    
    /**
     * 根据标签包含分页查询监控仪表板列表
     *
     * @param tag 标签
     * @param pageable 分页参数
     * @return 监控仪表板分页列表
     */
    Page<MonitoringDashboard> findByTagsContaining(String tag, Pageable pageable);
    
    /**
     * 根据名称包含查询监控仪表板列表
     *
     * @param name 名称
     * @param pageable 分页参数
     * @return 监控仪表板分页列表
     */
    Page<MonitoringDashboard> findByNameContaining(String name, Pageable pageable);
    
    /**
     * 根据名称或描述包含分页查询监控仪表板列表
     *
     * @param name 名称
     * @param description 描述
     * @param pageable 分页参数
     * @return 监控仪表板分页列表
     */
    Page<MonitoringDashboard> findByNameContainingOrDescriptionContaining(String name, String description, Pageable pageable);
    
    /**
     * 根据名称包含和类型分页查询监控仪表板列表
     *
     * @param name 名称
     * @param type 类型
     * @param pageable 分页参数
     * @return 监控仪表板分页列表
     */
    Page<MonitoringDashboard> findByNameContainingAndType(String name, String type, Pageable pageable);
    
    /**
     * 根据名称包含、类型和是否公开分页查询监控仪表板列表
     *
     * @param name 名称
     * @param type 类型
     * @param isPublic 是否公开
     * @param pageable 分页参数
     * @return 监控仪表板分页列表
     */
    Page<MonitoringDashboard> findByNameContainingAndTypeAndIsPublic(String name, String type, Boolean isPublic, Pageable pageable);
    
    /**
     * 根据名称包含、类型、是否公开和创建者分页查询监控仪表板列表
     *
     * @param name 名称
     * @param type 类型
     * @param isPublic 是否公开
     * @param creator 创建者
     * @param pageable 分页参数
     * @return 监控仪表板分页列表
     */
    Page<MonitoringDashboard> findByNameContainingAndTypeAndIsPublicAndCreator(String name, String type, Boolean isPublic, String creator, Pageable pageable);
    
    /**
     * 根据名称包含、类型、是否公开、创建者和标签包含分页查询监控仪表板列表
     *
     * @param name 名称
     * @param type 类型
     * @param isPublic 是否公开
     * @param creator 创建者
     * @param tag 标签
     * @param pageable 分页参数
     * @return 监控仪表板分页列表
     */
    Page<MonitoringDashboard> findByNameContainingAndTypeAndIsPublicAndCreatorAndTagsContaining(String name, String type, Boolean isPublic, String creator, String tag, Pageable pageable);
    
    /**
     * 根据是否收藏查询监控仪表板列表
     *
     * @param isFavorite 是否收藏
     * @return 监控仪表板列表
     */
    List<MonitoringDashboard> findByIsFavorite(Boolean isFavorite);
    
    /**
     * 增加查看次数
     *
     * @param id 仪表板ID
     */
    @Modifying
    @Query("UPDATE MonitoringDashboard d SET d.viewCount = d.viewCount + 1 WHERE d.id = :id")
    void incrementViewCount(@Param("id") Long id);

    /**
     * 根据多条件分页查询监控仪表板
     *
     * @param name     仪表板名称
     * @param type     仪表板类型
     * @param creator  创建者
     * @param isPublic 是否公开
     * @param pageable 分页参数
     * @return 监控仪表板分页列表
     */
    Page<MonitoringDashboard> findByConditions(String name, String type, String creator, Boolean isPublic, Pageable pageable);

    /**
     * 查询公开的监控仪表板
     *
     * @return 公开的监控仪表板列表
     */
    List<MonitoringDashboard> findByIsPublicTrueOrderByCreatedAtDesc();

    /**
     * 查询系统默认的监控仪表板
     *
     * @return 系统默认的监控仪表板列表
     */
    List<MonitoringDashboard> findByTypeOrderByCreatedAtDesc(String type);

    /**
     * 获取监控仪表板统计信息
     *
     * @return 统计信息
     */
    @Query("SELECT d.type, d.isPublic, COUNT(d) FROM MonitoringDashboard d GROUP BY d.type, d.isPublic")
    List<Object[]> getStatisticsByTypeAndVisibility();

    /**
     * 获取监控仪表板创建者统计
     *
     * @return 创建者统计
     */
    @Query("SELECT d.creator, COUNT(d) FROM MonitoringDashboard d GROUP BY d.creator ORDER BY COUNT(d) DESC")
    List<Object[]> getStatisticsByCreator();

    /**
     * 获取最近的监控仪表板
     *
     * @param limit 限制数量
     * @return 监控仪表板列表
     */
    @Query("SELECT d FROM MonitoringDashboard d ORDER BY d.createdAt DESC")
    List<MonitoringDashboard> findRecentDashboards(Pageable pageable);

    /**
     * 检查仪表板名称是否存在
     *
     * @param name 仪表板名称
     * @param id   仪表板ID（排除自身）
     * @return 是否存在
     */
    @Query("SELECT CASE WHEN COUNT(d) > 0 THEN true ELSE false END FROM MonitoringDashboard d WHERE d.name = :name AND (:id IS NULL OR d.id != :id)")
    boolean existsByNameAndIdNot(@Param("name") String name, @Param("id") Long id);

    /**
     * 获取相似监控仪表板
     *
     * @param name 仪表板名称
     * @param type 仪表板类型
     * @return 相似仪表板列表
     */
    @Query("SELECT d FROM MonitoringDashboard d WHERE d.name LIKE %:name% AND d.type = :type")
    List<MonitoringDashboard> findSimilarDashboards(@Param("name") String name, @Param("type") String type);

    /**
     * 获取监控仪表板访问频率统计
     *
     * @return 访问频率统计
     */
    @Query("SELECT d.id, d.name, d.viewCount FROM MonitoringDashboard d ORDER BY d.viewCount DESC")
    List<Object[]> getViewCountStatistics();

    /**
     * 根据是否公开查询监控仪表板列表
     *
     * @param isPublic 是否公开
     * @return 监控仪表板列表
     */
    List<MonitoringDashboard> findByIsPublic(Boolean isPublic);
    
    /**
     * 根据标签包含查询监控仪表板列表
     *
     * @param tag 标签
     * @return 监控仪表板列表
     */
    List<MonitoringDashboard> findByTagsContaining(String tag);
    
    /**
     * 获取监控仪表板类型分布
     *
     * @return 类型分布
     */
    @Query("SELECT d.type, COUNT(d) FROM MonitoringDashboard d GROUP BY d.type ORDER BY COUNT(d) DESC")
    List<Object[]> getTypeDistribution();
    
    /**
     * 获取监控仪表板可见性分布
     *
     * @return 可见性分布
     */
    @Query("SELECT d.isPublic, COUNT(d) FROM MonitoringDashboard d GROUP BY d.isPublic")
    List<Object[]> getVisibilityDistribution();
    
    /**
     * 获取监控仪表板创建者分布
     *
     * @return 创建者分布
     */
    @Query("SELECT d.creator, COUNT(d) FROM MonitoringDashboard d GROUP BY d.creator ORDER BY COUNT(d) DESC")
    List<Object[]> getCreatorDistribution();
    
    /**
     * 获取监控仪表板标签分布
     *
     * @return 标签分布
     */
    @Query("SELECT t, COUNT(d) FROM MonitoringDashboard d JOIN d.tags t GROUP BY t ORDER BY COUNT(d) DESC")
    List<Object[]> getTagDistribution();
    
    /**
     * 获取指定时间范围内的查看次数
     *
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 查看次数
     */
    @Query("SELECT COALESCE(SUM(d.viewCount), 0) FROM MonitoringDashboard d WHERE d.createdAt BETWEEN :startTime AND :endTime")
    long getViewCountByTimeRange(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 获取用户创建的监控仪表板
     *
     * @param creator 创建者
     * @param limit   限制数量
     * @return 监控仪表板列表
     */
    @Query("SELECT d FROM MonitoringDashboard d WHERE d.creator = :creator ORDER BY d.createdAt DESC")
    List<MonitoringDashboard> findByCreatorOrderByCreatedAtDesc(@Param("creator") String creator, Pageable pageable);

    /**
     * 获取收藏的监控仪表板
     *
     * @param userId 用户ID
     * @return 收藏的监控仪表板列表
     */
    @Query("SELECT d FROM MonitoringDashboard d JOIN d.favorites f WHERE f.userId = :userId ORDER BY f.createdAt DESC")
    List<MonitoringDashboard> findFavoriteDashboards(@Param("userId") Long userId);

    /**
     * 获取监控仪表板标签统计
     *
     * @return 标签统计
     */
    @Query("SELECT t, COUNT(d) FROM MonitoringDashboard d JOIN d.tags t GROUP BY t ORDER BY COUNT(d) DESC")
    List<Object[]> getTagStatistics();

    /**
     * 根据标签查询监控仪表板
     *
     * @param tag 标签
     * @return 监控仪表板列表
     */
    @Query("SELECT d FROM MonitoringDashboard d JOIN d.tags t WHERE t = :tag")
    List<MonitoringDashboard> findByTag(@Param("tag") String tag);

    /**
     * 获取监控仪表板更新频率统计
     *
     * @return 更新频率统计
     */
    @Query("SELECT d.id, d.name, d.updatedAt, FUNCTION('TIMESTAMPDIFF', 'DAY', d.updatedAt, CURRENT_TIMESTAMP) as daysSinceUpdate " +
           "FROM MonitoringDashboard d ORDER BY daysSinceUpdate ASC")
    List<Object[]> getUpdateFrequencyStatistics();
    
    /**
     * 获取平均查看次数
     *
     * @return 平均查看次数
     */
    @Query("SELECT AVG(d.viewCount) FROM MonitoringDashboard d")
    Double getAverageViewCount();
    
    /**
     * 获取查看次数最多的前10个仪表板
     *
     * @return 仪表板列表
     */
    List<MonitoringDashboard> findTop10ByOrderByViewCountDesc();
    
    /**
     * 获取监控仪表板类型统计
     *
     * @return 类型统计
     */
    @Query("SELECT d.type, COUNT(d) FROM MonitoringDashboard d GROUP BY d.type ORDER BY COUNT(d) DESC")
    List<Object[]> getTypeStatistics();
    
    /**
     * 获取监控仪表板创建者统计
     *
     * @return 创建者统计
     */
    @Query("SELECT d.creator, COUNT(d) FROM MonitoringDashboard d GROUP BY d.creator ORDER BY COUNT(d) DESC")
    List<Object[]> getCreatorStatistics();
    
    /**
     * 获取监控仪表板收藏统计
     *
     * @return 收藏统计
     */
    @Query("SELECT d.isFavorite, COUNT(d) FROM MonitoringDashboard d GROUP BY d.isFavorite")
    List<Object[]> getFavoriteStatistics();
    
    /**
     * 获取监控仪表板查看统计
     *
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 查看统计
     */
    @Query("SELECT d.id, d.name, d.viewCount FROM MonitoringDashboard d WHERE d.createdAt BETWEEN :startTime AND :endTime ORDER BY d.viewCount DESC")
    List<Object[]> getViewStatistics(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
}