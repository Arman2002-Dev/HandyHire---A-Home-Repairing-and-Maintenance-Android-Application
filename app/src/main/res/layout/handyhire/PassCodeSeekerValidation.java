package com.example.handyhire;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

public class PassCodeSeekerValidation extends AppCompatActivity {

    private EditText etDigit1, etDigit2, etDigit3, etDigit4;
    private Button btnConfirm;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_pass_code_seeker_validation);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = FirebaseFirestore.getInstance();

        // Initialize views
        etDigit1 = findViewById(R.id.etDigit1);
        etDigit2 = findViewById(R.id.etDigit2);
        etDigit3 = findViewById(R.id.etDigit3);
        etDigit4 = findViewById(R.id.etDigit4);
        btnConfirm = findViewById(R.id.btnConfirm);

        // Set button click listener
        btnConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                validatePasscode();
            }
        });
    }

    private void validatePasscode() {

        // Get the input passcode
        String digit1 = etDigit1.getText().toString().trim();
        String digit2 = etDigit2.getText().toString().trim();
        String digit3 = etDigit3.getText().toString().trim();
        String digit4 = etDigit4.getText().toString().trim();

        // Validate the passcode
        if (TextUtils.isEmpty(digit1) || TextUtils.isEmpty(digit2) ||
                TextUtils.isEmpty(digit3) || TextUtils.isEmpty(digit4)) {
            Toast.makeText(this, "Please enter all digits", Toast.LENGTH_SHORT).show();
            return;
        }

        // Combine the digits into a single passcode
        String enteredPasscode = digit1 + digit2 + digit3 + digit4;

        // Fetch the stored passcode from Firestore and validate
        db.collection("PassCodeServiceSeeker") // Change the collection name as needed
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            boolean isValid = false;
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                String storedPasscode = document.getString("PassCodeServiceSeeker");
                                if (enteredPasscode.equals(storedPasscode)) {
                                    isValid = true;
                                    break;
                                }
                            }
                            if (isValid) {
                                // Passcode is valid, navigate to the dashboard
                                Intent intent = new Intent(PassCodeSeekerValidation.this, ServiceSeeker.class);
                                startActivity(intent);
                                finish();
                            } else {
                                // Passcode is invalid
                                Toast.makeText(PassCodeSeekerValidation.this, "Invalid Passcode. Please try again.", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            // Handle error in getting documents
                            Toast.makeText(PassCodeSeekerValidation.this, "Error checking passcode. Please try again later.", Toast.LENGTH_SHORT).show();
                        }
                    }
                });

    }
}