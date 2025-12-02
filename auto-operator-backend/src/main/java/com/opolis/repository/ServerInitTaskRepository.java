package com.opolis.repository;

import com.opolis.entity.ServerInitTask;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 服务器初始化任务数据访问接口
 */
@Repository
public interface ServerInitTaskRepository extends JpaRepository<ServerInitTask, Long> {

    /**
     * 根据状态查询任务
     */
    List<ServerInitTask> findByStatus(ServerInitTask.InitTaskStatus status);

    /**
     * 根据类型查询任务
     */
    List<ServerInitTask> findByType(ServerInitTask.InitTaskType type);

    /**
     * 根据创建者查询任务
     */
    List<ServerInitTask> findByCreatedBy(String createdBy);

    /**
     * 根据名称模糊查询任务
     */
    List<ServerInitTask> findByNameContaining(String name);

    /**
     * 根据状态和类型查询任务
     */
    List<ServerInitTask> findByStatusAndType(ServerInitTask.InitTaskStatus status, ServerInitTask.InitTaskType type);

    /**
     * 分页查询任务
     */
    Page<ServerInitTask> findAll(Pageable pageable);

    /**
     * 根据状态分页查询任务
     */
    Page<ServerInitTask> findByStatus(ServerInitTask.InitTaskStatus status, Pageable pageable);

    /**
     * 根据类型分页查询任务
     */
    Page<ServerInitTask> findByType(ServerInitTask.InitTaskType type, Pageable pageable);

    /**
     * 根据创建者分页查询任务
     */
    Page<ServerInitTask> findByCreatedBy(String createdBy, Pageable pageable);

    /**
     * 根据名称模糊分页查询任务
     */
    Page<ServerInitTask> findByNameContaining(String name, Pageable pageable);

    /**
     * 根据状态、类型和名称模糊查询任务
     */
    @Query("SELECT t FROM ServerInitTask t WHERE " +
           "(:status IS NULL OR t.status = :status) AND " +
           "(:type IS NULL OR t.type = :type) AND " +
           "(:name IS NULL OR t.name LIKE %:name%)")
    Page<ServerInitTask> findByConditions(
            @Param("status") ServerInitTask.InitTaskStatus status,
            @Param("type") ServerInitTask.InitTaskType type,
            @Param("name") String name,
            Pageable pageable);

    /**
     * 统计各状态任务数量
     */
    @Query("SELECT t.status, COUNT(t) FROM ServerInitTask t GROUP BY t.status")
    List<Object[]> countByStatus();

    /**
     * 统计各类型任务数量
     */
    @Query("SELECT t.type, COUNT(t) FROM ServerInitTask t GROUP BY t.type")
    List<Object[]> countByType();
}