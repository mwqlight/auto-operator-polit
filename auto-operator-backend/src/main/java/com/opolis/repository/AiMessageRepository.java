package com.opolis.repository;

import com.opolis.entity.AiMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface AiMessageRepository extends JpaRepository<AiMessage, Long> {
    
    @Query("SELECT m FROM AiMessage m WHERE m.conversation.id = :conversationId ORDER BY m.createdAt ASC")
    List<AiMessage> findByConversationIdOrderByCreatedAtAsc(@Param("conversationId") Long conversationId);
    
    @Modifying
    @Transactional
    @Query("DELETE FROM AiMessage m WHERE m.conversation.id = :conversationId")
    void deleteByConversationId(@Param("conversationId") Long conversationId);
}