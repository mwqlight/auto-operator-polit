package com.opolis.repository;

import com.opolis.entity.DeploymentTask;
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
 * 部署任务数据访问接口
 */
@Repository
public interface DeploymentTaskRepository extends JpaRepository<DeploymentTask, Long> {

    /**
     * 根据名称查询部署任务
     *
     * @param name 任务名称
     * @return 部署任务
     */
    Optional<DeploymentTask> findByName(String name);

    /**
     * 根据服务器ID查询部署任务列表
     *
     * @param serverId 服务器ID
     * @return 部署任务列表
     */
    List<DeploymentTask> findByServerId(Long serverId);

    /**
     * 根据服务器ID和状态查询部署任务列表
     *
     * @param serverId 服务器ID
     * @param status   状态
     * @return 部署任务列表
     */
    List<DeploymentTask> findByServerIdAndStatus(Long serverId, DeploymentTask.TaskStatus status);

    /**
     * 根据操作系统ID查询部署任务列表
     *
     * @param osId 操作系统ID
     * @return 部署任务列表
     */
    List<DeploymentTask> findByOsId(Long osId);

    /**
     * 根据服务ID查询部署任务列表
     *
     * @param serviceId 服务ID
     * @return 部署任务列表
     */
    List<DeploymentTask> findByServiceId(Long serviceId);

    /**
     * 根据类型查询部署任务列表
     *
     * @param taskType 任务类型
     * @return 部署任务列表
     */
    List<DeploymentTask> findByTaskType(DeploymentTask.TaskType taskType);

    /**
     * 根据类型和状态查询部署任务列表
     *
     * @param taskType 任务类型
     * @param status   状态
     * @return 部署任务列表
     */
    List<DeploymentTask> findByTaskTypeAndStatus(DeploymentTask.TaskType taskType, DeploymentTask.TaskStatus status);

    /**
     * 根据创建人ID查询部署任务列表
     *
     * @param creatorId 创建人ID
     * @return 部署任务列表
     */
    List<DeploymentTask> findByCreatorId(Long creatorId);

    /**
     * 根据执行人ID查询部署任务列表
     *
     * @param executorId 执行人ID
     * @return 部署任务列表
     */
    List<DeploymentTask> findByExecutorId(Long executorId);

    /**
     * 根据多条件分页查询部署任务
     *
     * @param serverId   服务器ID
     * @param osId       操作系统ID
     * @param serviceId  服务ID
     * @param name       名称
     * @param taskType   任务类型
     * @param status     状态
     * @param creatorId  创建人ID
     * @param executorId 执行人ID
     * @param priority   优先级
     * @param pageable   分页参数
     * @return 部署任务分页列表
     */
    @Query("SELECT t FROM DeploymentTask t WHERE " +
           "(:serverId IS NULL OR t.serverId = :serverId) AND " +
           "(:osId IS NULL OR t.osId = :osId) AND " +
           "(:serviceId IS NULL OR t.serviceId = :serviceId) AND " +
           "(:name IS NULL OR t.name LIKE %:name%) AND " +
           "(:taskType IS NULL OR t.taskType = :taskType) AND " +
           "(:status IS NULL OR t.status = :status) AND " +
           "(:creatorId IS NULL OR t.creatorId = :creatorId) AND " +
           "(:executorId IS NULL OR t.executorId = :executorId) AND " +
           "(:priority IS NULL OR t.priority = :priority)")
    Page<DeploymentTask> findByConditions(@Param("serverId") Long serverId,
                                         @Param("osId") Long osId,
                                         @Param("serviceId") Long serviceId,
                                         @Param("name") String name,
                                         @Param("taskType") DeploymentTask.TaskType taskType,
                                         @Param("status") DeploymentTask.TaskStatus status,
                                         @Param("creatorId") Long creatorId,
                                         @Param("executorId") Long executorId,
                                         @Param("priority") DeploymentTask.Priority priority,
                                         Pageable pageable);

    /**
     * 根据标签查询部署任务列表
     *
     * @param tag 标签
     * @return 部署任务列表
     */
    @Query("SELECT t FROM DeploymentTask t WHERE t.tags LIKE %:tag%")
    List<DeploymentTask> findByTag(@Param("tag") String tag);

    /**
     * 根据状态统计部署任务数量
     *
     * @return 状态统计结果
     */
    @Query("SELECT t.status, COUNT(t) FROM DeploymentTask t GROUP BY t.status")
    List<Object[]> countByStatus();

    /**
     * 根据类型统计部署任务数量
     *
     * @return 类型统计结果
     */
    @Query("SELECT t.taskType, COUNT(t) FROM DeploymentTask t GROUP BY t.taskType")
    List<Object[]> countByTaskType();

