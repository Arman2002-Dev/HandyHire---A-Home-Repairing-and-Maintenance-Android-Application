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
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class PassCodeCreation extends AppCompatActivity {

    private EditText etDigit1, etDigit2, etDigit3, etDigit4;
    private Button btnConfirm;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_pass_code_creation);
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
                savePasscode();
            }
        });
    }

    private void savePasscode() {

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
        String passcode = digit1 + digit2 + digit3 + digit4;

        // Create a data map to store the passcode
        Map<String, Object> userPasscode = new HashMap<>();
        userPasscode.put("PassCodeServiceProvider", passcode);

        // Store the passcode in Firestore under a unique document ID
        db.collection("PassCodeServiceProvider") // Change the collection name as needed
                .add(userPasscode)
                .addOnCompleteListener(new OnCompleteListener<DocumentReference>() {
                    @Override
                    public void onComplete(@NonNull com.google.android.gms.tasks.Task<DocumentReference> task) {
                        if (task.isSuccessful()) {
                            Toast.makeText(PassCodeCreation.this, "Passcode saved successfully", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(getApplicationContext(), Login.class));
                            finish();
                        } else {
                            Toast.makeText(PassCodeCreation.this, "Error saving passcode", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }
}