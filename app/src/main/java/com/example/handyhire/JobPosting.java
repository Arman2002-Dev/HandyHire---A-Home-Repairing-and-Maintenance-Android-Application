package com.example.handyhire;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class JobPosting extends AppCompatActivity {

    private EditText jobTitle, jobPrice, regPhone, jobDescription;
    private Button jobPostBtn;
    private BottomNavigationView bottomNavigation;

    private FirebaseAuth auth;
    private FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_job_posting);

        // Initialize Firebase
        auth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        // Initialize UI elements
        jobTitle = findViewById(R.id.jobTitle);
        jobPrice = findViewById(R.id.jobPrice);
        regPhone = findViewById(R.id.regPhone);
        jobDescription = findViewById(R.id.jobDecription);
        jobPostBtn = findViewById(R.id.jobPostBtn);
        bottomNavigation = findViewById(R.id.bottomNavigation);

        // Handle the job post button click
        jobPostBtn.setOnClickListener(v -> postJob());

        // Bottom Navigation setup
        bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.home) {
                startActivity(new Intent(getApplicationContext(), ServiceSeeker.class));
                finish();
                return true;
            } else if (id == R.id.our_service) {
                Toast.makeText(this, "Our Services Clicked", Toast.LENGTH_SHORT).show();
                return true;
            } else if (id == R.id.add_service) {
                Toast.makeText(this, "Add Service Clicked", Toast.LENGTH_SHORT).show();
                return true;
            } else if (id == R.id.profile) {
                Toast.makeText(this, "Profile Clicked", Toast.LENGTH_SHORT).show();
                return true;
            } else if (id == R.id.logout) {
                auth.signOut();
                Toast.makeText(this, "Logged out successfully.", Toast.LENGTH_SHORT).show();
                finish();
                return true;
            }
            return false;
        });
    }

    // Method to post a job
    private void postJob() {
        String title = jobTitle.getText().toString().trim();
        String price = jobPrice.getText().toString().trim();
        String phone = regPhone.getText().toString().trim();
        String description = jobDescription.getText().toString().trim();

        // Validate the inputs
        if (TextUtils.isEmpty(title)) {
            jobTitle.setError("Title is required");
            return;
        }
        if (TextUtils.isEmpty(price)) {
            jobPrice.setError("Budget is required");
            return;
        }
        if (TextUtils.isEmpty(phone)) {
            regPhone.setError("Phone number is required");
            return;
        }
        if (TextUtils.isEmpty(description)) {
            jobDescription.setError("Description is required");
            return;
        }

        // Get the logged-in user's email
        String userEmail = auth.getCurrentUser().getEmail();
        if (userEmail == null) {
            Toast.makeText(this, "User not logged in.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Prepare data for Firestore
        Map<String, Object> jobData = new HashMap<>();
        jobData.put("userId", auth.getCurrentUser().getUid());
        jobData.put("title", title);
        jobData.put("budget", price);
        jobData.put("phone", phone);
        jobData.put("description", description);
        jobData.put("userEmail", userEmail);
        jobData.put("timestamp", System.currentTimeMillis());

        // Save the data to Firestore
        firestore.collection("JobPosting").add(jobData)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Job posted successfully!", Toast.LENGTH_SHORT).show();
                    clearForm();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to post job: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    // Method to clear the form after submission
    private void clearForm() {
        jobTitle.setText("");
        jobPrice.setText("");
        regPhone.setText("");
        jobDescription.setText("");
    }
}