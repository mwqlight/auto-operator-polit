package com.opolis.repository;

import com.opolis.entity.ServerInitExecution;
import com.opolis.entity.ServerInitTask;
import com.opolis.entity.Server;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 服务器初始化执行记录数据访问接口
 */
@Repository
public interface ServerInitExecutionRepository extends JpaRepository<ServerInitExecution, Long> {

    /**
     * 根据初始化任务查询执行记录
     */
    List<ServerInitExecution> findByInitTask(ServerInitTask initTask);

    /**
     * 根据服务器查询执行记录
     */
    List<ServerInitExecution> findByServer(Server server);

    /**
     * 根据状态查询执行记录
     */
    List<ServerInitExecution> findByStatus(ServerInitTask.InitTaskStatus status);

    /**
     * 根据初始化任务和状态查询执行记录
     */
    List<ServerInitExecution> findByInitTaskAndStatus(ServerInitTask initTask, ServerInitTask.InitTaskStatus status);

    /**
     * 根据服务器和状态查询执行记录
     */
    List<ServerInitExecution> findByServerAndStatus(Server server, ServerInitTask.InitTaskStatus status);

    /**
     * 根据初始化任务和服务器查询执行记录
     */
    List<ServerInitExecution> findByInitTaskAndServer(ServerInitTask initTask, Server server);

    /**
     * 根据初始化任务、服务器和状态查询执行记录
     */
    List<ServerInitExecution> findByInitTaskAndServerAndStatus(
            ServerInitTask initTask, 
            Server server, 
            ServerInitTask.InitTaskStatus status);

    /**
     * 统计初始化任务各状态的执行记录数量
     */
    @Query("SELECT e.status, COUNT(e) FROM ServerInitExecution e WHERE e.initTask = :initTask GROUP BY e.status")
    List<Object[]> countByInitTaskAndStatus(@Param("initTask") ServerInitTask initTask);

    /**
     * 统计服务器各状态的执行记录数量
     */
    @Query("SELECT e.status, COUNT(e) FROM ServerInitExecution e WHERE e.server = :server GROUP BY e.status")
    List<Object[]> countByServerAndStatus(@Param("server") Server server);
}