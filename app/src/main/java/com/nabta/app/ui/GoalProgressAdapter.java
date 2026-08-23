package com.nabta.app.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.nabta.app.R;
import com.nabta.app.model.Goal;

import java.util.ArrayList;
import java.util.List;

public class GoalProgressAdapter extends RecyclerView.Adapter<GoalProgressAdapter.ViewHolder> {

    private final List<Goal> goals = new ArrayList<>();

    public void setGoals(List<Goal> newGoals) {
        goals.clear();
        if (newGoals != null) goals.addAll(newGoals);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_goal_progress, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Goal goal = goals.get(position);
        holder.tvTitle.setText(goal.getTitle());
        holder.tvPercent.setText(goal.getProgress() + "%");
        holder.progressBar.setProgress(goal.getProgress());
        holder.tvDays.setText(goal.getDays());
    }

    @Override
    public int getItemCount() {
        return goals.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvPercent, tvDays;
        ProgressBar progressBar;

        ViewHolder(View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvPercent = itemView.findViewById(R.id.tvPercent);
            tvDays = itemView.findViewById(R.id.tvDays);
            progressBar = itemView.findViewById(R.id.progressBar);
        }
    }
}
