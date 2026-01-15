package com.chatroom.repository;

import com.chatroom.model.ChatRoom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for ChatRoom entity.
 */
@Repository
public interface RoomRepository extends JpaRepository<ChatRoom, String> {

    /**
     * Find all public (non-secret) rooms.
     */
    List<ChatRoom> findByIsSecretFalse();
}
