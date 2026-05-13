package com.example.handyhire;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class ViewReviewsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TextView textAvgRating;
    private FirebaseFirestore db;
    private List<ReviewModel> reviewList;
    private ReviewsAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_reviews);

        recyclerView = findViewById(R.id.recyclerReviews);
        textAvgRating = findViewById(R.id.textAvgRating);
        db = FirebaseFirestore.getInstance();

        String providerId = getIntent().getStringExtra("providerId");
        if (providerId == null) {
            Toast.makeText(this, "No provider specified", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        reviewList = new ArrayList<>();
        adapter = new ReviewsAdapter(this, reviewList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        loadReviews(providerId);
    }

    private void loadReviews(String providerId) {
        db.collection("reviews")
            .whereEqualTo("providerId", providerId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener(snapshots -> {
                reviewList.clear();
                float total = 0;
                for (DocumentSnapshot doc : snapshots.getDocuments()) {
                    ReviewModel r = doc.toObject(ReviewModel.class);
                    if (r != null) {
                        reviewList.add(r);
                        total += r.getRating();
                    }
                }
                adapter.notifyDataSetChanged();

                if (!reviewList.isEmpty()) {
                    float avg = total / reviewList.size();
                    textAvgRating.setText(String.format("★ %.1f (%d reviews)", avg, reviewList.size()));
                } else {
                    textAvgRating.setText("No reviews yet");
                }
            });
    }
}