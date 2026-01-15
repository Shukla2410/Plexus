package com.chatroom.controller;

import com.chatroom.model.ChatRoom;
import com.chatroom.service.RoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST controller for room management.
 * Provides endpoints for creating, listing, joining, and leaving rooms.
 */
@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    @Autowired
    private RoomService roomService;

    /**
     * DTO for room creation request.
     */
    public static class CreateRoomRequest {
        private String name;
        private String username;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }
    }

    /**
     * DTO for joining a room.
     */
    public static class JoinRoomRequest {
        private String username;

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }
    }

    /**
     * DTO for room response (hides sensitive info).
     */
    public static class RoomResponse {
        private String id;
        private String name;
        private String displayName;
        private String creatorUsername;
        private int memberCount;
        private boolean isSecret;

        public RoomResponse(ChatRoom room) {
            this.id = room.getId();
            this.name = room.getName();
            this.displayName = room.getDisplayName();
            this.creatorUsername = room.getCreatorUsername();
            this.memberCount = room.getMemberCount();
            this.isSecret = room.isSecret();
        }

        public String getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public String getDisplayName() {
            return displayName;
        }

        public String getCreatorUsername() {
            return creatorUsername;
        }

        public int getMemberCount() {
            return memberCount;
        }

        public boolean isSecret() {
            return isSecret;
        }
    }

    /**
     * Create a new room.
     * If name is empty or whitespace, creates a secret room.
     */
    @PostMapping
    public ResponseEntity<?> createRoom(@RequestBody CreateRoomRequest request) {
        if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Username is required"));
        }

        ChatRoom room = roomService.createRoom(request.getName(), request.getUsername());

        Map<String, Object> response = new HashMap<>();
        response.put("room", new RoomResponse(room));
        response.put("message", room.isSecret()
                ? "Secret room created! Share the Room ID to invite others."
                : "Room created successfully!");

        return ResponseEntity.ok(response);
    }

    /**
     * Get list of public rooms (excludes secret rooms).
     */
    @GetMapping
    public ResponseEntity<List<RoomResponse>> getPublicRooms() {
        List<RoomResponse> rooms = roomService.getPublicRooms().stream()
                .map(RoomResponse::new)
                .toList();
        return ResponseEntity.ok(rooms);
    }

    /**
     * Get a specific room by ID.
     * Works for both public and secret rooms (allows joining secret rooms by ID).
     */
    @GetMapping("/{roomId}")
    public ResponseEntity<?> getRoom(@PathVariable String roomId) {
        ChatRoom room = roomService.getRoomById(roomId);
        if (room == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(new RoomResponse(room));
    }

    /**
     * Join a room.
     */
    @PostMapping("/{roomId}/join")
    public ResponseEntity<?> joinRoom(@PathVariable String roomId, @RequestBody JoinRoomRequest request) {
        if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Username is required"));
        }

        ChatRoom room = roomService.joinRoom(roomId, request.getUsername());
        if (room == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(Map.of(
                "room", new RoomResponse(room),
                "message", "Joined room successfully!"));
    }

    /**
     * Leave a room.
     */
    @PostMapping("/{roomId}/leave")
    public ResponseEntity<?> leaveRoom(@PathVariable String roomId, @RequestBody JoinRoomRequest request) {
        if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Username is required"));
        }

        boolean success = roomService.leaveRoom(roomId, request.getUsername());
        if (!success) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(Map.of("message", "Left room successfully"));
    }

    /**
     * Get members of a room.
     */
    @GetMapping("/{roomId}/members")
    public ResponseEntity<List<String>> getRoomMembers(@PathVariable String roomId) {
        ChatRoom room = roomService.getRoomById(roomId);
        if (room == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(roomService.getRoomMembers(roomId));
    }
}
