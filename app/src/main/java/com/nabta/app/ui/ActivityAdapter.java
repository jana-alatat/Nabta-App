package com.nabta.app.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.nabta.app.R;
import com.nabta.app.model.ActivityItem;
import com.nabta.app.util.DateUtils;

import java.util.ArrayList;
import java.util.List;

public class ActivityAdapter extends RecyclerView.Adapter<ActivityAdapter.ViewHolder> {

    private final List<ActivityItem> items = new ArrayList<>();

    public void setItems(List<ActivityItem> newItems) {
        items.clear();
        if (newItems != null) items.addAll(newItems);
        notifyDataSetChanged();
    }

    private String iconFor(String type) {
        if (type == null) return "•";
        switch (type) {
            case "goal_completed": return "✓";
            case "xp_earned": return "✦";
            case "plant_growth": return "🌱";
            case "goal_created": return "🎯";
            case "goal_checkin": return "📅";
            default: return "•";
        }
    }

    private String titleFor(String type) {
        if (type == null) return "Activity";
        switch (type) {
            case "goal_completed": return "Goal completed";
            case "xp_earned": return "XP earned";
            case "plant_growth": return "Your plant grew";
            case "goal_created": return "New goal";
            case "goal_checkin": return "Daily check-in";
            default: return "Activity";
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_activity, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ActivityItem item = items.get(position);

        holder.tvIcon.setText(iconFor(item.getType()));
        holder.tvTitle.setText(titleFor(item.getType()));
        holder.tvMessage.setText(item.getMessage());
        holder.tvTime.setText(DateUtils.timeAgo(item.getCreatedAt()));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvIcon, tvTitle, tvMessage, tvTime;

        ViewHolder(View itemView) {
            super(itemView);
            tvIcon = itemView.findViewById(R.id.tvIcon);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvMessage = itemView.findViewById(R.id.tvMessage);
            tvTime = itemView.findViewById(R.id.tvTime);
        }
    }
}
