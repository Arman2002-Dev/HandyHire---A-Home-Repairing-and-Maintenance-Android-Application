package com.example.handyhire;

import android.os.Bundle;
import android.util.Log;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class ProposalsView extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ProposalsViewAdapter adapter;
    private List<ProposalsViewModel> proposalList;

    private FirebaseAuth auth;
    private FirebaseFirestore firestore;
    private EditText searchInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_proposals_view);

        // Initialize views
        recyclerView = findViewById(R.id.recyclerView);
        searchInput = findViewById(R.id.searchInput);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        proposalList = new ArrayList<>();
        adapter = new ProposalsViewAdapter(this, proposalList);
        recyclerView.setAdapter(adapter);

        // Initialize Firebase
        auth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        // Fetch proposals from Firestore
        fetchProposals();
    }

    private void fetchProposals() {
        String userEmail = auth.getCurrentUser().getEmail(); // Get logged-in user's email
        if (userEmail == null) {
            Toast.makeText(this, "User email not found. Please log in again.", Toast.LENGTH_SHORT).show();
            return;
        }

        firestore.collection("Proposals")
                .whereEqualTo("jobEmail", userEmail) // Filter by jobEmail matching user email
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        proposalList.clear(); // Clear previous data
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            ProposalsViewModel proposal = document.toObject(ProposalsViewModel.class);
                            proposalList.add(proposal); // Add proposal to the list
                        }
                        adapter.notifyDataSetChanged(); // Notify adapter of data changes
                    } else {
                        Toast.makeText(this, "Error fetching proposals: " + task.getException(), Toast.LENGTH_SHORT).show();
                        Log.e("ProposalsView", "Error: ", task.getException());
                    }
                });
    }
}
