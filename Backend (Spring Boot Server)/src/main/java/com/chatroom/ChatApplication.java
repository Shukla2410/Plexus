package com.chatroom;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for the WebSocket Chat Server application.
 * Uses Spring Boot with WebSocket support via STOMP protocol.
 */
@SpringBootApplication
public class ChatApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(ChatApplication.class, args);
        System.out.println("\n=================================");
        System.out.println("  WebSocket Chat Server Started  ");
        System.out.println("  http://localhost:8080          ");
        System.out.println("=================================\n");
    }
}
