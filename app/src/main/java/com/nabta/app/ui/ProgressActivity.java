package com.nabta.app.ui;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.nabta.app.R;
import com.nabta.app.model.Goal;
import com.nabta.app.model.ProgressPoint;
import com.nabta.app.model.Stats;
import com.nabta.app.network.ApiClient;
import com.nabta.app.network.ApiService;
import com.nabta.app.network.ErrorUtils;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProgressActivity extends AppCompatActivity {

    private SwipeRefreshLayout swipeRefresh;
    private LinearLayout chartContainer;
    private TextView tvStreak, tvTotalXp, tvGoalsCompleted, tvLevel;
    private TextView tvLevelTitle, tvLevelXp, tvLevelHint, tvNoGoals;
    private ProgressBar progressLevel;
    private GoalProgressAdapter goalProgressAdapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_progress);

        bindViews();
        setupRecyclerView();

        findViewById(R.id.tvBack).setOnClickListener(v -> finish());
        swipeRefresh.setOnRefreshListener(this::loadAll);

        loadAll();
    }

    private void bindViews() {
        swipeRefresh = findViewById(R.id.swipeRefresh);
        chartContainer = findViewById(R.id.chartContainer);
        tvStreak = findViewById(R.id.tvStreak);
        tvTotalXp = findViewById(R.id.tvTotalXp);
        tvGoalsCompleted = findViewById(R.id.tvGoalsCompleted);
        tvLevel = findViewById(R.id.tvLevel);
        tvLevelTitle = findViewById(R.id.tvLevelTitle);
        tvLevelXp = findViewById(R.id.tvLevelXp);
        tvLevelHint = findViewById(R.id.tvLevelHint);
        tvNoGoals = findViewById(R.id.tvNoGoals);
        progressLevel = findViewById(R.id.progressLevel);
    }

    private void setupRecyclerView() {
        RecyclerView rv = findViewById(R.id.rvGoalProgress);
        rv.setLayoutManager(new LinearLayoutManager(this));
        goalProgressAdapter = new GoalProgressAdapter();
        rv.setAdapter(goalProgressAdapter);
    }

    // Loads stats -> weekly chart -> goals, one after another. Simple and
    // predictable in plain Java callbacks (no coroutines/RxJava in this project).
    private void loadAll() {
        swipeRefresh.setRefreshing(true);
        loadStats();
    }

    private void loadStats() {
        ApiService api = ApiClient.getService(this);
        api.getStats().enqueue(new Callback<Stats>() {
            @Override
            public void onResponse(Call<Stats> call, Response<Stats> response) {
                if (response.isSuccessful() && response.body() != null) {
                    renderStats(response.body());
                } else {
                    Toast.makeText(ProgressActivity.this, ErrorUtils.parse(response), Toast.LENGTH_LONG).show();
                }
                loadWeekly();
            }

            @Override
            public void onFailure(Call<Stats> call, Throwable t) {
                Toast.makeText(ProgressActivity.this, ErrorUtils.networkMessage(t), Toast.LENGTH_LONG).show();
                loadWeekly();
            }
        });
    }

    private void loadWeekly() {
        ApiService api = ApiClient.getService(this);
        api.getWeeklyProgress().enqueue(new Callback<List<ProgressPoint>>() {
            @Override
            public void onResponse(Call<List<ProgressPoint>> call, Response<List<ProgressPoint>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    renderChart(response.body());
                }
                loadGoals();
            }

            @Override
            public void onFailure(Call<List<ProgressPoint>> call, Throwable t) {
                loadGoals();
            }
        });
    }

    private void loadGoals() {
        ApiService api = ApiClient.getService(this);
        api.getGoals("ALL").enqueue(new Callback<List<Goal>>() {
            @Override
            public void onResponse(Call<List<Goal>> call, Response<List<Goal>> response) {
                swipeRefresh.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null) {
                    renderGoals(response.body());
                }
            }

            @Override
            public void onFailure(Call<List<Goal>> call, Throwable t) {
                swipeRefresh.setRefreshing(false);
                Toast.makeText(ProgressActivity.this, ErrorUtils.networkMessage(t), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void renderStats(Stats stats) {
        tvStreak.setText(String.valueOf(stats.getStreak()));
        tvTotalXp.setText(String.valueOf(stats.getTotalXP()));
        tvGoalsCompleted.setText(String.valueOf(stats.getGoalsCompleted()));
        tvLevel.setText(String.valueOf(stats.getLevel()));

        tvLevelTitle.setText("Level " + stats.getLevel());
        tvLevelXp.setText(stats.getTotalXP() + " XP");

        int xpIntoLevel = stats.getTotalXP() % 100;
        int xpUntilNext = 100 - xpIntoLevel;
        progressLevel.setProgress(xpIntoLevel);
        tvLevelHint.setText(xpUntilNext + " XP until your next growth stage.");
    }

    // Builds 7 simple vertical bars proportional to each day's value (0-100),
    // matching the web app's weekly bar chart.
    private void renderChart(List<ProgressPoint> points) {
        chartContainer.removeAllViews();

        int maxHeightDp = 100;
        float density = getResources().getDisplayMetrics().density;

        for (ProgressPoint point : points) {
            LinearLayout column = new LinearLayout(this);
            column.setOrientation(LinearLayout.VERTICAL);
            column.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);

            LinearLayout.LayoutParams columnParams = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.MATCH_PARENT, 1f);
            columnParams.setMargins((int) (4 * density), 0, (int) (4 * density), 0);
            column.setLayoutParams(columnParams);

            TextView valueLabel = new TextView(this);
            valueLabel.setText(point.getValue() + "%");
            valueLabel.setTextSize(9);
            valueLabel.setTextColor(getColor(R.color.text_secondary));
            valueLabel.setGravity(Gravity.CENTER);

            View bar = new View(this);
            bar.setBackgroundResource(R.drawable.bg_chart_bar);
            int barHeightPx = (int) (maxHeightDp * density * (Math.max(point.getValue(), 4) / 100f));
            LinearLayout.LayoutParams barParams = new LinearLayout.LayoutParams(
                    (int) (18 * density), barHeightPx);
            bar.setLayoutParams(barParams);

            TextView dayLabel = new TextView(this);
            dayLabel.setText(point.getDay());
            dayLabel.setTextSize(10);
            dayLabel.setTextColor(getColor(R.color.text_light));
            dayLabel.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams dayParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            dayParams.topMargin = (int) (4 * density);
            dayLabel.setLayoutParams(dayParams);

            column.addView(valueLabel);
            column.addView(bar);
            column.addView(dayLabel);

            chartContainer.addView(column);
        }
    }

    private void renderGoals(List<Goal> goals) {
        goalProgressAdapter.setGoals(goals);
        tvNoGoals.setVisibility(goals.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
