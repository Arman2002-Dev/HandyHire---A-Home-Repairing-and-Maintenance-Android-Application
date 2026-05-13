package com.example.handyhire;

public class NotificationModel {
    private String notificationId;
    private String userId;
    private String senderId;
    private String senderName;
    private String type;
    private String title;
    private String body;
    private String chatRoomId;
    private String offerId;
    private boolean read;
    private long timestamp;

    public NotificationModel() {}

    public NotificationModel(String notificationId, String userId, String senderId, String senderName,
                             String type, String title, String body, long timestamp) {
        this.notificationId = notificationId;
        this.userId = userId;
        this.senderId = senderId;
        this.senderName = senderName;
        this.type = type;
        this.title = title;
        this.body = body;
        this.read = false;
        this.timestamp = timestamp;
    }

    public String getNotificationId() { return notificationId; }
    public void setNotificationId(String notificationId) { this.notificationId = notificationId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getSenderId() { return senderId; }
    public void setSenderId(String senderId) { this.senderId = senderId; }

    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }

    public String getChatRoomId() { return chatRoomId; }
    public void setChatRoomId(String chatRoomId) { this.chatRoomId = chatRoomId; }

    public String getOfferId() { return offerId; }
    public void setOfferId(String offerId) { this.offerId = offerId; }

    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}