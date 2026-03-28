package com.example.textingapp;

public class Users {

    // --- All fields your app will ever need for a user ---
    private String name;
    private String mail;
    private String id;
    private String status;
    private String imageUrl; // For profile pictures
    private String lastMessage;
    private long lastMessageTimestamp;

    // This empty constructor is REQUIRED by Firebase. Do not delete it.
    public Users() {
    }

    // A helpful constructor for creating new users
    public Users(String name, String mail, String id) {
        this.name = name;
        this.mail = mail;
        this.id = id;
    }

    // --- Getters and Setters for ALL fields ---

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMail() {
        return mail;
    }

    public void setMail(String mail) {
        this.mail = mail;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getLastMessage() {
        return lastMessage;
    }

    public void setLastMessage(String lastMessage) {
        this.lastMessage = lastMessage;
    }

    public long getLastMessageTimestamp() {
        return lastMessageTimestamp;
    }

    public void setLastMessageTimestamp(long lastMessageTimestamp) {
        this.lastMessageTimestamp = lastMessageTimestamp;
    }
}
