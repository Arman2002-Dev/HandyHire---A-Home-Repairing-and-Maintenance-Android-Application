package com.example.handyhire;

public class ProposalsViewModel {

    private String jobTitle;
    private String userBudget;
    private String jobEmail;
    private String jobPhone;
    private String userDescription;

    private String userId;
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public ProposalsViewModel() {
        // Default constructor required for Firestore
    }

    public ProposalsViewModel(String jobTitle, String userBudget, String jobEmail, String jobPhone, String userDescription) {
        this.jobTitle = jobTitle;
        this.userBudget = userBudget;
        this.jobEmail = jobEmail;
        this.jobPhone = jobPhone;
        this.userDescription = userDescription;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }

    public String getUserBudget() {
        return userBudget;
    }

    public void setUserBudget(String userBudget) {
        this.userBudget = userBudget;
    }

    public String getJobEmail() {
        return jobEmail;
    }

    public void setJobEmail(String jobEmail) {
        this.jobEmail = jobEmail;
    }

    public String getJobPhone() {
        return jobPhone;
    }

    public void setJobPhone(String jobPhone) {
        this.jobPhone = jobPhone;
    }

    public String getUserDescription() {
        return userDescription;
    }

    public void setUserDescription(String userDescription) {
        this.userDescription = userDescription;
    }
}
