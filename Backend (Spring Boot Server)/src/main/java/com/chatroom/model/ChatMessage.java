package com.chatroom.model;

import java.time.LocalDateTime;

/**
 * Represents a chat message in the system.
 * Supports different message types: CHAT, JOIN, LEAVE, PRIVATE.
 */
public class ChatMessage {

    /**
     * Message types for different chat events
     */
    public enum MessageType {
        CHAT, // Regular public message
        JOIN, // User joined notification
        LEAVE, // User left notification
        PRIVATE, // Private message to specific user
        SYSTEM // System broadcast message
    }

    private MessageType type;
    private String content;
    private String sender;
    private String recipient; // For private messages
    private String roomId; // Room where message was sent
    private LocalDateTime timestamp;
    private String senderColor; // Unique color for sender display

    // Default constructor
    public ChatMessage() {
        this.timestamp = LocalDateTime.now();
    }

    // Constructor with type, content, and sender
    public ChatMessage(MessageType type, String content, String sender) {
        this.type = type;
        this.content = content;
        this.sender = sender;
        this.timestamp = LocalDateTime.now();
    }

    // Getters and Setters
    public MessageType getType() {
        return type;
    }

    public void setType(MessageType type) {
        this.type = type;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public String getRecipient() {
        return recipient;
    }

    public void setRecipient(String recipient) {
        this.recipient = recipient;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getSenderColor() {
        return senderColor;
    }

    public void setSenderColor(String senderColor) {
        this.senderColor = senderColor;
    }

    public String getRoomId() {
        return roomId;
    }

    public void setRoomId(String roomId) {
        this.roomId = roomId;
    }

    @Override
    public String toString() {
        return "ChatMessage{" +
                "type=" + type +
                ", content='" + content + '\'' +
                ", sender='" + sender + '\'' +
                ", recipient='" + recipient + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}
