package com.example.handyhire;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AIChatAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private List<AIMessageModel> messageList;

    public AIChatAdapter(List<AIMessageModel> messageList) {
        this.messageList = messageList;
    }

    @Override
    public int getItemViewType(int position) {
        return messageList.get(position).getType();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == AIMessageModel.TYPE_USER) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_ai_user_message, parent, false);
            return new UserViewHolder(view);
        } else {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_ai_bot_message, parent, false);
            return new BotViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        AIMessageModel msg = messageList.get(position);
        if (holder.getItemViewType() == AIMessageModel.TYPE_USER) {
            ((UserViewHolder) holder).bind(msg);
        } else {
            ((BotViewHolder) holder).bind(msg);
        }
    }

    @Override
    public int getItemCount() {
        return messageList.size();
    }

    static class UserViewHolder extends RecyclerView.ViewHolder {
        TextView textMessage, textTime;
        UserViewHolder(View itemView) {
            super(itemView);
            textMessage = itemView.findViewById(R.id.textMessage);
            textTime = itemView.findViewById(R.id.textTime);
        }
        void bind(AIMessageModel msg) {
            textMessage.setText(msg.getMessage());
            textTime.setText(formatTime(msg.getTimestamp()));
        }
    }

    static class BotViewHolder extends RecyclerView.ViewHolder {
        TextView textMessage, textTime;
        BotViewHolder(View itemView) {
            super(itemView);
            textMessage = itemView.findViewById(R.id.textMessage);
            textTime = itemView.findViewById(R.id.textTime);
        }
        void bind(AIMessageModel msg) {
            textMessage.setText(msg.getMessage());
            textTime.setText(formatTime(msg.getTimestamp()));
        }
    }

    private static String formatTime(long timestamp) {
        return new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(new Date(timestamp));
    }
}