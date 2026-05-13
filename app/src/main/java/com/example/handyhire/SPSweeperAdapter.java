package com.example.handyhire;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class SPSweeperAdapter extends RecyclerView.Adapter<SPSweeperAdapter.JobViewHolder> {

    private Context context;
    private List<SPSweeperModel> jobList;

    public SPSweeperAdapter(Context context, List<SPSweeperModel> jobList) {
        this.context = context;
        this.jobList = jobList;
    }

    @NonNull
    @Override
    public JobViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_spsweeper, parent, false);
        return new JobViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull JobViewHolder holder, int position) {
        SPSweeperModel job = jobList.get(position);
        holder.jobTitleName.setText(job.getTitle());
        holder.jobPriceRate.setText(job.getPrice());
        holder.jobEmailAddress.setText(job.getUserEmail());
        holder.jobPhoneNo.setText(job.getPhone());
        holder.jobDescription.setText(job.getDescription());

        // Apply button action
        holder.applyButton.setOnClickListener(v -> {
            Intent intent = new Intent(context, ProposalForm.class);
            intent.putExtra("jobTitle", job.getTitle());
            intent.putExtra("jobEmail", job.getUserEmail());
            intent.putExtra("jobPhone", job.getPhone());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return jobList.size();
    }

    static class JobViewHolder extends RecyclerView.ViewHolder {
        TextView jobTitleName, jobPriceRate, jobEmailAddress, jobPhoneNo, jobDescription;
        Button applyButton;

        public JobViewHolder(@NonNull View itemView) {
            super(itemView);
            jobTitleName = itemView.findViewById(R.id.jobTitleName);
            jobPriceRate = itemView.findViewById(R.id.jobPriceRate);
            jobEmailAddress = itemView.findViewById(R.id.jobEmailAddress);
            jobPhoneNo = itemView.findViewById(R.id.jobPhoneNo);
            jobDescription = itemView.findViewById(R.id.jobDescription);
            applyButton = itemView.findViewById(R.id.applyButton);
        }
    }
}