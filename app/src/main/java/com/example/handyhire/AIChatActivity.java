package com.example.handyhire;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class AIChatActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private AIChatAdapter adapter;
    private List<AIMessageModel> messageList;
    private EditText editMessage;
    private ImageButton btnSend;
    private TextView textTitle;
    private ProgressBar progressTyping;

    private AIChatService aiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_aichat);

        recyclerView = findViewById(R.id.recyclerViewChat);
        editMessage = findViewById(R.id.editMessage);
        btnSend = findViewById(R.id.btnSend);
        textTitle = findViewById(R.id.textTitle);
        progressTyping = findViewById(R.id.progressTyping);

        if (recyclerView == null || editMessage == null || btnSend == null) {
            Toast.makeText(this, "Layout error", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        textTitle.setText("AI Support");

        aiService = new AIChatService();
        messageList = new ArrayList<>();

        // FIX: Add welcome message to list FIRST (before adapter exists)
        messageList.add(new AIMessageModel(
                "Hello! I'm your HandyHire AI Assistant. Ask me anything about the app!",
                AIMessageModel.TYPE_BOT,
                System.currentTimeMillis()
        ));

        // THEN create adapter with the list that already has the welcome message
        adapter = new AIChatAdapter(messageList);
        LinearLayoutManager lm = new LinearLayoutManager(this);
        lm.setStackFromEnd(true);
        recyclerView.setLayoutManager(lm);
        recyclerView.setAdapter(adapter);

        btnSend.setOnClickListener(v -> sendMessage());
    }

    private void sendMessage() {
        String text = editMessage.getText().toString().trim();
        if (text.isEmpty()) return;

        editMessage.setText("");

        addMessage(text, AIMessageModel.TYPE_USER);

        if (progressTyping != null) {
            progressTyping.setVisibility(ProgressBar.VISIBLE);
        }
        btnSend.setEnabled(false);

        aiService.sendMessage(messageList, new AIChatService.Callback() {
            @Override
            public void onResponse(String response) {
                runOnUiThread(() -> {
                    if (progressTyping != null) progressTyping.setVisibility(ProgressBar.GONE);
                    btnSend.setEnabled(true);
                    addMessage(response, AIMessageModel.TYPE_BOT);
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    if (progressTyping != null) progressTyping.setVisibility(ProgressBar.GONE);
                    btnSend.setEnabled(true);
                    addMessage("Sorry, connection failed. Check internet.", AIMessageModel.TYPE_BOT);
                });
            }
        });
    }

    private void addMessage(String text, int type) {
        messageList.add(new AIMessageModel(text, type, System.currentTimeMillis()));
        adapter.notifyItemInserted(messageList.size() - 1);
        recyclerView.scrollToPosition(messageList.size() - 1);
    }
}