package com.opolis.repository;

import com.opolis.entity.BatchTask;
import com.opolis.entity.BatchTaskServer;
import com.opolis.entity.Server;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BatchTaskServerRepository extends JpaRepository<BatchTaskServer, Long> {
    
    List<BatchTaskServer> findByBatchTask(BatchTask batchTask);
    
    List<BatchTaskServer> findByServer(Server server);
    
    BatchTaskServer findByBatchTaskAndServer(BatchTask batchTask, Server server);
    
    void deleteByBatchTask(BatchTask batchTask);
}