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

public class HiringInvitesAdapter extends RecyclerView.Adapter<HiringInvitesAdapter.ProposalViewHolder> {

    private final Context context;
    private final List<HiringInvitesModel> proposalList;

    public HiringInvitesAdapter(Context context, List<HiringInvitesModel> proposalList) {
        this.context = context;
        this.proposalList = proposalList;
    }

    @NonNull
    @Override
    public ProposalViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_proposalsview, parent, false);
        return new ProposalViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProposalViewHolder holder, int position) {
        HiringInvitesModel proposal = proposalList.get(position);

        holder.jobTitle.setText(proposal.getJobTitle());
        holder.jobPrice.setText(proposal.getUserBudget());
        holder.jobEmail.setText(proposal.getJobEmail());
        holder.jobPhone.setText(proposal.getJobPhone());
        holder.jobDescription.setText(proposal.getUserDescription());

        // NEW: Chat/Message Button - Starts communication with Seeker
        holder.chatButton.setOnClickListener(v -> {
            if (proposal.getUserId() != null) {
                Intent intent = new Intent(context, ChatActivity.class);
                intent.putExtra("receiverId", proposal.getUserId());
                intent.putExtra("jobTitle", proposal.getJobTitle());
                context.startActivity(intent);
            } else {
                Toast.makeText(context, "User ID missing for this job", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return proposalList.size();
    }

    public static class ProposalViewHolder extends RecyclerView.ViewHolder {

        TextView jobTitle, jobPrice, jobEmail, jobPhone, jobDescription;
        Button chatButton; // Add chat button
        
        public ProposalViewHolder(@NonNull View itemView) {
            super(itemView);
            jobTitle = itemView.findViewById(R.id.jobTitleName);
            jobPrice = itemView.findViewById(R.id.jobPriceRate);
            jobEmail = itemView.findViewById(R.id.jobEmailAddress);
            jobPhone = itemView.findViewById(R.id.jobPhoneNo);
            jobDescription = itemView.findViewById(R.id.jobDescription);
            chatButton = itemView.findViewById(R.id.chatButton); // Match new ID
        }
    }
}
