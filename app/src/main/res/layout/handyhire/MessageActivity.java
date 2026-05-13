package com.example.handyhire;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentChange;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class MessageActivity extends AppCompatActivity {

    private RecyclerView chatRecyclerView;
    private EditText messageInput;
    private Button sendMessageButton;

    private FirebaseFirestore db;
    private ChatAdapter messageAdapter;
    private List<MessageModel> messageList;

    private String loggedInUserEmail;
    private String jobPosterName;
    private String jobPosterEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_message);

        chatRecyclerView = findViewById(R.id.chatRecyclerView);
        messageInput = findViewById(R.id.messageInput);
        sendMessageButton = findViewById(R.id.sendMessageButton);

        chatRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        messageList = new ArrayList<>();
        messageAdapter = new ChatAdapter(this, messageList);
        chatRecyclerView.setAdapter(messageAdapter);

        db = FirebaseFirestore.getInstance();

        // Get intent extras
        jobPosterName = getIntent().getStringExtra("jobPosterName");
        jobPosterEmail = getIntent().getStringExtra("jobPosterEmail");
        loggedInUserEmail = "logged_in_user@example.com"; // Replace with FirebaseAuth logic if applicable

        if (jobPosterName == null || jobPosterEmail == null) {
            Toast.makeText(this, "Missing job details!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadMessages();
        sendMessageButton.setOnClickListener(v -> sendMessage());
    }

    private void loadMessages() {
        CollectionReference messagesRef = db.collection("Messages");

        messagesRef.addSnapshotListener((querySnapshot, error) -> {
            if (error != null) {
                Log.e("MessageActivity", "Error fetching messages: " + error.getMessage());
                return;
            }
            if (querySnapshot != null) {
                for (DocumentChange change : querySnapshot.getDocumentChanges()) {
                    if (change.getType() == DocumentChange.Type.ADDED) {
                        MessageModel message = change.getDocument().toObject(MessageModel.class);
                        if (message.getReceiverEmail().equals(loggedInUserEmail) ||
                                message.getSenderEmail().equals(loggedInUserEmail)) {
                            messageList.add(message);
                            messageAdapter.notifyItemInserted(messageList.size() - 1);
                            chatRecyclerView.scrollToPosition(messageList.size() - 1);
                        }
                    }
                }
            }
        });
    }

    private void sendMessage() {
        String messageText = messageInput.getText().toString().trim();
        if (!messageText.isEmpty()) {
            MessageModel message = new MessageModel(
                    loggedInUserEmail, jobPosterEmail, messageText
            );

            db.collection("Messages").add(message)
                    .addOnSuccessListener(documentReference -> messageInput.setText(""))
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Failed to send message!", Toast.LENGTH_SHORT).show();
                        Log.e("MessageActivity", "Error sending message: " + e.getMessage());
                    });
        }
    }
}
