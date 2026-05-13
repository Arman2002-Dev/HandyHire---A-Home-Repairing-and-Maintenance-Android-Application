package com.example.handyhire;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Register extends AppCompatActivity {

    EditText username, email, phone, password;
    Button reg_btn;
    CheckBox serviceProvide, serviceSeek;
    FirebaseAuth fAuth;
    FirebaseFirestore fStore;
    boolean valid = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        username = findViewById(R.id.regFullName);
        email = findViewById(R.id.regEmail);
        phone = findViewById(R.id.regPhone);
        password = findViewById(R.id.regPassword);
        reg_btn = findViewById(R.id.registerBtn);
        serviceProvide = findViewById(R.id.serviceProvider);
        serviceSeek = findViewById(R.id.serviceSeeker);

        fAuth = FirebaseAuth.getInstance();
        fStore = FirebaseFirestore.getInstance();

        serviceProvide.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (buttonView.isChecked()) {
                    serviceSeek.setChecked(false);
                }
            }
        });

        serviceSeek.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (buttonView.isChecked()) {
                    serviceProvide.setChecked(false);
                }
            }
        });

        reg_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkField(username);
                checkField(email);
                checkField(phone);
                checkField(password);

                if (!(serviceProvide.isChecked() || serviceSeek.isChecked())) {
                    Toast.makeText(Register.this, "Please select one", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (valid) {
                    fAuth.createUserWithEmailAndPassword(email.getText().toString(), password.getText().toString())
                            .addOnSuccessListener(new OnSuccessListener<AuthResult>() {
                                @Override
                                public void onSuccess(AuthResult authResult) {
                                    FirebaseUser user = fAuth.getCurrentUser();
                                    if (user != null) {
                                        user.sendEmailVerification().addOnCompleteListener(new OnCompleteListener<Void>() {
                                            @Override
                                            public void onComplete(@NonNull Task<Void> task) {
                                                if (task.isSuccessful()) {
                                                    Toast.makeText(Register.this, "Verification email sent. Please verify and login.", Toast.LENGTH_SHORT).show();

                                                    String id = UUID.randomUUID().toString();
                                                    DocumentReference df = fStore.collection("Users").document(user.getUid());
                                                    Map<String, Object> userMap = new HashMap<>();
                                                    userMap.put("id", id);
                                                    userMap.put("username", username.getText().toString());
                                                    userMap.put("email", email.getText().toString());
                                                    userMap.put("phone", phone.getText().toString());
                                                    userMap.put("password", password.getText().toString());

                                                    if (serviceProvide.isChecked()) {
                                                        userMap.put("ServiceProvider", "1");
                                                    }
                                                    if (serviceSeek.isChecked()) {
                                                        userMap.put("ServiceSeeker", "1");
                                                    }

                                                    df.set(userMap).addOnSuccessListener(new OnSuccessListener<Void>() {
                                                        @Override
                                                        public void onSuccess(Void unused) {
                                                            if (serviceProvide.isChecked()) {
                                                                startActivity(new Intent(getApplicationContext(), PassCodeCreation.class));
                                                                finish();
                                                            }
                                                            if (serviceSeek.isChecked()) {
                                                                startActivity(new Intent(getApplicationContext(), PassCodeCreationSeeker.class));
                                                                finish();
                                                            }
                                                        }
                                                    }).addOnFailureListener(new OnFailureListener() {
                                                        @Override
                                                        public void onFailure(@NonNull Exception e) {
                                                            Toast.makeText(Register.this, "Failed to save user data: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                                        }
                                                    });

                                                } else {
                                                    Toast.makeText(Register.this, "Failed to send verification email.", Toast.LENGTH_SHORT).show();
                                                }
                                            }
                                        });
                                    }
                                }
                            }).addOnFailureListener(new OnFailureListener() {
                                @Override
                                public void onFailure(@NonNull Exception e) {
                                    Toast.makeText(Register.this, e.getMessage(), Toast.LENGTH_SHORT).show();
                                    Log.d("Error", e.getMessage());
                                }
                            });
                }
            }
        });
    }

    public boolean checkField(EditText textField) {
        if (textField.getText().toString().isEmpty()) {
            textField.setError("Field cannot be empty");
            valid = false;
        } else {
            valid = true;
        }
        return valid;
    }
}