package com.example.handyhire;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class FCMTokenManager {
    public static void updateToken(String token) {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() == null) return;
        String uid = auth.getCurrentUser().getUid();
        Map<String, Object> data = new HashMap<>();
        data.put("fcmToken", token);
        FirebaseFirestore.getInstance().collection("Users").document(uid).update(data)
            .addOnFailureListener(e -> {
                // If update fails (doc might not exist), try set
                FirebaseFirestore.getInstance().collection("Users").document(uid).set(data, com.google.firebase.firestore.SetOptions.merge());
            });
    }
}
