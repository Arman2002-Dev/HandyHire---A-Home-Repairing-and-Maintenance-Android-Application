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

public class SPJobListingAdapter extends RecyclerView.Adapter<SPJobListingAdapter.JobViewHolder> {

    private Context context;
    private List<SPJobListingModel> jobList;

    public SPJobListingAdapter(Context context, List<SPJobListingModel> jobList) {
        this.context = context;
        this.jobList = jobList;
    }

    @NonNull
    @Override
    public JobViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_spjoblisting, parent, false);
        return new JobViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull JobViewHolder holder, int position) {
        SPJobListingModel job = jobList.get(position);
        if (job == null) return;

        // Safe text setting with null checks
        holder.jobTitle.setText(job.getTitle() != null ? job.getTitle() : "No Title");
        holder.jobBudget.setText(job.getBudget() != null ? job.getBudget() : "N/A");
        holder.jobEmail.setText(job.getUserEmail() != null ? job.getUserEmail() : "N/A");
        holder.jobPhone.setText(job.getPhone() != null ? job.getPhone() : "N/A");
        holder.jobDescription.setText(job.getDescription() != null ? job.getDescription() : "No Description");

        holder.applyButton.setOnClickListener(v -> {
            try {
                Intent intent = new Intent(context, ProposalForm.class);
                intent.putExtra("jobTitle", job.getTitle() != null ? job.getTitle() : "");
                intent.putExtra("jobEmail", job.getUserEmail() != null ? job.getUserEmail() : "");
                intent.putExtra("jobPhone", job.getPhone() != null ? job.getPhone() : "");
                context.startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(context, "Proposal form not available", Toast.LENGTH_SHORT).show();
            }
        });

        holder.chatButton.setOnClickListener(v -> {
            if (job.getUserId() != null && !job.getUserId().isEmpty()) {
                try {
                    Intent intent = new Intent(context, ChatActivity.class);
                    intent.putExtra("receiverId", job.getUserId());
                    intent.putExtra("jobTitle", job.getTitle() != null ? job.getTitle() : "");
                    context.startActivity(intent);
                } catch (Exception e) {
                    Toast.makeText(context, "Chat feature coming soon!", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(context, "User ID missing for this job", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return jobList != null ? jobList.size() : 0;
    }

    public static class JobViewHolder extends RecyclerView.ViewHolder {
        TextView jobTitle, jobBudget, jobEmail, jobPhone, jobDescription;
        Button applyButton, chatButton;

        public JobViewHolder(@NonNull View itemView) {
            super(itemView);
            jobTitle = itemView.findViewById(R.id.jobTitleName);
            jobBudget = itemView.findViewById(R.id.jobPriceRate);
            jobEmail = itemView.findViewById(R.id.jobEmailAddress);
            jobPhone = itemView.findViewById(R.id.jobPhoneNo);
            jobDescription = itemView.findViewById(R.id.jobDescription);
            applyButton = itemView.findViewById(R.id.applyButton);
            chatButton = itemView.findViewById(R.id.chatButton);
        }
    }
}