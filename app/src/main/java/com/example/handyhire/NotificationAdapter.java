package com.example.handyhire;

import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.ViewHolder> {

    private Context context;
    private List<NotificationModel> list;

    public NotificationAdapter(Context context, List<NotificationModel> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_notification, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int pos) {
        NotificationModel n = list.get(pos);

        h.textTitle.setText(n.getTitle());
        h.textBody.setText(n.getBody());
        h.textTime.setText(formatTime(n.getTimestamp()));

        if (!n.isRead()) {
            h.textTitle.setTypeface(null, Typeface.BOLD);
            h.cardView.setCardBackgroundColor(0xFFF3E5F5);
        } else {
            h.textTitle.setTypeface(null, Typeface.NORMAL);
            h.cardView.setCardBackgroundColor(0xFFFFFFFF);
        }

        h.itemView.setOnClickListener(v -> {
            NotificationHelper.markAsRead(n.getNotificationId());

            if ("message".equals(n.getType()) || "offer".equals(n.getType()) ||
                "offer_accepted".equals(n.getType()) || "offer_rejected".equals(n.getType()) ||
                "completed".equals(n.getType())) {

                Intent intent = new Intent(context, ChatActivity.class);
                intent.putExtra("chatRoomId", n.getChatRoomId());
                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() { return list.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textTitle, textBody, textTime;
        CardView cardView;

        ViewHolder(View v) {
            super(v);
            textTitle = v.findViewById(R.id.textTitle);
            textBody = v.findViewById(R.id.textBody);
            textTime = v.findViewById(R.id.textTime);
            cardView = v.findViewById(R.id.cardNotification);
        }
    }

    private String formatTime(long ts) {
        return new SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(new Date(ts));
    }
}