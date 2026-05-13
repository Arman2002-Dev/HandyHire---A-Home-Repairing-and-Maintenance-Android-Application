package com.example.handyhire;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class ChatListActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ChatListAdapter adapter;
    private List<ChatRoomModel> chatRoomList;
    private TextView textEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat_list);

        recyclerView = findViewById(R.id.recyclerViewChatList);
        textEmpty = findViewById(R.id.textEmpty);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        chatRoomList = new ArrayList<>();
        adapter = new ChatListAdapter(this, chatRoomList);
        recyclerView.setAdapter(adapter);

        loadChatRooms();
    }

    private void loadChatRooms() {
        String currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        FirebaseFirestore.getInstance().collection("chatRooms")
            .whereArrayContains("participants", currentUserId)
            .orderBy("lastTimestamp", Query.Direction.DESCENDING)
            .addSnapshotListener((snapshots, error) -> {
                if (error != null || snapshots == null) return;
                chatRoomList.clear();
                for (com.google.firebase.firestore.DocumentSnapshot doc : snapshots.getDocuments()) {
                    ChatRoomModel room = doc.toObject(ChatRoomModel.class);
                    if (room != null) {
                        room.setChatRoomId(doc.getId());
                        chatRoomList.add(room);
                    }
                }
                textEmpty.setVisibility(chatRoomList.isEmpty() ? TextView.VISIBLE : TextView.GONE);
                adapter.notifyDataSetChanged();
            });
    }
}
