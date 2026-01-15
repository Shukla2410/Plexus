package com.chatroom.repository;

import com.chatroom.model.MessageEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for MessageEntity.
 */
@Repository
public interface MessageRepository extends JpaRepository<MessageEntity, Long> {

    /**
     * Find the last N messages for a room, ordered by timestamp descending.
     */
    @Query("SELECT m FROM MessageEntity m WHERE m.roomId = :roomId ORDER BY m.timestamp DESC")
    List<MessageEntity> findLatestByRoomId(@Param("roomId") String roomId, Pageable pageable);

    /**
     * Find all messages for a room.
     */
    List<MessageEntity> findByRoomIdOrderByTimestampAsc(String roomId);

    /**
     * Count messages in a room.
     */
    long countByRoomId(String roomId);
}
