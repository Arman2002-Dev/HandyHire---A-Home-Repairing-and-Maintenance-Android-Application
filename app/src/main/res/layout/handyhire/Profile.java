package com.example.handyhire;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.HashMap;
import java.util.Map;

public class Profile extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;

    private ImageView imageProfile;
    private TextView username, email, phone;
    private Button editBtn;

    private FirebaseAuth auth;
    private FirebaseFirestore firestore;
    private StorageReference storageReference;

    private Uri imageUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Initialize views
        imageProfile = findViewById(R.id.imageProfile);
        username = findViewById(R.id.username);
        email = findViewById(R.id.email);
        phone = findViewById(R.id.phone);
        editBtn = findViewById(R.id.editbtn);

        // Initialize Firebase
        auth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();
        storageReference = FirebaseStorage.getInstance().getReference("ProfilePictures");

        // Load user data from Firestore
        loadUserData();

        // Handle profile image click
        imageProfile.setOnClickListener(v -> openImagePicker());

        // Handle edit button click
        editBtn.setOnClickListener(v -> {
//            Intent intent = new Intent(ProfileActivity.this, EditProfileActivity.class);
//            startActivity(intent);
        });
    }

    // Method to load user data from Firestore
    private void loadUserData() {
        String userId = auth.getCurrentUser().getUid();

        firestore.collection("Users").document(userId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        username.setText(documentSnapshot.getString("username"));
                        email.setText(documentSnapshot.getString("email"));
                        phone.setText(documentSnapshot.getString("phone"));

                        String profileImageUrl = documentSnapshot.getString("profileImage");
                        if (profileImageUrl != null && !profileImageUrl.isEmpty()) {
                            imageProfile.setImageURI(Uri.parse(profileImageUrl)); // Set image from URI
                        }
                    } else {
                        Toast.makeText(Profile.this, "User data not found.", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(Profile.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    // Method to open image picker
    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            imageUri = data.getData(); // Get the selected image URI
            imageProfile.setImageURI(imageUri); // Display the image in the ImageView
            uploadImageToFirebase();
        }
    }

    // Method to upload the selected image to Firebase Storage
    private void uploadImageToFirebase() {
        if (imageUri != null) {
            String userId = auth.getCurrentUser().getUid();
            StorageReference fileRef = storageReference.child(userId + ".jpg");

            fileRef.putFile(imageUri)
                    .addOnSuccessListener(taskSnapshot -> fileRef.getDownloadUrl().addOnSuccessListener(uri -> {
                        String downloadUrl = uri.toString();
                        saveImageUrlToFirestore(downloadUrl); // Save the image URL to Firestore
                        Toast.makeText(Profile.this, "Profile image updated successfully.", Toast.LENGTH_SHORT).show();
                    }))
                    .addOnFailureListener(e -> Toast.makeText(Profile.this, "Image upload failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        }
    }

    // Method to save the uploaded image URL to Firestore
    private void saveImageUrlToFirestore(String imageUrl) {
        String userId = auth.getCurrentUser().getUid();

        Map<String, Object> updateData = new HashMap<>();
        updateData.put("profileImage", imageUrl);

        firestore.collection("Users").document(userId).update(updateData)
                .addOnSuccessListener(aVoid -> Toast.makeText(Profile.this, "Image URL saved to Firestore.", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(Profile.this, "Failed to save image URL: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}