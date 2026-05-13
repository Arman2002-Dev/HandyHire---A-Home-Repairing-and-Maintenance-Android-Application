package com.example.handyhire;

public class ReviewModel {
    private String reviewId;
    private String seekerId;
    private String providerId;
    private String offerId;
    private String jobTitle;
    private float rating;
    private String reviewText;
    private long timestamp;

    public ReviewModel() {}

    public ReviewModel(String reviewId, String seekerId, String providerId, String offerId,
                       String jobTitle, float rating, String reviewText, long timestamp) {
        this.reviewId = reviewId;
        this.seekerId = seekerId;
        this.providerId = providerId;
        this.offerId = offerId;
        this.jobTitle = jobTitle;
        this.rating = rating;
        this.reviewText = reviewText;
        this.timestamp = timestamp;
    }

    public String getReviewId() { return reviewId; }
    public void setReviewId(String reviewId) { this.reviewId = reviewId; }

    public String getSeekerId() { return seekerId; }
    public void setSeekerId(String seekerId) { this.seekerId = seekerId; }

    public String getProviderId() { return providerId; }
    public void setProviderId(String providerId) { this.providerId = providerId; }

    public String getOfferId() { return offerId; }
    public void setOfferId(String offerId) { this.offerId = offerId; }

    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }

    public float getRating() { return rating; }
    public void setRating(float rating) { this.rating = rating; }

    public String getReviewText() { return reviewText; }
    public void setReviewText(String reviewText) { this.reviewText = reviewText; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}