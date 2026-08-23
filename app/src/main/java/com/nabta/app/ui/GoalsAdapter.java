package com.nabta.app.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.nabta.app.R;
import com.nabta.app.model.Goal;
import com.nabta.app.util.DateUtils;

import java.util.ArrayList;
import java.util.List;

public class GoalsAdapter extends RecyclerView.Adapter<GoalsAdapter.ViewHolder> {

    public interface Listener {
        void onCheckIn(Goal goal, int position);
        void onDelete(Goal goal, int position);
    }

    private final List<Goal> goals = new ArrayList<>();
    private final Listener listener;

    public GoalsAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setGoals(List<Goal> newGoals) {
        goals.clear();
        if (newGoals != null) goals.addAll(newGoals);
        notifyDataSetChanged();
    }

    public void addGoal(Goal goal) {
        goals.add(0, goal);
        notifyItemInserted(0);
    }

    public void removeAt(int position) {
        if (position >= 0 && position < goals.size()) {
            goals.remove(position);
            notifyItemRemoved(position);
        }
    }

    public void updateAt(Goal updated, int position) {
        if (position >= 0 && position < goals.size()) {
            goals.set(position, updated);
            notifyItemChanged(position);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_goal_full, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Goal goal = goals.get(position);

        holder.tvCategory.setText(goal.getCategory());
        holder.tvTitle.setText(goal.getTitle());
        holder.tvDescription.setText(goal.getDescription());
        holder.tvProgressPercent.setText(goal.getProgress() + "%");
        holder.progressBar.setProgress(goal.getProgress());
        holder.tvDays.setText(goal.getDays());

        boolean checkedInToday = DateUtils.isToday(goal.getLastCheckInDate());

        if (goal.isCompleted()) {
            holder.btnCheckIn.setText("Completed");
            holder.btnCheckIn.setEnabled(false);
        } else if (checkedInToday) {
            holder.btnCheckIn.setText("Checked in ✓");
            holder.btnCheckIn.setEnabled(false);
        } else {
            holder.btnCheckIn.setText("Check in today");
            holder.btnCheckIn.setEnabled(true);
        }

        holder.btnCheckIn.setOnClickListener(v -> {
            if (listener != null) listener.onCheckIn(goal, holder.getAdapterPosition());
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(goal, holder.getAdapterPosition());
        });
    }

    @Override
    public int getItemCount() {
        return goals.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategory, tvTitle, tvDescription, tvProgressPercent, tvDays, btnDelete;
        ProgressBar progressBar;
        Button btnCheckIn;

        ViewHolder(View itemView) {
            super(itemView);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvProgressPercent = itemView.findViewById(R.id.tvProgressPercent);
            tvDays = itemView.findViewById(R.id.tvDays);
            progressBar = itemView.findViewById(R.id.progressBarGoal);
            btnCheckIn = itemView.findViewById(R.id.btnCheckIn);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
