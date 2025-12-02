package com.opolis.repository;

import com.opolis.entity.BatchTaskExecution;
import com.opolis.entity.BatchTask;
import com.opolis.entity.Server;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BatchTaskExecutionRepository extends JpaRepository<BatchTaskExecution, Long> {
    
    Page<BatchTaskExecution> findByBatchTask(BatchTask batchTask, Pageable pageable);
    
    Page<BatchTaskExecution> findByServer(Server server, Pageable pageable);
    
    Page<BatchTaskExecution> findByStatus(String status, Pageable pageable);
    
    List<BatchTaskExecution> findByBatchTaskAndStatus(BatchTask batchTask, String status);
    
    List<BatchTaskExecution> findByBatchTaskAndServer(BatchTask batchTask, Server server);
    
    @Query("SELECT e FROM BatchTaskExecution e WHERE e.batchTask.id = :taskId AND e.server.id = :serverId")
    BatchTaskExecution findByTaskIdAndServerId(@Param("taskId") Long taskId, @Param("serverId") Long serverId);
    
    @Query("SELECT COUNT(e) FROM BatchTaskExecution e WHERE e.batchTask.id = :taskId AND e.status = :status")
    long countByTaskIdAndStatus(@Param("taskId") Long taskId, @Param("status") String status);
    
    @Query("SELECT COUNT(e) FROM BatchTaskExecution e WHERE e.batchTask.id = :taskId AND e.status IN :statuses")
    long countByTaskIdAndStatusIn(@Param("taskId") Long taskId, @Param("statuses") List<String> statuses);
}