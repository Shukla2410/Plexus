package com.chatroom.controller;

import com.chatroom.model.ChatMessage;
import com.chatroom.model.ChatRoom;
import com.chatroom.model.TypingStatus;
import com.chatroom.model.User;
import com.chatroom.security.XssUtils;
import com.chatroom.service.MessageService;
import com.chatroom.service.RoomService;
import com.chatroom.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * WebSocket controller for chat functionality.
 * Handles message sending, user join/leave, typing indicators.
 * Supports both global chat and room-based chat.
 */
@Controller
public class ChatController {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private UserService userService;

    @Autowired
    private RoomService roomService;

    @Autowired
    private MessageService messageService;

    // Pattern to detect private messages: @username message
    private static final Pattern PRIVATE_MESSAGE_PATTERN = Pattern.compile("^@(\\w+)\\s+(.+)$");

    /**
     * Handle user joining the global chat (legacy support).
     * Maps to: /app/chat.join
     * Broadcasts to: /topic/public
     */
    @MessageMapping("/chat.join")
    @SendTo("/topic/public")
    public ChatMessage addUser(@Payload ChatMessage chatMessage,
            SimpMessageHeaderAccessor headerAccessor) {
        String username = chatMessage.getSender();
        String sessionId = headerAccessor.getSessionId();

        // Store username in session for disconnect handling
        Map<String, Object> attrs = headerAccessor.getSessionAttributes();
        if (attrs != null) {
            attrs.put("username", username);
        }

        // Mark user as online
        userService.setUserOnline(username, sessionId);

        // Get user color
        User user = userService.getUser(username);
        if (user != null) {
            chatMessage.setSenderColor(user.getColor());
        }

        chatMessage.setType(ChatMessage.MessageType.JOIN);
        chatMessage.setTimestamp(LocalDateTime.now());
        chatMessage.setContent(username + " joined the chat!");

        // Broadcast updated user list
        broadcastUserList();

        return chatMessage;
    }

    /**
     * Handle user joining a specific room.
     * Maps to: /app/chat.room.join
     * Broadcasts to: /topic/room.{roomId}
     */
    @MessageMapping("/chat.room.join")
    public void joinRoom(@Payload ChatMessage chatMessage,
            SimpMessageHeaderAccessor headerAccessor) {
        String username = chatMessage.getSender();
        String roomId = chatMessage.getRoomId();
        String sessionId = headerAccessor.getSessionId();

        if (roomId == null || roomId.isEmpty()) {
            return;
        }

        // Store username and roomId in session
        Map<String, Object> attrs = headerAccessor.getSessionAttributes();
        if (attrs != null) {
            attrs.put("username", username);
            attrs.put("roomId", roomId);
        }

        // Mark user as online
        userService.setUserOnline(username, sessionId);

        // Join the room
        ChatRoom room = roomService.joinRoom(roomId, username);
        if (room == null) {
            return;
        }

        // Get user color
        User user = userService.getUser(username);
        if (user != null) {
            chatMessage.setSenderColor(user.getColor());
        }

        chatMessage.setType(ChatMessage.MessageType.JOIN);
        chatMessage.setTimestamp(LocalDateTime.now());
        chatMessage.setContent(username + " joined the room!");

        // Broadcast to room topic
        messagingTemplate.convertAndSend("/topic/room." + roomId, chatMessage);

        // Send message history to the user who just joined
        sendMessageHistory(roomId, username);

        // Broadcast updated room member list
        broadcastRoomMembers(roomId);
        broadcastUserList();
    }

    /**
     * Send last 20 messages to a user when they join a room.
     */
    private void sendMessageHistory(String roomId, String username) {
        List<ChatMessage> history = messageService.getLastMessages(roomId);

        if (!history.isEmpty()) {
            // Send history wrapper message
            ChatMessage historyMessage = new ChatMessage();
            historyMessage.setType(ChatMessage.MessageType.SYSTEM);
            historyMessage.setSender("System");
            historyMessage.setContent("Loading message history...");
            historyMessage.setRoomId(roomId);
            historyMessage.setTimestamp(LocalDateTime.now());

            messagingTemplate.convertAndSend("/topic/private." + username.toLowerCase(), historyMessage);

            // Send each historical message
            for (ChatMessage msg : history) {
                messagingTemplate.convertAndSend("/topic/room." + roomId + ".history", msg);
            }
        }
    }

    /**
     * Handle user leaving a specific room.
     * Maps to: /app/chat.room.leave
     * Broadcasts to: /topic/room.{roomId}
     */
    @MessageMapping("/chat.room.leave")
    public void leaveRoom(@Payload ChatMessage chatMessage,
            SimpMessageHeaderAccessor headerAccessor) {
        String username = chatMessage.getSender();
        String roomId = chatMessage.getRoomId();

        if (roomId == null || roomId.isEmpty()) {
            return;
        }

        // Leave the room
        roomService.leaveRoom(roomId, username);

        // Get user color
        User user = userService.getUser(username);
        if (user != null) {
            chatMessage.setSenderColor(user.getColor());
        }

        chatMessage.setType(ChatMessage.MessageType.LEAVE);
        chatMessage.setTimestamp(LocalDateTime.now());
        chatMessage.setContent(username + " left the room.");

        // Broadcast to room topic
        messagingTemplate.convertAndSend("/topic/room." + roomId, chatMessage);

        // Broadcast updated room member list
        broadcastRoomMembers(roomId);
    }