    /**
     * 根据优先级统计部署任务数量
     *
     * @return 优先级统计结果
     */
    @Query("SELECT t.priority, COUNT(t) FROM DeploymentTask t GROUP BY t.priority")
    List<Object[]> countByPriority();

    /**
     * 查询最近创建的部署任务列表
     *
     * @param since 时间点
     * @param limit 限制数量
     * @return 部署任务列表
     */
    @Query("SELECT t FROM DeploymentTask t WHERE t.createTime >= :since ORDER BY t.createTime DESC")
    List<DeploymentTask> findRecentlyCreated(@Param("since") LocalDateTime since, int limit);

    /**
     * 查询计划执行的部署任务列表
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 部署任务列表
     */
    @Query("SELECT t FROM DeploymentTask t WHERE t.scheduledTime BETWEEN :startTime AND :endTime AND t.status IN ('PENDING', 'SCHEDULED') ORDER BY t.scheduledTime")
    List<DeploymentTask> findScheduledTasks(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 查询正在运行的部署任务列表
     *
     * @return 部署任务列表
     */
    @Query("SELECT t FROM DeploymentTask t WHERE t.status = 'RUNNING' ORDER BY t.startTime")
    List<DeploymentTask> findRunningTasks();

    /**
     * 查询超时的部署任务列表
     *
     * @param timeoutMinutes 超时分钟数
     * @return 部署任务列表
     */
    @Query("SELECT t FROM DeploymentTask t WHERE t.status = 'RUNNING' AND t.startTime < :timeoutTime ORDER BY t.startTime")
    List<DeploymentTask> findTimeoutTasks(@Param("timeoutTime") LocalDateTime timeoutTime);

    /**
     * 查询失败的部署任务列表
     *
     * @param since 时间点
     * @return 部署任务列表
     */
    @Query("SELECT t FROM DeploymentTask t WHERE t.status IN ('FAILED', 'ROLLBACK_FAILED') AND t.endTime >= :since ORDER BY t.endTime DESC")
    List<DeploymentTask> findFailedTasks(@Param("since") LocalDateTime since);

    /**
     * 查询需要回滚的部署任务列表
     *
     * @return 部署任务列表
     */
    @Query("SELECT t FROM DeploymentTask t WHERE t.status = 'FAILED' AND t.rollbackEnabled = true AND t.rollbackTaskId IS NULL")
    List<DeploymentTask> findNeedRollbackTasks();

    /**
     * 检查任务名称是否存在
     *
     * @param name      任务名称
     * @param excludeId 排除的ID
     * @return 是否存在
     */
    @Query("SELECT CASE WHEN COUNT(t) > 0 THEN true ELSE false END FROM DeploymentTask t WHERE t.name = :name AND (:excludeId IS NULL OR t.id != :excludeId)")
    boolean existsByName(@Param("name") String name, @Param("excludeId") Long excludeId);

    /**
     * 查询任务执行历史
     *
     * @param serverId  服务器ID
     * @param osId      操作系统ID
     * @param serviceId 服务ID
     * @param taskType  任务类型
     * @param limit     限制数量
     * @return 部署任务列表
     */
    @Query("SELECT t FROM DeploymentTask t WHERE " +
           "(:serverId IS NULL OR t.serverId = :serverId) AND " +
           "(:osId IS NULL OR t.osId = :osId) AND " +
           "(:serviceId IS NULL OR t.serviceId = :serviceId) AND " +
           "(:taskType IS NULL OR t.taskType = :taskType) " +
           "ORDER BY t.createTime DESC")
    List<DeploymentTask> findTaskHistory(@Param("serverId") Long serverId,
                                         @Param("osId") Long osId,
                                         @Param("serviceId") Long serviceId,
                                         @Param("taskType") DeploymentTask.TaskType taskType,
                                         int limit);

    /**
     * 查询任务执行统计
     *
     * @param serverId  服务器ID
     * @param osId      操作系统ID
     * @param serviceId 服务ID
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 统计结果
     */
    @Query("SELECT t.taskType, t.status, COUNT(t) FROM DeploymentTask t WHERE " +
           "(:serverId IS NULL OR t.serverId = :serverId) AND " +
           "(:osId IS NULL OR t.osId = :osId) AND " +
           "(:serviceId IS NULL OR t.serviceId = :serviceId) AND " +
           "(:startTime IS NULL OR t.createTime >= :startTime) AND " +
           "(:endTime IS NULL OR t.createTime <= :endTime) " +
           "GROUP BY t.taskType, t.status")
    List<Object[]> findTaskStatistics(@Param("serverId") Long serverId,
                                      @Param("osId") Long osId,
                                      @Param("serviceId") Long serviceId,
                                      @Param("startTime") LocalDateTime startTime,
                                      @Param("endTime") LocalDateTime endTime);
}