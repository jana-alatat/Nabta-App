package com.nabta.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.nabta.app.R;
import com.nabta.app.model.DashboardResponse;
import com.nabta.app.model.Goal;
import com.nabta.app.network.ApiClient;
import com.nabta.app.network.ApiService;
import com.nabta.app.network.ErrorUtils;
import com.nabta.app.util.SessionManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DashboardActivity extends AppCompatActivity implements GoalAdapter.OnCheckInClickListener {

    private SwipeRefreshLayout swipeRefresh;
    private TextView tvWelcome, tvLevel, tvXpLabel, tvTodayPercent, tvTodayMessage;
    private TextView tvStreak, tvGoalsCompleted, tvTotalXp, tvDaysGrowing;
    private TextView tvNoGoals, tvNoActivity;
    private ProgressBar progressXp, progressToday;

    private GoalAdapter goalAdapter;
    private ActivityAdapter activityAdapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        bindViews();
        setupRecyclerViews();

        findViewById(R.id.tvLogout).setOnClickListener(v -> logout());

        findViewById(R.id.tvAddGoal).setOnClickListener(v ->
                startActivity(new Intent(this, GoalsActivity.class)));

        findViewById(R.id.tvViewAllProgress).setOnClickListener(v ->
                startActivity(new Intent(this, ProgressActivity.class)));

        findViewById(R.id.tvProfile).setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class)));

        swipeRefresh.setOnRefreshListener(this::loadDashboard);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // onResume always runs right after onCreate too, so this single call
        // covers both first launch AND coming back from Goals after
        // creating/checking in/deleting a goal there.
        loadDashboard();
    }

    private void bindViews() {
        swipeRefresh = findViewById(R.id.swipeRefresh);
        tvWelcome = findViewById(R.id.tvWelcome);
        tvLevel = findViewById(R.id.tvLevel);
        tvXpLabel = findViewById(R.id.tvXpLabel);
        tvTodayPercent = findViewById(R.id.tvTodayPercent);
        tvTodayMessage = findViewById(R.id.tvTodayMessage);
        tvStreak = findViewById(R.id.tvStreak);
        tvGoalsCompleted = findViewById(R.id.tvGoalsCompleted);
        tvTotalXp = findViewById(R.id.tvTotalXp);
        tvDaysGrowing = findViewById(R.id.tvDaysGrowing);
        tvNoGoals = findViewById(R.id.tvNoGoals);
        tvNoActivity = findViewById(R.id.tvNoActivity);
        progressXp = findViewById(R.id.progressXp);
        progressToday = findViewById(R.id.progressToday);
    }

    private void setupRecyclerViews() {
        RecyclerView rvGoals = findViewById(R.id.rvGoals);
        rvGoals.setLayoutManager(new LinearLayoutManager(this));
        goalAdapter = new GoalAdapter(this);
        rvGoals.setAdapter(goalAdapter);

        RecyclerView rvActivity = findViewById(R.id.rvActivity);
        rvActivity.setLayoutManager(new LinearLayoutManager(this));
        activityAdapter = new ActivityAdapter();
        rvActivity.setAdapter(activityAdapter);
    }

    private void loadDashboard() {
        swipeRefresh.setRefreshing(true);

        ApiService api = ApiClient.getService(this);
        api.getDashboard().enqueue(new Callback<DashboardResponse>() {
            @Override
            public void onResponse(Call<DashboardResponse> call, Response<DashboardResponse> response) {
                swipeRefresh.setRefreshing(false);

                if (response.isSuccessful() && response.body() != null) {
                    render(response.body());
                } else if (response.code() == 401) {
                    SessionManager.clear(DashboardActivity.this);
                    goToLogin();
                } else {
                    Toast.makeText(DashboardActivity.this, ErrorUtils.parse(response), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<DashboardResponse> call, Throwable t) {
                swipeRefresh.setRefreshing(false);
                Toast.makeText(DashboardActivity.this, ErrorUtils.networkMessage(t), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void render(DashboardResponse data) {
        tvWelcome.setText("Good morning, " + data.getUser().getName() + ".");
        tvLevel.setText("Level " + data.getUser().getLevel());
        tvXpLabel.setText(data.getUser().getXpUntilNextLevel() + " XP until your next growth stage");
        progressXp.setProgress(data.getUser().getXpIntoLevelPercent());

        tvTodayPercent.setText(data.getToday().getCompletionPercent() + "%");
        progressToday.setProgress(data.getToday().getCompletionPercent());
        tvTodayMessage.setText(data.getToday().getCompletionPercent() >= 100
                ? "Amazing! You've completed all your goals today."
                : "You're doing great. Keep growing!");

        tvStreak.setText(String.valueOf(data.getStats().getStreak()));
        tvGoalsCompleted.setText(String.valueOf(data.getStats().getGoalsCompleted()));
        tvTotalXp.setText(String.valueOf(data.getStats().getTotalXP()));
        tvDaysGrowing.setText(String.valueOf(data.getStats().getDaysGrowing()));

        boolean hasGoals = data.getGoals() != null && !data.getGoals().isEmpty();
        tvNoGoals.setVisibility(hasGoals ? View.GONE : View.VISIBLE);
        goalAdapter.setGoals(data.getGoals());

        boolean hasActivity = data.getRecentActivity() != null && !data.getRecentActivity().isEmpty();
        tvNoActivity.setVisibility(hasActivity ? View.GONE : View.VISIBLE);
        activityAdapter.setItems(data.getRecentActivity());
    }

    @Override
    public void onCheckIn(Goal goal, int position) {
        ApiService api = ApiClient.getService(this);
        api.checkInGoal(goal.getId()).enqueue(new Callback<Goal>() {
            @Override
            public void onResponse(Call<Goal> call, Response<Goal> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // Refresh the whole dashboard so XP, streak, and the activity
                    // feed all stay in sync with this check-in — mirrors the web app.
                    loadDashboard();
                } else {
                    Toast.makeText(DashboardActivity.this, ErrorUtils.parse(response), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Goal> call, Throwable t) {
                Toast.makeText(DashboardActivity.this, ErrorUtils.networkMessage(t), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void logout() {
        SessionManager.clear(this);
        goToLogin();
    }

    private void goToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
