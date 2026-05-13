package com.example.handyhire;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ConstructionAdapter extends RecyclerView.Adapter<ConstructionAdapter.JobViewHolder> {

    private Context context;
    private List<ConstructionModel> jobList;

    public ConstructionAdapter(Context context, List<ConstructionModel> jobList) {
        this.context = context;
        this.jobList = jobList;
    }

    @NonNull
    @Override
    public JobViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_construction, parent, false);
        return new JobViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull JobViewHolder holder, int position) {
        ConstructionModel job = jobList.get(position);
        holder.jobTitleName.setText(job.getTitle());
        holder.jobPriceRate.setText(job.getPrice());
        holder.jobEmailAddress.setText(job.getUserEmail());
        holder.jobPhoneNo.setText(job.getPhone());
        holder.jobDescription.setText(job.getDescription());

        // Handle "Apply For Job" button click
        holder.applyButton.setOnClickListener(v -> {
            Intent intent = new Intent(context, HireMe.class);
            intent.putExtra("jobTitle", job.getTitle());
            intent.putExtra("jobEmail", job.getUserEmail());
            intent.putExtra("jobPhone", job.getPhone());
            context.startActivity(intent);
        });

        // NEW: Chat/Message Button - Starts communication with Seeker
        holder.chatButton.setOnClickListener(v -> {
            if (job.getUserId() != null) {
                Intent intent = new Intent(context, ChatActivity.class);
                intent.putExtra("receiverId", job.getUserId());
                intent.putExtra("jobTitle", job.getTitle());
                context.startActivity(intent);
            } else {
                Toast.makeText(context, "User ID missing for this job", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return jobList.size();
    }

    static class JobViewHolder extends RecyclerView.ViewHolder {
        TextView jobTitleName, jobPriceRate, jobEmailAddress, jobPhoneNo, jobDescription;
        Button applyButton, chatButton;

        public JobViewHolder(@NonNull View itemView) {
            super(itemView);
            jobTitleName = itemView.findViewById(R.id.jobTitleName);
            jobPriceRate = itemView.findViewById(R.id.jobPriceRate);
            jobEmailAddress = itemView.findViewById(R.id.jobEmailAddress);
            jobPhoneNo = itemView.findViewById(R.id.jobPhoneNo);
            jobDescription = itemView.findViewById(R.id.jobDescription);
            applyButton = itemView.findViewById(R.id.applyButton);
            chatButton = itemView.findViewById(R.id.chatButton); // Match new ID
        }
    }
}