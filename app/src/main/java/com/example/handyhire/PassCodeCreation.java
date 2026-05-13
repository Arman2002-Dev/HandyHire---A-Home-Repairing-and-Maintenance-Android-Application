package com.example.handyhire;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.KeyEvent;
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
import com.google.firebase.auth.FirebaseAuth;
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

        etDigit1 = findViewById(R.id.etDigit1);
        etDigit2 = findViewById(R.id.etDigit2);
        etDigit3 = findViewById(R.id.etDigit3);
        etDigit4 = findViewById(R.id.etDigit4);
        btnConfirm = findViewById(R.id.btnConfirm);

        setupAutoFocus(etDigit1, etDigit2, null);
        setupAutoFocus(etDigit2, etDigit3, etDigit1);
        setupAutoFocus(etDigit3, etDigit4, etDigit2);
        setupAutoFocus(etDigit4, null, etDigit3);

        btnConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                savePasscode();
            }
        });
    }

    private void setupAutoFocus(final EditText currentEditText, final EditText nextEditText, final EditText previousEditText) {
        currentEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                if (s.length() == 1 && nextEditText != null) {
                    nextEditText.requestFocus();
                }
            }
        });

        currentEditText.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if (keyCode == KeyEvent.KEYCODE_DEL && event.getAction() == KeyEvent.ACTION_DOWN) {
                    if (currentEditText.getText().toString().trim().isEmpty() && previousEditText != null) {
                        previousEditText.requestFocus();
                        return true;
                    }
                }
                return false;
            }
        });
    }

    private void savePasscode() {
        String digit1 = etDigit1.getText().toString().trim();
        String digit2 = etDigit2.getText().toString().trim();
        String digit3 = etDigit3.getText().toString().trim();
        String digit4 = etDigit4.getText().toString().trim();

        if (TextUtils.isEmpty(digit1) || TextUtils.isEmpty(digit2) ||
                TextUtils.isEmpty(digit3) || TextUtils.isEmpty(digit4)) {
            Toast.makeText(this, "Please enter all digits", Toast.LENGTH_SHORT).show();
            return;
        }

        String passcode = digit1 + digit2 + digit3 + digit4;

        Map<String, Object> userPasscode = new HashMap<>();
        userPasscode.put("PassCodeServiceProvider", passcode);

        db.collection("PassCodeServiceProvider")
                .add(userPasscode)
                .addOnCompleteListener(new OnCompleteListener<DocumentReference>() {
                    @Override
                    public void onComplete(@NonNull com.google.android.gms.tasks.Task<DocumentReference> task) {
                        if (task.isSuccessful()) {
                            Toast.makeText(PassCodeCreation.this, "Passcode saved successfully. Please verify your email before logging in.", Toast.LENGTH_LONG).show();
                            
                            // Sign out the user — they must verify email and login again
                            FirebaseAuth.getInstance().signOut();
                            
                            Intent intent = new Intent(getApplicationContext(), Login.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(intent);
                            finish();
                        } else {
                            Toast.makeText(PassCodeCreation.this, "Error saving passcode", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }
}