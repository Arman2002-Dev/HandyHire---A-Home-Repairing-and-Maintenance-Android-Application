package com.example.handyhire;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class ReviewActivity extends AppCompatActivity {

    private RatingBar ratingBar;
    private EditText editReviewText;
    private Button btnSubmitReview;

    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private String providerId, jobTitle, offerId;
    private String myName = "User";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_review);

        ratingBar = findViewById(R.id.ratingBar);
        editReviewText = findViewById(R.id.editReviewText);
        btnSubmitReview = findViewById(R.id.btnSubmitReview);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        providerId = getIntent().getStringExtra("providerId");
        jobTitle = getIntent().getStringExtra("jobTitle");
        offerId = getIntent().getStringExtra("offerId");

        if (providerId == null || offerId == null) {
            Toast.makeText(this, "Invalid review session", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadMyName();
        btnSubmitReview.setOnClickListener(v -> submitReview());
    }

    private void loadMyName() {
        String uid = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;
        if (uid == null) return;
        db.collection("Users").document(uid).get()
            .addOnSuccessListener(doc -> {
                if (doc.exists()) myName = doc.getString("username");
                if (myName == null) myName = "User";
            });
    }

    private void submitReview() {
        float rating = ratingBar.getRating();
        String text = editReviewText.getText().toString().trim();

        if (rating == 0) {
            Toast.makeText(this, "Please select a star rating", Toast.LENGTH_SHORT).show();
            return;
        }

        String seekerId = auth.getCurrentUser().getUid();
        String reviewId = db.collection("reviews").document().getId();
        long now = System.currentTimeMillis();

        ReviewModel review = new ReviewModel(
                reviewId, seekerId, providerId, offerId, jobTitle, rating, text, now
        );

        db.collection("reviews").document(reviewId).set(review)
            .addOnSuccessListener(aVoid -> {
                Map<String, Object> update = new HashMap<>();
                update.put("reviewed", true);
                db.collection("offers").document(offerId).update(update);

                updateProviderRating(providerId, rating);

                NotificationHelper.sendNotification(
                    providerId, seekerId, myName,
                    "review", "New Review",
                    "You received a " + (int) rating + "-star review for " + jobTitle,
                    null, offerId
                );

                Toast.makeText(this, "Review submitted! Thank you.", Toast.LENGTH_SHORT).show();
                finish();
            })
            .addOnFailureListener(e ->
                Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show()
            );
    }

    private void updateProviderRating(String providerId, float newRating) {
        db.collection("reviews")
            .whereEqualTo("providerId", providerId)
            .get()
            .addOnSuccessListener(snapshots -> {
                double total = newRating;
                int count = 1;
                for (DocumentSnapshot doc : snapshots.getDocuments()) {
                    Double r = doc.getDouble("rating");
                    if (r != null) {
                        total += r;
                        count++;
                    }
                }
                float avg = (float) (total / count);

                Map<String, Object> data = new HashMap<>();
                data.put("averageRating", avg);
                data.put("totalReviews", count);
                db.collection("Users").document(providerId).update(data);
            });
    }
}