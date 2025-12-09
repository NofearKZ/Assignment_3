package edu.your.model;

import java.time.Instant;

public class Message {
    private String id; // для Postgres используем stringify
    private String senderId;
    private String recipientId;
    private String content;
    private Instant createdAt;
    private boolean isRead;

    public Message() {}

    public Message(String id, String senderId, String recipientId, String content, Instant createdAt, boolean isRead) {
        this.id = id;
        this.senderId = senderId;
        this.recipientId = recipientId;
        this.content = content;
        this.createdAt = createdAt;
        this.isRead = isRead;
    }

    // getters/setters
    public String getId(){return id;}
    public void setId(String id){this.id = id;}
    public String getSenderId(){return senderId;}
    public void setSenderId(String senderId){this.senderId = senderId;}
    public String getRecipientId(){return recipientId;}
    public void setRecipientId(String recipientId){this.recipientId = recipientId;}
    public String getContent(){return content;}
    public void setContent(String content){this.content = content;}
    public Instant getCreatedAt(){return createdAt;}
    public void setCreatedAt(Instant createdAt){this.createdAt = createdAt;}
    public boolean isRead(){return isRead;}
    public void setRead(boolean read){isRead = read;}
}