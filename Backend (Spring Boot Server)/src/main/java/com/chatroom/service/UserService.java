package com.chatroom.service;

import com.chatroom.model.User;
import com.chatroom.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service for managing users in the chat system.
 * Uses JPA repository for persistence and in-memory maps for session tracking.
 * Passwords are hashed using BCrypt.
 */
@Service
@Transactional
public class UserService {

    @Autowired
    private UserRepository userRepository;

    // Session to username mapping for disconnect handling (runtime only)
    private final Map<String, String> sessionToUser = new ConcurrentHashMap<>();

    // Online users cache (runtime only, not persisted)
    private final Map<String, User> onlineUsers = new ConcurrentHashMap<>();

    // BCrypt encoder for password hashing
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * Register a new user with hashed password.
     * 
     * @return true if registration successful, false if username exists
     */
    public boolean registerUser(String username, String password) {
        // Validate input
        if (username == null || username.trim().isEmpty() ||
                password == null || password.trim().isEmpty()) {
            return false;
        }

        String normalizedUsername = username.trim().toLowerCase();

        // Check if user already exists
        if (userRepository.existsByUsernameIgnoreCase(normalizedUsername)) {
            return false;
        }

        // Hash password and create user
        String hashedPassword = passwordEncoder.encode(password);
        User user = new User(normalizedUsername, hashedPassword);
        userRepository.save(user);

        return true;
    }

    /**
     * Authenticate a user with username and password.
     * 
     * @return User object if authentication successful, null otherwise
     */
    @Transactional(readOnly = true)
    public User authenticateUser(String username, String password) {
        if (username == null || password == null) {
            return null;
        }

        String normalizedUsername = username.trim().toLowerCase();
        User user = userRepository.findByUsernameIgnoreCase(normalizedUsername).orElse(null);

        if (user != null && passwordEncoder.matches(password, user.getPassword())) {
            return user;
        }

        return null;
    }

    /**
     * Mark user as online and associate with session.
     */
    public void setUserOnline(String username, String sessionId) {
        String normalizedUsername = username.trim().toLowerCase();
        User user = userRepository.findByUsernameIgnoreCase(normalizedUsername).orElse(null);

        if (user != null) {
            user.setOnline(true);
            user.setSessionId(sessionId);
            sessionToUser.put(sessionId, normalizedUsername);
            onlineUsers.put(normalizedUsername, user);
        }
    }

    /**
     * Mark user as offline when they disconnect.
     */
    public void setUserOffline(String sessionId) {
        String username = sessionToUser.remove(sessionId);
        if (username != null) {
            User user = onlineUsers.remove(username);
            if (user != null) {
                user.setOnline(false);
                user.setSessionId(null);
            }
        }
    }

    /**
     * Get username from session ID.
     */
    public String getUsernameBySession(String sessionId) {
        return sessionToUser.get(sessionId);
    }

    /**
     * Get user by username.
     */
    @Transactional(readOnly = true)
    public User getUser(String username) {
        if (username == null)
            return null;

        String normalizedUsername = username.trim().toLowerCase();

        // Check online cache first
        User onlineUser = onlineUsers.get(normalizedUsername);
        if (onlineUser != null) {
            return onlineUser;
        }

        // Fall back to database
        return userRepository.findByUsernameIgnoreCase(normalizedUsername).orElse(null);
    }

    /**
     * Check if a user is online.
     */
    public boolean isUserOnline(String username) {
        if (username == null)
            return false;
        String normalizedUsername = username.trim().toLowerCase();
        User user = onlineUsers.get(normalizedUsername);
        return user != null && user.isOnline();
    }

    /**
     * Get all online users.
     */
    public Collection<User> getOnlineUsers() {
        return onlineUsers.values().stream()
                .filter(User::isOnline)
                .toList();
    }

    /**
     * Get list of online usernames.
     */
    public List<String> getOnlineUsernames() {
        return onlineUsers.values().stream()
                .filter(User::isOnline)
                .map(User::getUsername)
                .toList();
    }
}
