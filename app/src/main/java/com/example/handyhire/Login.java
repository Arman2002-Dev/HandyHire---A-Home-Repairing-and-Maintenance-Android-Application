package com.example.handyhire;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class Login extends AppCompatActivity {

    EditText login_email, login_password;
    TextView register, forgot;
    Button login;

    FirebaseAuth fAuth;
    FirebaseFirestore fStore;

    Boolean valid = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        login_email = findViewById(R.id.loginEmail);
        login_password = findViewById(R.id.loginPassword);
        login = findViewById(R.id.loginBtn);
//        forgot = findViewById(R.id.forgotPassword);

        fAuth = FirebaseAuth.getInstance();
        fStore = FirebaseFirestore.getInstance();

//        forgot.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                Toast.makeText(Login.this, "Forgot Password Clicked", Toast.LENGTH_SHORT).show();
//            }
//        });

        login.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkField(login_email);
                checkField(login_password);

                if (valid) {
                    fAuth.signInWithEmailAndPassword(login_email.getText().toString(), login_password.getText().toString())
                            .addOnSuccessListener(new OnSuccessListener<AuthResult>() {
                                @Override
                                public void onSuccess(AuthResult authResult) {
                                    FirebaseUser user = fAuth.getCurrentUser();
                                    if (user != null && user.isEmailVerified()) {
                                        Toast.makeText(Login.this, "Logged in Successfully", Toast.LENGTH_SHORT).show();
                                        checkUserAccessLevel(user.getUid());
                                    } else {
                                        Toast.makeText(Login.this, "Please verify your email address before logging in.", Toast.LENGTH_SHORT).show();
                                        fAuth.signOut();
                                    }
                                }
                            }).addOnFailureListener(new OnFailureListener() {
                                @Override
                                public void onFailure(@NonNull Exception e) {
                                    Toast.makeText(Login.this, e.getMessage(), Toast.LENGTH_SHORT).show();
                                }
                            });
                }
            }
        });

        register = findViewById(R.id.loginRegister);
        register.setOnClickListener(v -> {
            startActivity(new Intent(getApplicationContext(), Register.class));
        });
    }

    private void checkUserAccessLevel(String uid) {
        DocumentReference df = fStore.collection("Users").document(uid);
        df.get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
            @Override
            public void onSuccess(DocumentSnapshot documentSnapshot) {
                Log.d("TAG", "onSuccess: " + documentSnapshot.getData());
                if (documentSnapshot.getString("ServiceProvier") != null) {
                    startActivity(new Intent(getApplicationContext(), PassCode.class));
                    finish();
                }
                if (documentSnapshot.getString("ServiceSeeker") != null) {
                    startActivity(new Intent(getApplicationContext(), PassCodeSeekerValidation.class));
                    finish();
                }
            }
        });
    }

    private void checkField(EditText textField) {
        if (textField.getText().toString().isEmpty()) {
            textField.setError("Field cannot be empty");
            valid = false;
        } else {
            valid = true;
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        FirebaseUser currentUser = fAuth.getCurrentUser();
        if (currentUser != null) {
            if (!currentUser.isEmailVerified()) {
                Toast.makeText(this, "Please verify your email before logging in.", Toast.LENGTH_LONG).show();
                fAuth.signOut();
                return;
            }
            
            DocumentReference df = FirebaseFirestore.getInstance().collection("Users").document(currentUser.getUid());
            df.get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                @Override
                public void onSuccess(DocumentSnapshot documentSnapshot) {
                    if (documentSnapshot.getString("ServiceProvider") != null) {
                        startActivity(new Intent(getApplicationContext(), PassCode.class));
                        finish();
                    }
                    if (documentSnapshot.getString("ServiceSeeker") != null) {
                        startActivity(new Intent(getApplicationContext(), PassCodeSeekerValidation.class));
                        finish();
                    }
                }
            }).addOnFailureListener(new OnFailureListener() {
                @Override
                public void onFailure(@NonNull Exception e) {
                    fAuth.signOut();
                    startActivity(new Intent(getApplicationContext(), Login.class));
                    finish();
                }
            });
        }
    }
}