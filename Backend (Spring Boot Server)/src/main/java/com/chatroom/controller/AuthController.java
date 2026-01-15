package com.chatroom.controller;

import com.chatroom.model.AuthRequest;
import com.chatroom.model.AuthResponse;
import com.chatroom.model.User;
import com.chatroom.security.JwtUtil;
import com.chatroom.security.XssUtils;
import com.chatroom.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for authentication endpoints.
 * Handles login and registration requests with JWT token generation.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * Register a new user.
     * POST /api/auth/register
     */
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody AuthRequest request) {
        // Validate input
        if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(new AuthResponse(false, "Username is required"));
        }

        if (request.getPassword() == null || request.getPassword().length() < 4) {
            return ResponseEntity.badRequest()
                    .body(new AuthResponse(false, "Password must be at least 4 characters"));
        }

        // Sanitize username (alphanumeric and underscore only)
        String username = XssUtils.sanitizeUsername(request.getUsername().trim());
        if (username == null || username.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(new AuthResponse(false, "Invalid username format"));
        }

        if (!username.matches("^[a-zA-Z0-9_]+$")) {
            return ResponseEntity.badRequest()
                    .body(new AuthResponse(false, "Username can only contain letters, numbers, and underscores"));
        }

        if (username.length() < 3 || username.length() > 20) {
            return ResponseEntity.badRequest()
                    .body(new AuthResponse(false, "Username must be 3-20 characters"));
        }

        // Attempt registration
        boolean success = userService.registerUser(username, request.getPassword());

        if (success) {
            User user = userService.getUser(username);
            // Generate JWT token
            String token = jwtUtil.generateToken(user.getUsername());
            return ResponseEntity.ok(new AuthResponse(true, "Registration successful",
                    user.getUsername(), user.getColor(), token));
        } else {
            return ResponseEntity.badRequest()
                    .body(new AuthResponse(false, "Username already exists"));
        }
    }

    /**
     * Login an existing user.
     * POST /api/auth/login
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request) {
        // Validate input
        if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(new AuthResponse(false, "Username is required"));
        }

        if (request.getPassword() == null || request.getPassword().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(new AuthResponse(false, "Password is required"));
        }

        // Attempt authentication
        User user = userService.authenticateUser(request.getUsername(), request.getPassword());

        if (user != null) {
            // Generate JWT token
            String token = jwtUtil.generateToken(user.getUsername());
            return ResponseEntity.ok(new AuthResponse(true, "Login successful",
                    user.getUsername(), user.getColor(), token));
        } else {
            return ResponseEntity.status(401)
                    .body(new AuthResponse(false, "Invalid username or password"));
        }
    }

    /**
     * Validate a JWT token.
     * POST /api/auth/validate
     */
    @PostMapping("/validate")
    public ResponseEntity<AuthResponse> validateToken(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(401)
                    .body(new AuthResponse(false, "No token provided"));
        }

        String token = authHeader.substring(7);

        if (jwtUtil.validateToken(token) && !jwtUtil.isTokenExpired(token)) {
            String username = jwtUtil.getUsernameFromToken(token);
            User user = userService.getUser(username);
            if (user != null) {
                return ResponseEntity.ok(new AuthResponse(true, "Token valid",
                        user.getUsername(), user.getColor(), token));
            }
        }

        return ResponseEntity.status(401)
                .body(new AuthResponse(false, "Invalid or expired token"));
    }

    /**
     * Check if a username is available.
     * GET /api/auth/check/{username}
     */
    @GetMapping("/check/{username}")
    public ResponseEntity<AuthResponse> checkUsername(@PathVariable String username) {
        User user = userService.getUser(username);
        if (user == null) {
            return ResponseEntity.ok(new AuthResponse(true, "Username is available"));
        } else {
            return ResponseEntity.ok(new AuthResponse(false, "Username is taken"));
        }
    }
}
