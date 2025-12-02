package com.opolis.repository;

import com.opolis.entity.AiConversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AiConversationRepository extends JpaRepository<AiConversation, Long> {
    
    @Query("SELECT c FROM AiConversation c WHERE c.userId = :userId ORDER BY c.updatedAt DESC")
    List<AiConversation> findByUserIdOrderByUpdatedAtDesc(@Param("userId") Long userId);
}