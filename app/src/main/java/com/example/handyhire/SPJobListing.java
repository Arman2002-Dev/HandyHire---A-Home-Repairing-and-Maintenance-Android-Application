package com.example.handyhire;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class SPJobListing extends AppCompatActivity {

    private RecyclerView recyclerView;
    private SPJobListingAdapter jobAdapter;
    private List<SPJobListingModel> jobList;
    private EditText searchInput;

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Defensive: catch any layout inflation errors
        try {
            setContentView(R.layout.activity_spjob_listing);
        } catch (Exception e) {
            Toast.makeText(this, "Layout error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
            finish();
            return;
        }

        recyclerView = findViewById(R.id.recyclerView);
        searchInput = findViewById(R.id.searchInput);

        if (recyclerView == null || searchInput == null) {
            Toast.makeText(this, "View initialization failed", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        jobList = new ArrayList<>();
        jobAdapter = new SPJobListingAdapter(this, jobList);
        recyclerView.setAdapter(jobAdapter);

        db = FirebaseFirestore.getInstance();
        fetchJobs();

        // Search functionality
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterJobs(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void fetchJobs() {
        if (db == null) {
            Toast.makeText(this, "Database not initialized", Toast.LENGTH_SHORT).show();
            return;
        }
        
        db.collection("JobPosting")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        jobList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            if (document == null) continue;
                            try {
                                SPJobListingModel job = document.toObject(SPJobListingModel.class);
                                if (job != null) {
                                    jobList.add(job);
                                }
                            } catch (Exception e) {
                                // Skip documents that can't be parsed
                                e.printStackTrace();
                            }
                        }
                        jobAdapter.notifyDataSetChanged();
                    } else {
                        Toast.makeText(SPJobListing.this, "Failed to load jobs", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(SPJobListing.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void filterJobs(String query) {
        if (query == null) return;
        
        List<SPJobListingModel> filteredList = new ArrayList<>();
        for (SPJobListingModel job : jobList) {
            if (job == null) continue;
            
            String title = job.getTitle() != null ? job.getTitle().toLowerCase() : "";
            String desc = job.getDescription() != null ? job.getDescription().toLowerCase() : "";
            String search = query.toLowerCase();
            
            if (title.contains(search) || desc.contains(search)) {
                filteredList.add(job);
            }
        }
        jobAdapter = new SPJobListingAdapter(this, filteredList);
        recyclerView.setAdapter(jobAdapter);
    }
}