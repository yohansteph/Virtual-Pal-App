package com.example.virtualpal.model;

/**
 * This is a simple "POJO" (Plain Old Java Object) class.
 * Its only job is to hold the data for a single chat message.
 */
public class ChatMessage {

    private String message;
    private boolean isUser; // true if the user sent it, false if the Pal sent it

    // Constructor
    public ChatMessage(String message, boolean isUser) {
        this.message = message;
        this.isUser = isUser;
    }

    // --- Getters ---
    public String getMessage() {
        return message;
    }

    public boolean isUser() {
        return isUser;
    }
}