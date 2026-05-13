package com.example.handyhire;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReviewsAdapter extends RecyclerView.Adapter<ReviewsAdapter.ViewHolder> {

    private Context context;
    private List<ReviewModel> list;

    public ReviewsAdapter(Context context, List<ReviewModel> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_review, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int pos) {
        ReviewModel r = list.get(pos);
        h.ratingBar.setRating(r.getRating());
        h.textReview.setText(r.getReviewText());
        h.textJob.setText(r.getJobTitle());
        h.textDate.setText(new SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                .format(new Date(r.getTimestamp())));
    }

    @Override
    public int getItemCount() { return list.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        RatingBar ratingBar;
        TextView textReview, textJob, textDate;
        ViewHolder(View v) {
            super(v);
            ratingBar = v.findViewById(R.id.ratingBarSmall);
            textReview = v.findViewById(R.id.textReview);
            textJob = v.findViewById(R.id.textJobTitle);
            textDate = v.findViewById(R.id.textDate);
        }
    }
}