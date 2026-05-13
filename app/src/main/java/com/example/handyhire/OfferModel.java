package com.example.handyhire;

public class OfferModel {
    private String offerId;
    private String chatRoomId;
    private String seekerId;
    private String providerId;
    private String jobTitle;
    private String amount;
    private String description;
    private String status;      // pending | accepted | rejected | completed
    private long timestamp;
    private long completedAt;

    public OfferModel() {}

    public OfferModel(String offerId, String chatRoomId, String seekerId, String providerId,
                      String jobTitle, String amount, String description, long timestamp) {
        this.offerId = offerId;
        this.chatRoomId = chatRoomId;
        this.seekerId = seekerId;
        this.providerId = providerId;
        this.jobTitle = jobTitle;
        this.amount = amount;
        this.description = description;
        this.status = "pending";
        this.timestamp = timestamp;
    }

    // Getters & Setters
    public String getOfferId() { return offerId; }
    public void setOfferId(String offerId) { this.offerId = offerId; }

    public String getChatRoomId() { return chatRoomId; }
    public void setChatRoomId(String chatRoomId) { this.chatRoomId = chatRoomId; }

    public String getSeekerId() { return seekerId; }
    public void setSeekerId(String seekerId) { this.seekerId = seekerId; }

    public String getProviderId() { return providerId; }
    public void setProviderId(String providerId) { this.providerId = providerId; }

    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }

    public String getAmount() { return amount; }
    public void setAmount(String amount) { this.amount = amount; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public long getCompletedAt() { return completedAt; }
    public void setCompletedAt(long completedAt) { this.completedAt = completedAt; }
}