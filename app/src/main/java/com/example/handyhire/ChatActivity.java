package com.example.handyhire;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentChange;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.SetOptions;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChatActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private MessageAdapter messageAdapter;
    private List<MessageModel> messageList;
    private EditText editMessage;
    private ImageButton btnSend;
    private TextView textChatName;
    private ImageButton btnSendOffer;

    private CardView offerBanner;
    private TextView textOfferAmount, textOfferDesc, textOfferStatus;
    private Button btnAcceptOffer, btnRejectOffer, btnMarkComplete, btnLeaveReview;
    private LinearLayout offerActionRow;

    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private String currentUserId;
    private String receiverId;
    private String chatRoomId;
    private String jobTitle;
    private String myName = "User";

    private OfferModel currentOffer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        receiverId = getIntent().getStringExtra("receiverId");
        jobTitle = getIntent().getStringExtra("jobTitle");
        String incomingChatRoomId = getIntent().getStringExtra("chatRoomId");

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        currentUserId = auth.getCurrentUser().getUid();

        if (incomingChatRoomId != null && !incomingChatRoomId.isEmpty()) {
            chatRoomId = incomingChatRoomId;
            String[] parts = chatRoomId.split("_");
            if (parts.length == 2) {
                receiverId = parts[0].equals(currentUserId) ? parts[1] : parts[0];
            }
        } else if (receiverId != null && !receiverId.isEmpty()) {
            chatRoomId = currentUserId.compareTo(receiverId) < 0
                    ? currentUserId + "_" + receiverId
                    : receiverId + "_" + currentUserId;
        } else {
            Toast.makeText(this, "Chat information missing", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadMyName();
        initViews();
        setupRecyclerView();
        listenForMessages();
        loadReceiverInfo();
        listenForActiveOffer();
    }

    private void loadMyName() {
        db.collection("Users").document(currentUserId).get()
            .addOnSuccessListener(doc -> {
                if (doc.exists()) {
                    myName = doc.getString("username");
                    if (myName == null) myName = "User";
                }
            });
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerViewChat);
        editMessage = findViewById(R.id.editMessage);
        btnSend = findViewById(R.id.btnSend);
        textChatName = findViewById(R.id.textChatName);
        btnSendOffer = findViewById(R.id.btnSendOffer);

        offerBanner = findViewById(R.id.offerBanner);
        textOfferAmount = findViewById(R.id.textOfferAmount);
        textOfferDesc = findViewById(R.id.textOfferDesc);
        textOfferStatus = findViewById(R.id.textOfferStatus);
        btnAcceptOffer = findViewById(R.id.btnAcceptOffer);
        btnRejectOffer = findViewById(R.id.btnRejectOffer);
        btnMarkComplete = findViewById(R.id.btnMarkComplete);
        btnLeaveReview = findViewById(R.id.btnLeaveReview);
        offerActionRow = findViewById(R.id.offerActionRow);

        if (jobTitle != null && !jobTitle.isEmpty()) {
            textChatName.setText(jobTitle);
        }

        btnSend.setOnClickListener(v -> sendMessage());
        btnSendOffer.setOnClickListener(v -> showSendOfferDialog());

        btnAcceptOffer.setOnClickListener(v -> respondToOffer("accepted"));
        btnRejectOffer.setOnClickListener(v -> respondToOffer("rejected"));
        btnMarkComplete.setOnClickListener(v -> markJobComplete());
        btnLeaveReview.setOnClickListener(v -> openReviewScreen());
    }

    private void setupRecyclerView() {
        messageList = new ArrayList<>();
        messageAdapter = new MessageAdapter(messageList);
        LinearLayoutManager lm = new LinearLayoutManager(this);
        lm.setStackFromEnd(true);
        recyclerView.setLayoutManager(lm);
        recyclerView.setAdapter(messageAdapter);
    }

    private void loadReceiverInfo() {
        if (receiverId == null) return;
        db.collection("Users").document(receiverId).get()
            .addOnSuccessListener(doc -> {
                if (doc.exists()) {
                    String name = doc.getString("username");
                    if (name != null) {
                        textChatName.setText(jobTitle != null ? name + " - " + jobTitle : name);
                    }
                }
            });
    }

    private void listenForMessages() {
        db.collection("chats").document(chatRoomId).collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener((snapshots, error) -> {
                if (error != null || snapshots == null) return;
                for (DocumentChange dc : snapshots.getDocumentChanges()) {
                    if (dc.getType() == DocumentChange.Type.ADDED) {
                        MessageModel msg = dc.getDocument().toObject(MessageModel.class);
                        msg.setMessageId(dc.getDocument().getId());
                        messageList.add(msg);
                        messageAdapter.notifyItemInserted(messageList.size() - 1);
                        recyclerView.scrollToPosition(messageList.size() - 1);
                    }
                }
            });
    }

    private void sendMessage() {
        String text = editMessage.getText().toString().trim();
        if (text.isEmpty()) return;
        editMessage.setText("");

        long timestamp = System.currentTimeMillis();
        String msgId = db.collection("chats").document(chatRoomId).collection("messages").document().getId();

        MessageModel message = new MessageModel(msgId, currentUserId, receiverId, text, timestamp, false);

        db.collection("chats").document(chatRoomId).collection("messages").document(msgId)
            .set(message)
            .addOnSuccessListener(aVoid -> {
                updateChatRoomMeta(text, timestamp);
                NotificationHelper.sendNotification(
                    receiverId, currentUserId, myName,
                    "message", "New message from " + myName,
                    text, chatRoomId, null
                );
            })
            .addOnFailureListener(e -> Toast.makeText(ChatActivity.this, "Failed to send message", Toast.LENGTH_SHORT).show());
    }

    private void updateChatRoomMeta(String lastMessage, long timestamp) {
        db.collection("Users").document(currentUserId).get()
            .addOnSuccessListener(doc -> {
                String name = doc.exists() ? doc.getString("username") : "User";
                myName = name;
                Map<String, Object> data = new HashMap<>();
                data.put("participants", Arrays.asList(currentUserId, receiverId));
                data.put("participantNames." + currentUserId, name);
                data.put("lastMessage", lastMessage);
                data.put("lastTimestamp", timestamp);
                data.put("jobTitle", jobTitle != null ? jobTitle : "");
                db.collection("chatRooms").document(chatRoomId).set(data, SetOptions.merge());
            });
    }

    private void showSendOfferDialog() {
        if (currentOffer != null && !currentOffer.getStatus().equals("completed") && !currentOffer.getStatus().equals("rejected")) {
            Toast.makeText(this, "An active offer already exists", Toast.LENGTH_SHORT).show();
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_send_offer, null);
        builder.setView(view);

        EditText edtAmount = view.findViewById(R.id.edtOfferAmount);
        EditText edtDesc = view.findViewById(R.id.edtOfferDescription);
        Button btnSend = view.findViewById(R.id.btnDialogSendOffer);

        AlertDialog dialog = builder.create();

        btnSend.setOnClickListener(v -> {
            String amount = edtAmount.getText().toString().trim();
            String desc = edtDesc.getText().toString().trim();

            if (amount.isEmpty()) {
                edtAmount.setError("Required");
                return;
            }

            String offerId = db.collection("offers").document().getId();
            long now = System.currentTimeMillis();

            OfferModel offer = new OfferModel(
                    offerId, chatRoomId, currentUserId, receiverId,
                    jobTitle != null ? jobTitle : "", amount, desc, now
            );

            db.collection("offers").document(offerId).set(offer)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Offer sent!", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    sendSystemMessage("Sent an offer: " + amount);
                    NotificationHelper.sendNotification(
                        receiverId, currentUserId, myName,
                        "offer", "New Job Offer",
                        myName + " sent an offer: " + amount,
                        chatRoomId, offerId
                    );
                })
                .addOnFailureListener(e ->
                    Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
        });

        dialog.show();
    }

    private void listenForActiveOffer() {
        db.collection("offers")
            .whereEqualTo("chatRoomId", chatRoomId)
            .addSnapshotListener((snapshots, error) -> {
                if (error != null) {
                    Log.e("OfferDebug", "Error: " + error.getMessage());
                    offerBanner.setVisibility(View.GONE);
                    return;
                }

                if (snapshots == null || snapshots.isEmpty()) {
                    offerBanner.setVisibility(View.GONE);
                    return;
                }

                OfferModel latestOffer = null;
                long latestTime = 0;

                for (DocumentSnapshot doc : snapshots.getDocuments()) {
                    OfferModel offer = doc.toObject(OfferModel.class);
                    if (offer != null && offer.getTimestamp() > latestTime) {
                        latestTime = offer.getTimestamp();
                        latestOffer = offer;
                    }
                }

                currentOffer = latestOffer;
                if (currentOffer == null) {
                    offerBanner.setVisibility(View.GONE);
                    return;
                }

                runOnUiThread(() -> renderOfferBanner());
            });
    }

    private void renderOfferBanner() {
        offerBanner.setVisibility(View.VISIBLE);
        textOfferAmount.setText("Offer: " + currentOffer.getAmount());
        textOfferDesc.setText(currentOffer.getDescription());
        textOfferStatus.setText("Status: " + currentOffer.getStatus().toUpperCase());

        String status = currentOffer.getStatus();
        boolean isSeeker = currentUserId.equals(currentOffer.getSeekerId());
        boolean isProvider = currentUserId.equals(currentOffer.getProviderId());

        btnAcceptOffer.setVisibility(View.GONE);
        btnRejectOffer.setVisibility(View.GONE);
        btnMarkComplete.setVisibility(View.GONE);
        btnLeaveReview.setVisibility(View.GONE);

        if (status.equals("pending") && isProvider) {
            btnAcceptOffer.setVisibility(View.VISIBLE);
            btnRejectOffer.setVisibility(View.VISIBLE);
        } else if (status.equals("accepted") && isSeeker) {
            btnMarkComplete.setVisibility(View.VISIBLE);
        } else if (status.equals("completed")) {
            textOfferStatus.setText("Status: COMPLETED ✓");
            if (isSeeker) {
                db.collection("reviews")
                    .whereEqualTo("offerId", currentOffer.getOfferId())
                    .get()
                    .addOnSuccessListener(snap -> {
                        if (snap.isEmpty()) {
                            btnLeaveReview.setVisibility(View.VISIBLE);
                        }
                    });
            }
        } else if (status.equals("rejected")) {
            textOfferStatus.setText("Status: REJECTED ✗");
        }
    }

    private void respondToOffer(String newStatus) {
        if (currentOffer == null) return;

        Map<String, Object> update = new HashMap<>();
        update.put("status", newStatus);

        db.collection("offers").document(currentOffer.getOfferId()).update(update)
            .addOnSuccessListener(aVoid -> {
                Toast.makeText(this, "Offer " + newStatus, Toast.LENGTH_SHORT).show();
                sendSystemMessage("Offer " + newStatus + " by provider");

                String recipient = currentOffer.getSeekerId();
                String title = "Offer " + newStatus.substring(0, 1).toUpperCase() + newStatus.substring(1);
                NotificationHelper.sendNotification(
                    recipient, currentUserId, myName,
                    "offer_" + newStatus, title,
                    "Your offer for " + currentOffer.getJobTitle() + " was " + newStatus,
                    chatRoomId, currentOffer.getOfferId()
                );
            });
    }

    private void markJobComplete() {
        if (currentOffer == null) return;

        Map<String, Object> update = new HashMap<>();
        update.put("status", "completed");
        update.put("completedAt", System.currentTimeMillis());

        db.collection("offers").document(currentOffer.getOfferId()).update(update)
            .addOnSuccessListener(aVoid -> {
                Toast.makeText(this, "Marked as complete!", Toast.LENGTH_SHORT).show();
                sendSystemMessage("Job marked as completed. Please leave a review.");

                NotificationHelper.sendNotification(
                    currentOffer.getProviderId(), currentUserId, myName,
                    "completed", "Job Completed",
                    myName + " marked the job as complete.",
                    chatRoomId, currentOffer.getOfferId()
                );
            });
    }

    private void openReviewScreen() {
        if (currentOffer == null) return;
        Intent intent = new Intent(this, ReviewActivity.class);
        intent.putExtra("providerId", currentOffer.getProviderId());
        intent.putExtra("jobTitle", currentOffer.getJobTitle());
        intent.putExtra("offerId", currentOffer.getOfferId());
        startActivity(intent);
    }

    private void sendSystemMessage(String text) {
        long timestamp = System.currentTimeMillis();
        String msgId = db.collection("chats").document(chatRoomId).collection("messages").document().getId();
        MessageModel msg = new MessageModel(msgId, currentUserId, receiverId, text, timestamp, false);
        db.collection("chats").document(chatRoomId).collection("messages").document(msgId).set(msg);
        updateChatRoomMeta(text, timestamp);
    }
}