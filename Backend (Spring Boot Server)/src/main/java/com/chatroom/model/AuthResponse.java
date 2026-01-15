package com.chatroom.model;

/**
 * DTO for authentication responses.
 * Now includes JWT token for stateless authentication.
 */
public class AuthResponse {

    private boolean success;
    private String message;
    private String username;
    private String color;
    private String token; // JWT token for authenticated sessions

    // Default constructor
    public AuthResponse() {
    }

    // Constructor for success/failure response
    public AuthResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    // Constructor with user details (backward compatible)
    public AuthResponse(boolean success, String message, String username, String color) {
        this.success = success;
        this.message = message;
        this.username = username;
        this.color = color;
    }

    // Constructor with JWT token
    public AuthResponse(boolean success, String message, String username, String color, String token) {
        this.success = success;
        this.message = message;
        this.username = username;
        this.color = color;
        this.token = token;
    }

    // Getters and Setters
    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}