    /**
     * Handle sending a chat message.
     * Maps to: /app/chat.send
     * 
     * Supports:
     * - Room messages: broadcast to /topic/room.{roomId}
     * - Public messages: broadcast to /topic/public (if no roomId)
     * - Private messages: @username message -> send to specific users only
     */
    @MessageMapping("/chat.send")
    public void sendMessage(@Payload ChatMessage chatMessage,
            SimpMessageHeaderAccessor headerAccessor) {
        String content = chatMessage.getContent();
        String sender = chatMessage.getSender();
        String roomId = chatMessage.getRoomId();

        // Sanitize input - XSS prevention
        content = XssUtils.sanitize(content);
        chatMessage.setTimestamp(LocalDateTime.now());

        // Get sender color
        User user = userService.getUser(sender);
        if (user != null) {
            chatMessage.setSenderColor(user.getColor());
        }

        // Check for private message pattern: @username message
        Matcher matcher = PRIVATE_MESSAGE_PATTERN.matcher(content);
        if (matcher.matches()) {
            String recipient = matcher.group(1).toLowerCase();
            String privateContent = matcher.group(2);

            // Check if recipient exists and is online
            if (userService.isUserOnline(recipient)) {
                // Create private message
                chatMessage.setType(ChatMessage.MessageType.PRIVATE);
                chatMessage.setRecipient(recipient);
                chatMessage.setContent(privateContent);

                // Save private message to database
                messageService.saveMessage(chatMessage);

                // Send to recipient's private topic
                messagingTemplate.convertAndSend("/topic/private." + recipient, chatMessage);

                // Send to sender's private topic (so sender sees their own message)
                if (!sender.toLowerCase().equals(recipient)) {
                    messagingTemplate.convertAndSend("/topic/private." + sender.toLowerCase(), chatMessage);
                }
            } else {
                // Recipient not found - send error to sender only
                ChatMessage errorMsg = new ChatMessage();
                errorMsg.setType(ChatMessage.MessageType.SYSTEM);
                errorMsg.setSender("System");
                errorMsg.setContent("User '" + recipient + "' is not online.");
                errorMsg.setTimestamp(LocalDateTime.now());
                errorMsg.setRoomId(roomId);

                messagingTemplate.convertAndSend("/topic/private." + sender.toLowerCase(), errorMsg);
            }
        } else {
            // Regular message
            chatMessage.setType(ChatMessage.MessageType.CHAT);
            chatMessage.setContent(content);

            // Save message to database
            messageService.saveMessage(chatMessage);

            // Send to room or public topic
            if (roomId != null && !roomId.isEmpty()) {
                messagingTemplate.convertAndSend("/topic/room." + roomId, chatMessage);
            } else {
                messagingTemplate.convertAndSend("/topic/public", chatMessage);
            }
        }
    }

    /**
     * Handle typing indicator for rooms.
     * Maps to: /app/chat.typing
     * Broadcasts to: /topic/typing or /topic/room.{roomId}.typing
     */
    @MessageMapping("/chat.typing")
    public void handleTyping(@Payload TypingStatus typingStatus) {
        String roomId = typingStatus.getRoomId();
        if (roomId != null && !roomId.isEmpty()) {
            messagingTemplate.convertAndSend("/topic/room." + roomId + ".typing", typingStatus);
        } else {
            messagingTemplate.convertAndSend("/topic/typing", typingStatus);
        }
    }

    /**
     * Handle request for online users list.
     * Maps to: /app/chat.users
     */
    @MessageMapping("/chat.users")
    public void getOnlineUsers(SimpMessageHeaderAccessor headerAccessor) {
        Map<String, Object> attrs = headerAccessor.getSessionAttributes();
        if (attrs != null) {
            String username = (String) attrs.get("username");
            if (username != null) {
                List<String> onlineUsers = userService.getOnlineUsernames();
                messagingTemplate.convertAndSendToUser(
                        username.toLowerCase(), "/queue/users", onlineUsers);
            }
        }
    }

    /**
     * Broadcast updated user list to all connected clients.
     */
    private void broadcastUserList() {
        List<String> onlineUsers = userService.getOnlineUsernames();
        messagingTemplate.convertAndSend("/topic/users", onlineUsers);
    }

    /**
     * Broadcast room member list to room subscribers.
     */
    private void broadcastRoomMembers(String roomId) {
        List<String> members = roomService.getRoomMembers(roomId);
        messagingTemplate.convertAndSend("/topic/room." + roomId + ".members", members);
    }
}
