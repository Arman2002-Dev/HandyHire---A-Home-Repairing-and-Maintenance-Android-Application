package com.example.handyhire;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class JobLintingAdapter extends RecyclerView.Adapter<JobLintingAdapter.JobViewHolder> {

    private Context context;
    private List<JobListingModel> jobList;
    private List<JobListingModel> jobListFull; // For search functionality

    public JobLintingAdapter(Context context, List<JobListingModel> jobList) {
        this.context = context;
        this.jobList = jobList;
        this.jobListFull = new ArrayList<>(jobList); // Initialize with full list
    }

    @NonNull
    @Override
    public JobViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_service_listing, parent, false);
        return new JobViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull JobViewHolder holder, int position) {
        JobListingModel job = jobList.get(position);
        holder.jobTitleName.setText(job.getTitle());
        holder.jobPriceRate.setText(job.getPrice());
        holder.jobEmailAddress.setText(job.getEmail());
        holder.jobPhoneNo.setText(job.getPhone());
        holder.jobDescription.setText(job.getDescription());

        // Navigate to proposal writing layout on button click
        holder.applyButton.setOnClickListener(v -> {
//            Intent intent = new Intent(context, ProposalWritingActivity.class);
//            intent.putExtra("jobTitle", job.getTitle());
//            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return jobList.size();
    }

    public void filter(String query) {
        jobList.clear();
        if (query.isEmpty()) {
            jobList.addAll(jobListFull);
        } else {
            for (JobListingModel job : jobListFull) {
                if (job.getTitle().toLowerCase().contains(query.toLowerCase()) ||
                        job.getDescription().toLowerCase().contains(query.toLowerCase())) {
                    jobList.add(job);
                }
            }
        }
        notifyDataSetChanged();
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