package com.example.handyhire;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class Cook extends AppCompatActivity {

    private RecyclerView recyclerView;
    private CookAdapter jobAdapter;
    private List<CookModel> jobList;
    private FirebaseFirestore firestore;
    private EditText searchInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_spcook);

        // Initialize views
        recyclerView = findViewById(R.id.recyclerView);
        searchInput = findViewById(R.id.searchInput);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Initialize Firestore and job list
        firestore = FirebaseFirestore.getInstance();
        jobList = new ArrayList<>();
        jobAdapter = new CookAdapter(this, jobList);
        recyclerView.setAdapter(jobAdapter);

        // Fetch cook-related jobs from Firestore
        fetchCookJobs();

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

    private void fetchCookJobs() {
        firestore.collection("Services")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    jobList.clear();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        CookModel job = document.toObject(CookModel.class);
                        if (job.getTitle().toLowerCase().contains("cook") ||
                                job.getDescription().toLowerCase().contains("cook") ||
                                job.getTitle().toLowerCase().contains("chef") ||
                                job.getDescription().toLowerCase().contains("chef") ||
                                job.getTitle().toLowerCase().contains("cooking") ||
                                job.getDescription().toLowerCase().contains("cooking")) {
                            jobList.add(job);
                        }
                    }
                    jobAdapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    // Handle error
                });
    }

    private void filterJobs(String query) {
        List<CookModel> filteredList = new ArrayList<>();
        for (CookModel job : jobList) {
            if (job.getTitle().toLowerCase().contains(query.toLowerCase()) ||
                    job.getDescription().toLowerCase().contains(query.toLowerCase())) {
                filteredList.add(job);
            }
        }
        jobAdapter = new CookAdapter(this, filteredList);
        recyclerView.setAdapter(jobAdapter);
    }
}