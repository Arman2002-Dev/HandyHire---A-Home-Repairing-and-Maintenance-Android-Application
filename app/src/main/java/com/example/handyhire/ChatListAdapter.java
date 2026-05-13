package com.example.handyhire;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ChatListAdapter extends RecyclerView.Adapter<ChatListAdapter.ChatRoomHolder> {

    private Context context;
    private List<ChatRoomModel> chatRoomList;
    private String currentUserId;

    public ChatListAdapter(Context context, List<ChatRoomModel> chatRoomList) {
        this.context = context;
        this.chatRoomList = chatRoomList;
        this.currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
    }

    @NonNull
    @Override
    public ChatRoomHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_chat_room, parent, false);
        return new ChatRoomHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChatRoomHolder holder, int position) {
        ChatRoomModel room = chatRoomList.get(position);
        holder.textLastMessage.setText(room.getLastMessage());
        holder.textTime.setText(formatTime(room.getLastTimestamp()));

        List<String> participants = room.getParticipants();
        String otherUserId = null;
        if (participants != null && participants.size() == 2) {
            otherUserId = participants.get(0).equals(currentUserId) ? participants.get(1) : participants.get(0);
        }

        // Try to get cached name first, else fetch from Firestore
        String cachedName = room.getParticipantNames() != null ? room.getParticipantNames().get(otherUserId) : null;
        if (cachedName != null) {
            holder.textName.setText(cachedName);
        } else if (otherUserId != null) {
            holder.textName.setText("Loading...");
            FirebaseFirestore.getInstance().collection("Users").document(otherUserId).get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        holder.textName.setText(doc.getString("username"));
                    }
                });
        }

        final String targetUserId = otherUserId;
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, ChatActivity.class);
            intent.putExtra("receiverId", targetUserId);
            intent.putExtra("jobTitle", room.getJobTitle());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() { return chatRoomList.size(); }

    static class ChatRoomHolder extends RecyclerView.ViewHolder {
        TextView textName, textLastMessage, textTime;
        public ChatRoomHolder(@NonNull View itemView) {
            super(itemView);
            textName = itemView.findViewById(R.id.textName);
            textLastMessage = itemView.findViewById(R.id.textLastMessage);
            textTime = itemView.findViewById(R.id.textTime);
        }
    }

    private String formatTime(long timestamp) {
        return new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(new Date(timestamp));
    }
}
