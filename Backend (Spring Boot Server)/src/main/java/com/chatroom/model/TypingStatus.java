package com.chatroom.model;

/**
 * Represents a user's typing status for real-time typing indicator.
 */
public class TypingStatus {

    private String username;
    private boolean typing;
    private String roomId;

    // Default constructor
    public TypingStatus() {
    }

    // Constructor with all fields
    public TypingStatus(String username, boolean typing) {
        this.username = username;
        this.typing = typing;
    }

    // Getters and Setters
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public boolean isTyping() {
        return typing;
    }

    public void setTyping(boolean typing) {
        this.typing = typing;
    }

    public String getRoomId() {
        return roomId;
    }

    public void setRoomId(String roomId) {
        this.roomId = roomId;
    }
}
