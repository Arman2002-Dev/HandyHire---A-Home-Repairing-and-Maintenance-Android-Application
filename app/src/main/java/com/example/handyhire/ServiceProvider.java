package com.example.handyhire;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.messaging.FirebaseMessaging;

public class ServiceProvider extends AppCompatActivity {

    BottomNavigationView bottomNavigation;
    LinearLayout plumber, electrician, constructor, cook, sweeper, mechanic, hiring, support;
    TextView userName;
    ImageView btnNotification;
    TextView notificationBadge;

    FirebaseAuth auth;
    FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_service_provider);

        auth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        FirebaseMessaging.getInstance().getToken().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                FCMTokenManager.updateToken(task.getResult());
            }
        });

        bottomNavigation = findViewById(R.id.bottom_navigation);
        plumber = findViewById(R.id.plumber);
        electrician = findViewById(R.id.electrician);
        constructor = findViewById(R.id.constructor);
        cook = findViewById(R.id.cook);
        sweeper = findViewById(R.id.sweeper);
        mechanic = findViewById(R.id.mchenic);
        support = findViewById(R.id.aiSupport);
        hiring = findViewById(R.id.chatOption);
        userName = findViewById(R.id.userName);
        btnNotification = findViewById(R.id.btnNotification);
        notificationBadge = findViewById(R.id.notificationBadge);

        btnNotification.setOnClickListener(v -> {
            startActivity(new Intent(getApplicationContext(), NotificationActivity.class));
        });

        hiring.setOnClickListener(view -> {
            try {
                startActivity(new Intent(getApplicationContext(), ChatListActivity.class));
            } catch (Exception e) {
                Toast.makeText(ServiceProvider.this, "Chat list not available", Toast.LENGTH_SHORT).show();
            }
        });

        fetchUserName();
        listenForUnreadNotifications();

        plumber.setOnClickListener(view -> {
            try {
                startActivity(new Intent(ServiceProvider.this, Plumber.class));
                Toast.makeText(this, "Plumber Services", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(this, "Plumber page not available", Toast.LENGTH_SHORT).show();
            }
        });

        electrician.setOnClickListener(view -> {
            try {
                startActivity(new Intent(ServiceProvider.this, SPElectrician.class));
                Toast.makeText(this, "Electrician Services", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(this, "Electrician page not available", Toast.LENGTH_SHORT).show();
            }
        });

        constructor.setOnClickListener(view -> {
            try {
                startActivity(new Intent(ServiceProvider.this, SPConstruction.class));
            } catch (Exception e) {
                Toast.makeText(this, "Construction page not available", Toast.LENGTH_SHORT).show();
            }
        });

        cook.setOnClickListener(view -> {
            try {
                startActivity(new Intent(ServiceProvider.this, SPCook.class));
                Toast.makeText(this, "Cook Services", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(this, "Cook page not available", Toast.LENGTH_SHORT).show();
            }
        });

        sweeper.setOnClickListener(view -> {
            try {
                startActivity(new Intent(ServiceProvider.this, SPSweeper.class));
                Toast.makeText(this, "Sweeper Services", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(this, "Sweeper page not available", Toast.LENGTH_SHORT).show();
            }
        });

        mechanic.setOnClickListener(view -> {
            try {
                startActivity(new Intent(ServiceProvider.this, SPMechenic.class));
                Toast.makeText(this, "Mechanic Services", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(this, "Mechanic page not available", Toast.LENGTH_SHORT).show();
            }
        });

        support.setOnClickListener(view -> {
            try {
                startActivity(new Intent(ServiceProvider.this, AIChatActivity.class));
                Toast.makeText(this, "AI Support", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(this, "AI Support not available", Toast.LENGTH_SHORT).show();
            }
        });

        bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.home) {
                Toast.makeText(this, "Home Clicked", Toast.LENGTH_SHORT).show();
                return true;
            } else if (id == R.id.our_service) {
                try {
                    Intent intent = new Intent(getApplicationContext(), SPJobListing.class);
                    startActivity(intent);
                } catch (Exception e) {
                    Toast.makeText(this, "Error opening jobs: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    e.printStackTrace();
                }
                return true;
            } else if (id == R.id.add_service) {
                try {
                    startActivity(new Intent(getApplicationContext(), AddServices.class));
                } catch (Exception e) {
                    Toast.makeText(this, "Add services not available", Toast.LENGTH_SHORT).show();
                }
                return true;
            } else if (id == R.id.profile) {
                try {
                    startActivity(new Intent(getApplicationContext(), Profile.class));
                } catch (Exception e) {
                    Toast.makeText(this, "Profile not available", Toast.LENGTH_SHORT).show();
                }
                return true;
            } else if (id == R.id.logout) {
                auth.signOut();
                Toast.makeText(this, "Signed out successfully", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(ServiceProvider.this, Login.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
                return true;
            }
            return false;
        });
    }

    private void fetchUserName() {
        if (auth.getCurrentUser() == null) {
            userName.setText("Guest");
            return;
        }
        String userId = auth.getCurrentUser().getUid();

        firestore.collection("Users").document(userId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String name = documentSnapshot.getString("username");
                        if (name != null && !name.isEmpty()) {
                            userName.setText(name);
                        } else {
                            userName.setText("User");
                        }
                    } else {
                        userName.setText("User");
                        Toast.makeText(this, "User data not found.", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    userName.setText("User");
                    Toast.makeText(this, "Failed to fetch user data: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void listenForUnreadNotifications() {
        if (auth.getCurrentUser() == null) return;
        String uid = auth.getCurrentUser().getUid();

        firestore.collection("notifications")
            .whereEqualTo("userId", uid)
            .whereEqualTo("read", false)
            .addSnapshotListener((snapshots, error) -> {
                if (error != null || snapshots == null) return;
                int count = snapshots.size();

                if (count > 0) {
                    notificationBadge.setVisibility(View.VISIBLE);
                    notificationBadge.setText(count > 99 ? "99+" : String.valueOf(count));
                    btnNotification.setColorFilter(0xFFFF9800);
                } else {
                    notificationBadge.setVisibility(View.GONE);
                    btnNotification.clearColorFilter();
                }
            });
    }
}