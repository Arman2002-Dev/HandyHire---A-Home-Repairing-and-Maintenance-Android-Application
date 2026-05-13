package com.example.handyhire;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class ServiceSeeker extends AppCompatActivity {

    LinearLayout plumber, electrician, constructor, cook, sweeper, mechanic;
    TextView userName;
    BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_service_seeker);

        userName = findViewById(R.id.userName); // TextView for u

        plumber = findViewById(R.id.plumber);
        electrician = findViewById(R.id.electrician);
        constructor = findViewById(R.id.constructor);
        cook = findViewById(R.id.cook);
        sweeper = findViewById(R.id.sweeper);
        mechanic = findViewById(R.id.mchenic);

        bottomNavigation = findViewById(R.id.bottomNavigation);

        // Fetch and display username from Firestore
        fetchUsernameFromFirestore();

        // Example click listener for plumber
        plumber.setOnClickListener(view -> {
            startActivity(new Intent(getApplicationContext(), Plumber.class));
        });

        electrician.setOnClickListener(view -> {
            startActivity(new Intent(getApplicationContext(), Electrician.class));
        });

        constructor.setOnClickListener(view -> {
            startActivity(new Intent(getApplicationContext(), Construction.class));
        });

        cook.setOnClickListener(view -> {
            startActivity(new Intent(getApplicationContext(), Cook.class));
        });

        sweeper.setOnClickListener(view -> {
            startActivity(new Intent(getApplicationContext(), Sweeper.class));
        });

        mechanic.setOnClickListener(view -> {
            startActivity(new Intent(getApplicationContext(), Mechenic.class));
        });

        // Bottom Navigation
        bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.home) {
                Toast.makeText(this, "Home Clicked", Toast.LENGTH_SHORT).show();
                return true;
            } else if (id == R.id.our_service) {
                startActivity(new Intent(getApplicationContext(), JobsList.class));
                return true;
            } else if (id == R.id.add_service) {
                startActivity(new Intent(getApplicationContext(), JobPosting.class));
                return true;
            } else if (id == R.id.profile) {
                startActivity(new Intent(getApplicationContext(), Profile.class));
                return true;
            } else if (id == R.id.logout) {
                FirebaseAuth auth = FirebaseAuth.getInstance();
                auth.signOut();
                Toast.makeText(this, "Signed out successfully", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(ServiceSeeker.this, Login.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();

                return true;
            }
            return false;
        });
    }

    // Method to fetch username from Firebase Firestore
    private void fetchUsernameFromFirestore() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        FirebaseAuth auth = FirebaseAuth.getInstance();
        String currentUserId = auth.getCurrentUser().getUid(); // Get the logged-in user's UID

        db.collection("Users").document(currentUserId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String username = documentSnapshot.getString("username"); // Field name in Firestore
                        if (username != null) {
                            userName.setText(username);
                        } else {
                            userName.setText("Guest");
                        }
                    } else {
                        userName.setText("Guest");
                        Toast.makeText(this, "User not found in database.", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    userName.setText("Guest");
                    Toast.makeText(this, "Error fetching user: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}