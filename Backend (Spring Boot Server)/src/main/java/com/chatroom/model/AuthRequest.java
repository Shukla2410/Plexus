package com.chatroom.model;

/**
 * DTO for authentication requests (login/register).
 */
public class AuthRequest {

    private String username;
    private String password;

    // Default constructor
    public AuthRequest() {
    }

    // Constructor with all fields
    public AuthRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }

    // Getters and Setters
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
}
