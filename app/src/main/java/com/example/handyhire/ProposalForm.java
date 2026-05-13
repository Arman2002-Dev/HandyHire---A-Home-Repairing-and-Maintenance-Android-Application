package com.example.handyhire;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class ProposalForm extends AppCompatActivity {

    private EditText jobTitleField, jobEmailField, jobPhoneField, userBudgetField, userDescriptionField;
    private Button submitButton;

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_proposal_form);

        jobTitleField = findViewById(R.id.jobTitleField);
        jobEmailField = findViewById(R.id.jobEmailField);
        jobPhoneField = findViewById(R.id.jobPhoneField);
        userBudgetField = findViewById(R.id.userBudgetField);
        userDescriptionField = findViewById(R.id.userDescriptionField);
        submitButton = findViewById(R.id.submitButton);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        String jobTitle = getIntent().getStringExtra("jobTitle");
        String jobEmail = getIntent().getStringExtra("jobEmail");
        String jobPhone = getIntent().getStringExtra("jobPhone");

        String userId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;
        String userEmail = auth.getCurrentUser() != null ? auth.getCurrentUser().getEmail() : "Unknown";

        Log.d("ProposalForm", "Received Job Title: " + jobTitle);
        Log.d("ProposalForm", "Received Job Email: " + jobEmail);
        Log.d("ProposalForm", "Received Job Phone: " + jobPhone);
        Log.d("ProposalForm", "User ID (me): " + userId);

        jobTitleField.setText(jobTitle);
        jobEmailField.setText(jobEmail);
        jobPhoneField.setText(jobPhone);

        submitButton.setOnClickListener(v -> {
            String userBudget = userBudgetField.getText().toString().trim();
            String userDescription = userDescriptionField.getText().toString().trim();

            if (TextUtils.isEmpty(userBudget) || TextUtils.isEmpty(userDescription)) {
                Toast.makeText(this, "Please fill in all fields!", Toast.LENGTH_SHORT).show();
                return;
            }

            String spEmail = auth.getCurrentUser() != null ? auth.getCurrentUser().getEmail() : "Unknown User";

            Map<String, Object> proposal = new HashMap<>();
            proposal.put("jobTitle", jobTitle);
            proposal.put("jobEmail", jobEmail);
            proposal.put("jobPhone", jobPhone);
            proposal.put("userBudget", userBudget);
            proposal.put("userDescription", userDescription);
            proposal.put("sp_email", spEmail);
            proposal.put("userId", userId);

            db.collection("Proposals")
                    .add(proposal)
                    .addOnSuccessListener(documentReference -> {
                        Toast.makeText(this, "Proposal submitted successfully!", Toast.LENGTH_SHORT).show();

                        db.collection("Users").whereEqualTo("email", jobEmail).limit(1).get()
                            .addOnSuccessListener(q -> {
                                if (!q.isEmpty()) {
                                    String ownerId = q.getDocuments().get(0).getId();
                                    NotificationHelper.sendNotification(
                                        ownerId, userId, spEmail,
                                        "proposal", "New Proposal",
                                        spEmail + " submitted a proposal for " + jobTitle,
                                        null, null
                                    );
                                }
                            });

                        finish();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Failed to submit proposal: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        });
    }
}