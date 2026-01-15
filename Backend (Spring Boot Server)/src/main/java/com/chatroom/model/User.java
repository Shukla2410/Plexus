package com.chatroom.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Represents a registered user in the chat system.
 * JPA Entity for database persistence.
 */
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 50)
    private String username;

    @Column(nullable = false)
    private String password; // Hashed password

    @Transient // Not persisted - runtime only
    private String sessionId; // WebSocket session ID

    @Column(name = "created_at")
    private LocalDateTime joinedAt;

    @Transient // Not persisted - runtime only
    private boolean online;

    @Column(length = 50)
    private String color; // Unique color for user messages

    // Default constructor
    public User() {
    }

    // Constructor with username and password
    public User(String username, String password) {
        this.username = username;
        this.password = password;
        this.joinedAt = LocalDateTime.now();
        this.online = false;
        this.color = generateColor(username);
    }

    /**
     * Generate a consistent color based on username hash.
     * Ensures same user always gets same color.
     */
    private String generateColor(String username) {
        int hash = username.hashCode();
        // Generate HSL color with good saturation and lightness
        int hue = Math.abs(hash % 360);
        return String.format("hsl(%d, 70%%, 50%%)", hue);
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    public void setJoinedAt(LocalDateTime joinedAt) {
        this.joinedAt = joinedAt;
    }

    public boolean isOnline() {
        return online;
    }

    public void setOnline(boolean online) {
        this.online = online;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    @PrePersist
    protected void onCreate() {
        if (joinedAt == null) {
            joinedAt = LocalDateTime.now();
        }
        if (color == null && username != null) {
            color = generateColor(username);
        }
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", online=" + online +
                ", joinedAt=" + joinedAt +
                '}';
    }
}
