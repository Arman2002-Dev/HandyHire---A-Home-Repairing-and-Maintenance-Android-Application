package com.example.handyhire;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class AddServices extends AppCompatActivity {

    private EditText serviceTitle, servicePrice, workerPhone, serviceDescription;
    private Button servicePostBtn;
    private BottomNavigationView bottomNavigation;

    private FirebaseAuth auth;
    private FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_services);

        // Initialize views
        serviceTitle = findViewById(R.id.serviceTitle);
        servicePrice = findViewById(R.id.servicePrice);
        workerPhone = findViewById(R.id.workerPhone);
        serviceDescription = findViewById(R.id.serviceDecription);
        servicePostBtn = findViewById(R.id.servicePostBtn);
        bottomNavigation = findViewById(R.id.bottomNavigation);

        // Initialize Firebase
        auth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        // Handle the Add Service button click
        servicePostBtn.setOnClickListener(v -> addServiceToFirestore());

        // Handle Bottom Navigation clicks (optional)
        bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.home) {
                startActivity(new Intent(getApplicationContext(), ServiceProvider.class));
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

    // Method to add service data to Firestore
    private void addServiceToFirestore() {
        String title = serviceTitle.getText().toString().trim();
        String price = servicePrice.getText().toString().trim();
        String phone = workerPhone.getText().toString().trim();
        String description = serviceDescription.getText().toString().trim();

        // Validate inputs
        if (TextUtils.isEmpty(title)) {
            serviceTitle.setError("Service Title is required");
            return;
        }
        if (TextUtils.isEmpty(price)) {
            servicePrice.setError("Service Price is required");
            return;
        }
        if (TextUtils.isEmpty(phone)) {
            workerPhone.setError("Phone number is required");
            return;
        }
        if (TextUtils.isEmpty(description)) {
            serviceDescription.setError("Description is required");
            return;
        }

        // Get the current user's email (optional for reference)
        String userEmail = auth.getCurrentUser().getEmail();

        // Prepare data to be stored
        Map<String, Object> serviceData = new HashMap<>();
        serviceData.put("userId", auth.getCurrentUser().getUid());
        serviceData.put("title", title);
        serviceData.put("price", price);
        serviceData.put("phone", phone);
        serviceData.put("description", description);
        serviceData.put("userEmail", userEmail); // optional, for reference
        serviceData.put("timestamp", System.currentTimeMillis());

        // Store data in Firestore under "Services" collection
        firestore.collection("Services")
                .add(serviceData)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(AddServices.this, "Service added successfully!", Toast.LENGTH_SHORT).show();
                    clearForm(); // Clear the form after successful submission
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(AddServices.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    // Method to clear the form after submission
    private void clearForm() {
        serviceTitle.setText("");
        servicePrice.setText("");
        workerPhone.setText("");
        serviceDescription.setText("");
    }
}