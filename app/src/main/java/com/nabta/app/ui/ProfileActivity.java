package com.nabta.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.nabta.app.R;
import com.nabta.app.model.Settings;
import com.nabta.app.model.Stats;
import com.nabta.app.model.User;
import com.nabta.app.network.ApiClient;
import com.nabta.app.network.ApiService;
import com.nabta.app.network.ErrorUtils;
import com.nabta.app.util.DateUtils;
import com.nabta.app.util.SessionManager;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvAvatar, tvName, tvEmail, tvStreak, tvGoalsDone, tvTotalXp;
    private TextView tvDisplayName, tvDisplayEmail, tvMemberSince, tvEditProfile;
    private LinearLayout viewModeFields, editModeFields;
    private EditText etName, etEmail;
    private Switch switchReminders, switchGrowthNotifications, switchQuietMode;

    // Guards against the switches firing their listener while we're just
    // setting their initial checked state from the server response.
    private boolean suppressSettingsCallback = false;

    private User currentUser;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        bindViews();

        findViewById(R.id.tvBack).setOnClickListener(v -> finish());
        findViewById(R.id.tvLogout).setOnClickListener(v -> logout());
        findViewById(R.id.btnLogoutBottom).setOnClickListener(v -> logout());

        tvEditProfile.setOnClickListener(v -> enterEditMode());
        findViewById(R.id.btnCancel).setOnClickListener(v -> exitEditMode());
        findViewById(R.id.btnSave).setOnClickListener(v -> saveProfile());

        setupSettingsSwitches();

        loadProfile();
        loadStats();
    }

    private void bindViews() {
        tvAvatar = findViewById(R.id.tvAvatar);
        tvName = findViewById(R.id.tvName);
        tvEmail = findViewById(R.id.tvEmail);
        tvStreak = findViewById(R.id.tvStreak);
        tvGoalsDone = findViewById(R.id.tvGoalsDone);
        tvTotalXp = findViewById(R.id.tvTotalXp);
        tvDisplayName = findViewById(R.id.tvDisplayName);
        tvDisplayEmail = findViewById(R.id.tvDisplayEmail);
        tvMemberSince = findViewById(R.id.tvMemberSince);
        tvEditProfile = findViewById(R.id.tvEditProfile);
        viewModeFields = findViewById(R.id.viewModeFields);
        editModeFields = findViewById(R.id.editModeFields);
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        switchReminders = findViewById(R.id.switchReminders);
        switchGrowthNotifications = findViewById(R.id.switchGrowthNotifications);
        switchQuietMode = findViewById(R.id.switchQuietMode);
    }

    // ---------- Loading ----------

    private void loadProfile() {
        ApiService api = ApiClient.getService(this);
        api.getProfile().enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful() && response.body() != null) {
                    currentUser = response.body();
                    render(currentUser);
                } else if (response.code() == 401) {
                    SessionManager.clear(ProfileActivity.this);
                    goToLogin();
                } else {
                    Toast.makeText(ProfileActivity.this, ErrorUtils.parse(response), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                Toast.makeText(ProfileActivity.this, ErrorUtils.networkMessage(t), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void loadStats() {
        ApiService api = ApiClient.getService(this);
        api.getStats().enqueue(new Callback<Stats>() {
            @Override
            public void onResponse(Call<Stats> call, Response<Stats> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Stats stats = response.body();
                    tvStreak.setText(String.valueOf(stats.getStreak()));
                    tvGoalsDone.setText(String.valueOf(stats.getGoalsCompleted()));
                    tvTotalXp.setText(String.valueOf(stats.getTotalXP()));
                    if (stats.getMemberSince() != null) {
                        tvMemberSince.setText(DateUtils.formatMonthYear(stats.getMemberSince()));
                    }
                }
            }

            @Override
            public void onFailure(Call<Stats> call, Throwable t) {
                // Non-critical — the profile card still works without stats.
            }
        });
    }

    private void render(User user) {
        String initial = (user.getName() != null && !user.getName().isEmpty())
                ? user.getName().substring(0, 1).toUpperCase() : "N";
        tvAvatar.setText(initial);
        tvName.setText(user.getName());
        tvEmail.setText(user.getEmail());
        tvDisplayName.setText(user.getName());
        tvDisplayEmail.setText(user.getEmail());

        etName.setText(user.getName());
        etEmail.setText(user.getEmail());

        Settings settings = user.getSettings();
        suppressSettingsCallback = true;
        if (settings != null) {
            switchReminders.setChecked(settings.isReminders());
            switchGrowthNotifications.setChecked(settings.isGrowthNotifications());
            switchQuietMode.setChecked(settings.isQuietMode());
        } else {
            // No settings on this response — default to the same values the
            // backend model defaults to, so the switches aren't misleading.
            switchReminders.setChecked(true);
            switchGrowthNotifications.setChecked(true);
            switchQuietMode.setChecked(false);
        }
        suppressSettingsCallback = false;
    }

    // ---------- Edit profile ----------

    private void enterEditMode() {
        viewModeFields.setVisibility(View.GONE);
        editModeFields.setVisibility(View.VISIBLE);
        tvEditProfile.setVisibility(View.GONE);
    }

    private void exitEditMode() {
        if (currentUser != null) {
            etName.setText(currentUser.getName());
            etEmail.setText(currentUser.getEmail());
        }
        viewModeFields.setVisibility(View.VISIBLE);
        editModeFields.setVisibility(View.GONE);
        tvEditProfile.setVisibility(View.VISIBLE);
    }

    private void saveProfile() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(email)) {
            Toast.makeText(this, "Name and email can't be empty.", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, String> body = new HashMap<>();
        body.put("name", name);
        body.put("email", email);

        ApiService api = ApiClient.getService(this);
        api.updateProfile(body).enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful() && response.body() != null) {
                    currentUser = response.body();
                    render(currentUser);
                    exitEditMode();
                    Toast.makeText(ProfileActivity.this, "Profile updated.", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(ProfileActivity.this, ErrorUtils.parse(response), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                Toast.makeText(ProfileActivity.this, ErrorUtils.networkMessage(t), Toast.LENGTH_LONG).show();
            }
        });
    }

    // ---------- Settings switches ----------

    private void setupSettingsSwitches() {
        switchReminders.setOnCheckedChangeListener((buttonView, isChecked) ->
                updateSetting("reminders", isChecked, buttonView));

        switchGrowthNotifications.setOnCheckedChangeListener((buttonView, isChecked) ->
                updateSetting("growthNotifications", isChecked, buttonView));

        switchQuietMode.setOnCheckedChangeListener((buttonView, isChecked) ->
                updateSetting("quietMode", isChecked, buttonView));
    }

    private void updateSetting(String key, boolean value, CompoundButton source) {
        if (suppressSettingsCallback) return;

        Map<String, Boolean> body = new HashMap<>();
        body.put(key, value);

        ApiService api = ApiClient.getService(this);
        api.updateSettings(body).enqueue(new Callback<Settings>() {
            @Override
            public void onResponse(Call<Settings> call, Response<Settings> response) {
                if (!response.isSuccessful()) {
                    // Revert the switch visually if the save failed
                    suppressSettingsCallback = true;
                    source.setChecked(!value);
                    suppressSettingsCallback = false;
                    Toast.makeText(ProfileActivity.this, ErrorUtils.parse(response), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Settings> call, Throwable t) {
                suppressSettingsCallback = true;
                source.setChecked(!value);
                suppressSettingsCallback = false;
                Toast.makeText(ProfileActivity.this, ErrorUtils.networkMessage(t), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ---------- Logout ----------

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
