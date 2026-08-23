package com.nabta.app.ui;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.nabta.app.R;
import com.nabta.app.model.Goal;
import com.nabta.app.network.ApiClient;
import com.nabta.app.network.ApiService;
import com.nabta.app.network.ErrorUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class GoalsActivity extends AppCompatActivity implements GoalsAdapter.Listener {

    private static final String[] FILTERS = {"ALL", "HEALTH", "LEARNING", "PERSONAL", "WORK"};
    private static final String[] CATEGORIES = {"HEALTH", "LEARNING", "PERSONAL", "WORK"};

    private String activeFilter = "ALL";

    private SwipeRefreshLayout swipeRefresh;
    private LinearLayout filterContainer;
    private TextView tvEmpty, tvActiveCount, tvCompletedCount, tvAverageProgress;
    private GoalsAdapter adapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_goals);

        swipeRefresh = findViewById(R.id.swipeRefresh);
        filterContainer = findViewById(R.id.filterContainer);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvActiveCount = findViewById(R.id.tvActiveCount);
        tvCompletedCount = findViewById(R.id.tvCompletedCount);
        tvAverageProgress = findViewById(R.id.tvAverageProgress);

        RecyclerView rvGoals = findViewById(R.id.rvGoals);
        rvGoals.setLayoutManager(new LinearLayoutManager(this));
        adapter = new GoalsAdapter(this);
        rvGoals.setAdapter(adapter);

        findViewById(R.id.tvBack).setOnClickListener(v -> finish());
        findViewById(R.id.tvAddGoal).setOnClickListener(v -> showAddGoalDialog());

        swipeRefresh.setOnRefreshListener(this::loadGoals);

        buildFilterChips();
        loadGoals();
    }

    private void buildFilterChips() {
        filterContainer.removeAllViews();

        for (String filter : FILTERS) {
            TextView chip = new TextView(this);
            chip.setText(filter.charAt(0) + filter.substring(1).toLowerCase());
            chip.setTextSize(12);
            chip.setPadding(dp(16), dp(8), dp(16), dp(8));
            chip.setTextColor(getColor(filter.equals(activeFilter) ? R.color.white : R.color.text_secondary));
            chip.setBackgroundResource(filter.equals(activeFilter) ? R.drawable.bg_chip_active : R.drawable.bg_chip_inactive);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            params.setMarginEnd(dp(8));
            chip.setLayoutParams(params);

            chip.setOnClickListener(v -> {
                activeFilter = filter;
                buildFilterChips();
                loadGoals();
            });

            filterContainer.addView(chip);
        }
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    private void loadGoals() {
        swipeRefresh.setRefreshing(true);

        ApiService api = ApiClient.getService(this);
        api.getGoals(activeFilter).enqueue(new Callback<List<Goal>>() {
            @Override
            public void onResponse(Call<List<Goal>> call, Response<List<Goal>> response) {
                swipeRefresh.setRefreshing(false);

                if (response.isSuccessful() && response.body() != null) {
                    render(response.body());
                } else {
                    Toast.makeText(GoalsActivity.this, ErrorUtils.parse(response), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<List<Goal>> call, Throwable t) {
                swipeRefresh.setRefreshing(false);
                Toast.makeText(GoalsActivity.this, ErrorUtils.networkMessage(t), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void render(List<Goal> goals) {
        adapter.setGoals(goals);
        tvEmpty.setVisibility(goals.isEmpty() ? View.VISIBLE : View.GONE);

        int completed = 0;
        int totalProgress = 0;
        for (Goal g : goals) {
            if (g.isCompleted()) completed++;
            totalProgress += g.getProgress();
        }

        tvActiveCount.setText(String.valueOf(goals.size()));
        tvCompletedCount.setText(String.valueOf(completed));
        tvAverageProgress.setText((goals.isEmpty() ? 0 : totalProgress / goals.size()) + "%");
    }

    // ---------- Add goal dialog ----------

    private void showAddGoalDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_goal, null);

        Spinner spinnerCategory = dialogView.findViewById(R.id.spinnerCategory);
        EditText etTitle = dialogView.findViewById(R.id.etTitle);
        EditText etDescription = dialogView.findViewById(R.id.etDescription);
        EditText etTargetDays = dialogView.findViewById(R.id.etTargetDays);

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, new ArrayList<>(Arrays.asList(CATEGORIES)));
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(spinnerAdapter);

        new AlertDialog.Builder(this)
                .setTitle("New goal")
                .setView(dialogView)
                .setPositiveButton("Create", (dialog, which) -> {
                    String title = etTitle.getText().toString().trim();
                    String description = etDescription.getText().toString().trim();
                    String targetDaysStr = etTargetDays.getText().toString().trim();
                    String category = (String) spinnerCategory.getSelectedItem();

                    if (TextUtils.isEmpty(title)) {
                        Toast.makeText(this, "Please enter a goal title.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int targetDays = 5;
                    try {
                        if (!TextUtils.isEmpty(targetDaysStr)) targetDays = Integer.parseInt(targetDaysStr);
                    } catch (NumberFormatException ignored) {
                        // fall back to default of 5
                    }

                    createGoal(category, title, description, targetDays);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void createGoal(String category, String title, String description, int targetDays) {
        ApiService api = ApiClient.getService(this);
        api.createGoal(new Goal.Body(category, title, description, targetDays)).enqueue(new Callback<Goal>() {
            @Override
            public void onResponse(Call<Goal> call, Response<Goal> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // Only splice the new goal into the visible list if it matches
                    // the active filter — otherwise just leave the list as-is.
                    if (activeFilter.equals("ALL") || activeFilter.equals(response.body().getCategory())) {
                        adapter.addGoal(response.body());
                        tvEmpty.setVisibility(View.GONE);
                    }
                    Toast.makeText(GoalsActivity.this, "Goal created.", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(GoalsActivity.this, ErrorUtils.parse(response), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<Goal> call, Throwable t) {
                Toast.makeText(GoalsActivity.this, ErrorUtils.networkMessage(t), Toast.LENGTH_LONG).show();
            }
        });
    }

    // ---------- GoalsAdapter.Listener ----------

    @Override
    public void onCheckIn(Goal goal, int position) {
        ApiService api = ApiClient.getService(this);
        api.checkInGoal(goal.getId()).enqueue(new Callback<Goal>() {
            @Override
            public void onResponse(Call<Goal> call, Response<Goal> response) {
                if (response.isSuccessful() && response.body() != null) {
                    adapter.updateAt(response.body(), position);
                } else {
                    Toast.makeText(GoalsActivity.this, ErrorUtils.parse(response), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Goal> call, Throwable t) {
                Toast.makeText(GoalsActivity.this, ErrorUtils.networkMessage(t), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onDelete(Goal goal, int position) {
        new AlertDialog.Builder(this)
                .setTitle("Delete goal?")
                .setMessage("\"" + goal.getTitle() + "\" will be permanently deleted.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    ApiService api = ApiClient.getService(this);
                    api.deleteGoal(goal.getId()).enqueue(new Callback<Map<String, String>>() {
                        @Override
                        public void onResponse(Call<Map<String, String>> call,
                                                Response<Map<String, String>> response) {
                            if (response.isSuccessful()) {
                                adapter.removeAt(position);
                                if (adapter.getItemCount() == 0) tvEmpty.setVisibility(View.VISIBLE);
                            } else {
                                Toast.makeText(GoalsActivity.this, ErrorUtils.parse(response), Toast.LENGTH_LONG).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<Map<String, String>> call, Throwable t) {
                            Toast.makeText(GoalsActivity.this, ErrorUtils.networkMessage(t), Toast.LENGTH_LONG).show();
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
