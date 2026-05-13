package com.example.handyhire;

public class PlumberModel {

    // Added userId to identify the person who posted the job
    private String title, price, userEmail, phone, description, userId;


    public PlumberModel() {
        // Required for Firebase
    }

    // Updated constructor to include userId
    public PlumberModel(String title, String price, String userEmail, String phone, String description, String userId) {
        this.title = title;
        this.price = price;
        this.userEmail = userEmail;
        this.phone = phone;
        this.description = description;
        this.userId = userId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    // Getter and Setter for userId
    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
}