package com.example.handyhire;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class ServiceProvider extends AppCompatActivity {

    BottomNavigationView bottomNavigation;
    LinearLayout plumber, electrician, constructor, cook, sweeper, mechanic, chatOption;
    TextView userName;

    FirebaseAuth auth;
    FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_service_provider);

        // Initialize Firebase
        auth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        // Initialize views
        bottomNavigation = findViewById(R.id.bottom_navigation);
        plumber = findViewById(R.id.plumber);
        electrician = findViewById(R.id.electrician);
        constructor = findViewById(R.id.constructor);
        cook = findViewById(R.id.cook);
        sweeper = findViewById(R.id.sweeper);
        mechanic = findViewById(R.id.mchenic);
        chatOption = findViewById(R.id.chatOption);
        userName = findViewById(R.id.userName);

        // Fetch user name from Firestore
        fetchUserName();

        // Set up intents for each category
        plumber.setOnClickListener(view -> {
            startActivity(new Intent(ServiceProvider.this, SPPlumber.class));
            Toast.makeText(this, "Plumber Services", Toast.LENGTH_SHORT).show();
        });

        electrician.setOnClickListener(view -> {
            startActivity(new Intent(ServiceProvider.this, SPElectrician.class));
            Toast.makeText(this, "Electrician Services", Toast.LENGTH_SHORT).show();
        });

        constructor.setOnClickListener(view -> {
            startActivity(new Intent(ServiceProvider.this, SPConstruction.class));
        });

        cook.setOnClickListener(view -> {
            startActivity(new Intent(ServiceProvider.this, SPCook.class));
            Toast.makeText(this, "Cook Services", Toast.LENGTH_SHORT).show();
        });

        sweeper.setOnClickListener(view -> {
            startActivity(new Intent(ServiceProvider.this, SPSweeper.class));
            Toast.makeText(this, "Sweeper Services", Toast.LENGTH_SHORT).show();
        });

        mechanic.setOnClickListener(view -> {
            startActivity(new Intent(ServiceProvider.this, SPMechenic.class));
            Toast.makeText(this, "Mechanic Services", Toast.LENGTH_SHORT).show();
        });

//        chatOption.setOnClickListener(view -> {
//            startActivity(new Intent(ServiceProvider.this, ChatActivity.class));
//            Toast.makeText(this, "Chat", Toast.LENGTH_SHORT).show();
//        });

        // Handle Bottom Navigation
        bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.home) {
                Toast.makeText(this, "Home Clicked", Toast.LENGTH_SHORT).show();
                return true;
            } else if (id == R.id.our_service) {
                startActivity(new Intent(getApplicationContext(), SPJobListing.class));
                return true;
            } else if (id == R.id.add_service) {
                startActivity(new Intent(getApplicationContext(), AddServices.class));
                return true;
            } else if (id == R.id.profile) {
                startActivity(new Intent(getApplicationContext(), Profile.class));
                return true;
            } else if (id == R.id.logout) {
                auth.signOut();
                Toast.makeText(this, "Signed out successfully", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(ServiceProvider.this, Login.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
                return true;
            }
            return false;
        });
    }

    // Fetch user name from Firestore
    private void fetchUserName() {
        String userId = auth.getCurrentUser().getUid(); // Get logged-in user's UID

        firestore.collection("Users").document(userId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String name = documentSnapshot.getString("username"); // Fetch the 'name' field
                        userName.setText(name); // Set the name in the TextView
                    } else {
                        Toast.makeText(this, "User data not found.", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Failed to fetch user data: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}