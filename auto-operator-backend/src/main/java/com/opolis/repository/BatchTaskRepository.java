package com.opolis.repository;

import com.opolis.entity.BatchTask;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BatchTaskRepository extends JpaRepository<BatchTask, Long> {
    
    Page<BatchTask> findByStatus(String status, Pageable pageable);
    
    Page<BatchTask> findByType(String type, Pageable pageable);
    
    Page<BatchTask> findByCreatedBy(String createdBy, Pageable pageable);
    
    @Query("SELECT t FROM BatchTask t WHERE t.name LIKE %:name%")
    Page<BatchTask> findByNameContaining(@Param("name") String name, Pageable pageable);
    
    @Query("SELECT t FROM BatchTask t WHERE t.status = :status AND t.type = :type")
    Page<BatchTask> findByStatusAndType(@Param("status") String status, @Param("type") String type, Pageable pageable);
    
    List<BatchTask> findByStatusIn(List<String> statuses);
    
    long countByStatus(String status);
}