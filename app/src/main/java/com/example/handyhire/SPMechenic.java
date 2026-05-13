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

public class SPMechenic extends AppCompatActivity {

    private RecyclerView recyclerView;
    private SPMechenicAdapter jobAdapter;
    private List<SPMechenicModel> jobList;
    private FirebaseFirestore firestore;
    private EditText searchInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_spmechenic);

        // Initialize views
        recyclerView = findViewById(R.id.recyclerView);
        searchInput = findViewById(R.id.searchInput);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Initialize Firestore and job list
        firestore = FirebaseFirestore.getInstance();
        jobList = new ArrayList<>();
        jobAdapter = new SPMechenicAdapter(this, jobList);
        recyclerView.setAdapter(jobAdapter);

        // Fetch mechanic-related jobs from Firestore
        fetchMechanicJobs();

        // Implement search functionality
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

    private void fetchMechanicJobs() {
        firestore.collection("JobPosting")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    jobList.clear();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        SPMechenicModel job = document.toObject(SPMechenicModel.class);
                        if (job.getTitle().toLowerCase().contains("mechanic") ||
                                job.getDescription().toLowerCase().contains("mechanic") ||
                                job.getTitle().toLowerCase().contains("motor") ||
                                job.getDescription().toLowerCase().contains("motor") ||
                                job.getTitle().toLowerCase().contains("mechanical") ||
                                job.getDescription().toLowerCase().contains("mechanical")) {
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
        List<SPMechenicModel> filteredList = new ArrayList<>();
        for (SPMechenicModel job : jobList) {
            if (job.getTitle().toLowerCase().contains(query.toLowerCase()) ||
                    job.getDescription().toLowerCase().contains(query.toLowerCase())) {
                filteredList.add(job);
            }
        }
        jobAdapter = new SPMechenicAdapter(this, filteredList);
        recyclerView.setAdapter(jobAdapter);
    }
}