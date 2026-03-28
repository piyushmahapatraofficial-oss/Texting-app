package com.example.textingapp;

public class msg_model {
    String senderUid;
    String receiverUid;
    String message; // Renamed 'msg' to 'message' for clarity
    long timestamp;

    // This empty constructor is REQUIRED by Firebase
    public msg_model() {
    }

    // Constructor for creating new message objects
    public msg_model(String senderUid, String receiverUid, String message, long timestamp) {
        this.senderUid = senderUid;
        this.receiverUid = receiverUid;
        this.message = message; // Updated here
        this.timestamp = timestamp;
    }

    // --- Getters and Setters for all fields ---

    public String getSenderUid() {
        return senderUid;
    }

    public void setSenderUid(String senderUid) {
        this.senderUid = senderUid;
    }

    public String getReceiverUid() {
        return receiverUid;
    }

    public void setReceiverUid(String receiverUid) {
        this.receiverUid = receiverUid;
    }

    public String getMessage() { // Updated getter name
        return message;
    }

    public void setMessage(String message) { // Updated setter name
        this.message = message; // Updated here
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
