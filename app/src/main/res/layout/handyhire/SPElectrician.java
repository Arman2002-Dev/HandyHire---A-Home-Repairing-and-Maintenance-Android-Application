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

public class SPElectrician extends AppCompatActivity {

    private RecyclerView recyclerView;
    private SPElectricianAdapter jobAdapter;
    private List<SPElectricianModel> jobList;
    private FirebaseFirestore firestore;
    private EditText searchInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_spelectrician);

        // Initialize views
        recyclerView = findViewById(R.id.recyclerView);
        searchInput = findViewById(R.id.searchInput);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Initialize Firestore and job list
        firestore = FirebaseFirestore.getInstance();
        jobList = new ArrayList<>();
        jobAdapter = new SPElectricianAdapter(this, jobList);
        recyclerView.setAdapter(jobAdapter);

        // Fetch electrician-related jobs from Firestore
        fetchElectricianJobs();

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

    private void fetchElectricianJobs() {
        firestore.collection("JobPosting")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    jobList.clear();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        SPElectricianModel job = document.toObject(SPElectricianModel.class);
                        if (job.getTitle().toLowerCase().contains("electric") ||
                                job.getDescription().toLowerCase().contains("electric")) {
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
        List<SPElectricianModel> filteredList = new ArrayList<>();
        for (SPElectricianModel job : jobList) {
            if (job.getTitle().toLowerCase().contains(query.toLowerCase()) ||
                    job.getDescription().toLowerCase().contains(query.toLowerCase())) {
                filteredList.add(job);
            }
        }
        jobAdapter = new SPElectricianAdapter(this, filteredList);
        recyclerView.setAdapter(jobAdapter);
    }
}