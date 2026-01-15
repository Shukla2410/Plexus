package com.chatroom.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Represents a chat room in the system.
 * JPA Entity for database persistence.
 * Supports regular rooms and secret rooms (hidden from room list).
 */
@Entity
@Table(name = "rooms")
public class ChatRoom {

    @Id
    @Column(length = 36)
    private String id;

    @Column(length = 100)
    private String name;

    @Column(name = "creator_username", length = 50)
    private String creatorUsername;

    @Column(name = "is_secret")
    private boolean isSecret;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "room_members", joinColumns = @JoinColumn(name = "room_id"))
    @Column(name = "username")
    private Set<String> memberUsernames;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // Default constructor
    public ChatRoom() {
        this.id = UUID.randomUUID().toString();
        this.memberUsernames = new HashSet<>();
        this.createdAt = LocalDateTime.now();
    }

    // Constructor with name and creator
    public ChatRoom(String name, String creatorUsername) {
        this();
        this.name = name;
        this.creatorUsername = creatorUsername;
        // Secret room if name is empty or only whitespace
        this.isSecret = (name == null || name.trim().isEmpty());
    }

    // Add a member to the room
    public void addMember(String username) {
        if (username != null) {
            memberUsernames.add(username.toLowerCase());
        }
    }

    // Remove a member from the room
    public void removeMember(String username) {
        if (username != null) {
            memberUsernames.remove(username.toLowerCase());
        }
    }

    // Check if user is a member
    public boolean hasMember(String username) {
        if (username == null)
            return false;
        return memberUsernames.contains(username.toLowerCase());
    }

    // Get member count
    public int getMemberCount() {
        return memberUsernames.size();
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDisplayName() {
        if (isSecret || name == null || name.trim().isEmpty()) {
            return "Secret Room";
        }
        return name;
    }

    public String getCreatorUsername() {
        return creatorUsername;
    }

    public void setCreatorUsername(String creatorUsername) {
        this.creatorUsername = creatorUsername;
    }

    public boolean isSecret() {
        return isSecret;
    }

    public void setSecret(boolean secret) {
        isSecret = secret;
    }

    public Set<String> getMemberUsernames() {
        return memberUsernames;
    }

    public void setMemberUsernames(Set<String> memberUsernames) {
        this.memberUsernames = memberUsernames;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @PrePersist
    protected void onCreate() {
        if (id == null) {
            id = UUID.randomUUID().toString();
        }
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    @Override
    public String toString() {
        return "ChatRoom{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", creatorUsername='" + creatorUsername + '\'' +
                ", isSecret=" + isSecret +
                ", memberCount=" + memberUsernames.size() +
                ", createdAt=" + createdAt +
                '}';
    }
}
