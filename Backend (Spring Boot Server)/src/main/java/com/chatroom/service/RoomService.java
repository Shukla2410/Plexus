package com.chatroom.service;

import com.chatroom.model.ChatRoom;
import com.chatroom.repository.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service for managing chat rooms.
 * Uses JPA repository for persistence.
 */
@Service
@Transactional
public class RoomService {

    @Autowired
    private RoomRepository roomRepository;

    // In-memory cache for active rooms (for member tracking during runtime)
    private final Map<String, ChatRoom> activeRooms = new ConcurrentHashMap<>();

    /**
     * Create a new chat room.
     * Room is marked as secret if name is empty or whitespace.
     * 
     * @param name            Room name (empty = secret room)
     * @param creatorUsername Username of the room creator
     * @return The created ChatRoom
     */
    public ChatRoom createRoom(String name, String creatorUsername) {
        ChatRoom room = new ChatRoom(name, creatorUsername);
        // Creator automatically joins the room
        room.addMember(creatorUsername);

        // Persist to database
        roomRepository.save(room);

        // Also keep in active cache
        activeRooms.put(room.getId(), room);

        return room;
    }

    /**
     * Join a room by ID.
     * 
     * @param roomId   Room ID to join
     * @param username Username joining the room
     * @return The room if found and joined, null otherwise
     */
    public ChatRoom joinRoom(String roomId, String username) {
        ChatRoom room = getOrLoadRoom(roomId);
        if (room != null) {
            room.addMember(username);
            roomRepository.save(room); // Persist member change
            return room;
        }
        return null;
    }

    /**
     * Leave a room.
     * 
     * @param roomId   Room ID to leave
     * @param username Username leaving the room
     * @return true if successfully left, false otherwise
     */
    public boolean leaveRoom(String roomId, String username) {
        ChatRoom room = getOrLoadRoom(roomId);
        if (room != null) {
            room.removeMember(username);
            roomRepository.save(room); // Persist member change
            return true;
        }
        return false;
    }

    /**
     * Get all public (non-secret) rooms.
     * 
     * @return List of public rooms
     */
    @Transactional(readOnly = true)
    public List<ChatRoom> getPublicRooms() {
        return roomRepository.findByIsSecretFalse();
    }

    /**
     * Get all rooms (including secret ones).
     * For internal use only.
     * 
     * @return Collection of all rooms
     */
    @Transactional(readOnly = true)
    public Collection<ChatRoom> getAllRooms() {
        return roomRepository.findAll();
    }

    /**
     * Get a room by its ID.
     * 
     * @param roomId Room ID
     * @return ChatRoom if found, null otherwise
     */
    @Transactional(readOnly = true)
    public ChatRoom getRoomById(String roomId) {
        return getOrLoadRoom(roomId);
    }

    /**
     * Remove user from all rooms they're in.
     * Called when user disconnects.
     * 
     * @param username Username to remove from all rooms
     */
    public void userLeaveAllRooms(String username) {
        if (username == null)
            return;
        String normalizedUsername = username.toLowerCase();

        // Update active rooms in cache
        for (ChatRoom room : activeRooms.values()) {
            if (room.hasMember(normalizedUsername)) {
                room.removeMember(normalizedUsername);
                roomRepository.save(room);
            }
        }
    }

    /**
     * Get list of members in a room.
     * 
     * @param roomId Room ID
     * @return List of usernames in the room, or empty list if room not found
     */
    @Transactional(readOnly = true)
    public List<String> getRoomMembers(String roomId) {
        ChatRoom room = getOrLoadRoom(roomId);
        if (room != null) {
            return room.getMemberUsernames().stream().toList();
        }
        return List.of();
    }

    /**
     * Check if a user is in a specific room.
     * 
     * @param roomId   Room ID
     * @param username Username to check
     * @return true if user is in the room
     */
    @Transactional(readOnly = true)
    public boolean isUserInRoom(String roomId, String username) {
        ChatRoom room = getOrLoadRoom(roomId);
        return room != null && room.hasMember(username);
    }

    /**
     * Get room from cache or load from database.
     */
    private ChatRoom getOrLoadRoom(String roomId) {
        if (roomId == null)
            return null;

        // Check cache first
        ChatRoom room = activeRooms.get(roomId);
        if (room != null) {
            return room;
        }

        // Load from database
        room = roomRepository.findById(roomId).orElse(null);
        if (room != null) {
            activeRooms.put(roomId, room);
        }

        return room;
    }
}
