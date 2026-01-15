package com.chatroom.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity for persisting chat messages.
 * Stores messages for chat history retrieval.
 */
@Entity
@Table(name = "messages", indexes = {
        @Index(name = "idx_room_timestamp", columnList = "room_id, timestamp DESC")
})
public class MessageEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "room_id", nullable = false, length = 36)
    private String roomId;

    @Column(nullable = false, length = 50)
    private String sender;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(length = 20)
    private String type; // CHAT, JOIN, LEAVE, PRIVATE

    @Column(length = 50)
    private String recipient; // For private messages

    @Column(name = "sender_color", length = 50)
    private String senderColor;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    // Default constructor
    public MessageEntity() {
        this.timestamp = LocalDateTime.now();
    }

    // Constructor from ChatMessage
    public MessageEntity(ChatMessage chatMessage) {
        this.roomId = chatMessage.getRoomId();
        this.sender = chatMessage.getSender();
        this.content = chatMessage.getContent();
        this.type = chatMessage.getType() != null ? chatMessage.getType().name() : "CHAT";
        this.recipient = chatMessage.getRecipient();
        this.senderColor = chatMessage.getSenderColor();
        this.timestamp = chatMessage.getTimestamp() != null ? chatMessage.getTimestamp() : LocalDateTime.now();
    }

    // Convert back to ChatMessage
    public ChatMessage toChatMessage() {
        ChatMessage msg = new ChatMessage();
        msg.setRoomId(this.roomId);
        msg.setSender(this.sender);
        msg.setContent(this.content);
        msg.setType(ChatMessage.MessageType.valueOf(this.type != null ? this.type : "CHAT"));
        msg.setRecipient(this.recipient);
        msg.setSenderColor(this.senderColor);
        msg.setTimestamp(this.timestamp);
        return msg;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRoomId() {
        return roomId;
    }

    public void setRoomId(String roomId) {
        this.roomId = roomId;
    }

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getRecipient() {
        return recipient;
    }

    public void setRecipient(String recipient) {
        this.recipient = recipient;
    }

    public String getSenderColor() {
        return senderColor;
    }

    public void setSenderColor(String senderColor) {
        this.senderColor = senderColor;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    @PrePersist
    protected void onCreate() {
        if (timestamp == null) {
            timestamp = LocalDateTime.now();
        }
    }
}
