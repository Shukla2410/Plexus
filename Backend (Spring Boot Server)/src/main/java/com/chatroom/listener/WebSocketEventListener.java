package com.chatroom.listener;

import com.chatroom.model.ChatMessage;
import com.chatroom.model.User;
import com.chatroom.service.RoomService;
import com.chatroom.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Listener for WebSocket connection events.
 * Handles user disconnect to broadcast leave messages and update user list.
 */
@Component
public class WebSocketEventListener {

    @Autowired
    private SimpMessageSendingOperations messagingTemplate;

    @Autowired
    private UserService userService;

    @Autowired
    private RoomService roomService;

    /**
     * Handle WebSocket connection event.
     */
    @EventListener
    public void handleWebSocketConnectListener(SessionConnectedEvent event) {
        // Connection logging handled elsewhere
    }

    /**
     * Handle WebSocket disconnect event.
     * Broadcasts user leave message and updates online user list.
     */
    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String sessionId = headerAccessor.getSessionId();

        // Get username from session
        String username = userService.getUsernameBySession(sessionId);

        if (username != null) {
            // Get user color before marking offline
            User user = userService.getUser(username);
            String userColor = user != null ? user.getColor() : null;

            // Remove user from all rooms
            roomService.userLeaveAllRooms(username);

            // Mark user as offline
            userService.setUserOffline(sessionId);

            // Create leave message
            ChatMessage leaveMessage = new ChatMessage();
            leaveMessage.setType(ChatMessage.MessageType.LEAVE);
            leaveMessage.setSender(username);
            leaveMessage.setContent(username + " left the chat.");
            leaveMessage.setTimestamp(LocalDateTime.now());
            leaveMessage.setSenderColor(userColor);

            // Broadcast leave message
            messagingTemplate.convertAndSend("/topic/public", leaveMessage);

            // Broadcast updated user list
            List<String> onlineUsers = userService.getOnlineUsernames();
            messagingTemplate.convertAndSend("/topic/users", onlineUsers);
        }
    }
}
