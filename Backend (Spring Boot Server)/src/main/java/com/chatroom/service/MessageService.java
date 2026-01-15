package com.chatroom.service;

import com.chatroom.model.ChatMessage;
import com.chatroom.model.MessageEntity;
import com.chatroom.repository.MessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for managing chat messages persistence.
 */
@Service
@Transactional
public class MessageService {

    private static final int DEFAULT_MESSAGE_LIMIT = 20;

    @Autowired
    private MessageRepository messageRepository;

    /**
     * Save a chat message to the database.
     */
    public void saveMessage(ChatMessage chatMessage) {
        if (chatMessage == null || chatMessage.getRoomId() == null) {
            return;
        }

        // Only save CHAT type messages (not JOIN/LEAVE/SYSTEM)
        if (chatMessage.getType() != null &&
                chatMessage.getType() != ChatMessage.MessageType.CHAT &&
                chatMessage.getType() != ChatMessage.MessageType.PRIVATE) {
            return;
        }

        MessageEntity entity = new MessageEntity(chatMessage);
        messageRepository.save(entity);
    }

    /**
     * Get the last N messages for a room.
     */
    @Transactional(readOnly = true)
    public List<ChatMessage> getLastMessages(String roomId, int limit) {
        if (roomId == null) {
            return Collections.emptyList();
        }

        List<MessageEntity> entities = messageRepository.findLatestByRoomId(
                roomId, PageRequest.of(0, limit));

        // Reverse to get chronological order (oldest first)
        Collections.reverse(entities);

        return entities.stream()
                .map(MessageEntity::toChatMessage)
                .collect(Collectors.toList());
    }

    /**
     * Get the last 20 messages for a room.
     */
    @Transactional(readOnly = true)
    public List<ChatMessage> getLastMessages(String roomId) {
        return getLastMessages(roomId, DEFAULT_MESSAGE_LIMIT);
    }

    /**
     * Get message count for a room.
     */
    @Transactional(readOnly = true)
    public long getMessageCount(String roomId) {
        if (roomId == null) {
            return 0;
        }
        return messageRepository.countByRoomId(roomId);
    }
}
