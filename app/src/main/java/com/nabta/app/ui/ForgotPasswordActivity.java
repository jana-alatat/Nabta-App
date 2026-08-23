package com.nabta.app.ui;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.nabta.app.R;
import com.nabta.app.model.AuthRequests;
import com.nabta.app.network.ApiClient;
import com.nabta.app.network.ApiService;
import com.nabta.app.network.ErrorUtils;

import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ForgotPasswordActivity extends AppCompatActivity {

    private EditText etEmail;
    private Button btnSend;
    private ProgressBar progressBar;
    private TextView tvError, tvSuccess;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        etEmail = findViewById(R.id.etEmail);
        btnSend = findViewById(R.id.btnSend);
        progressBar = findViewById(R.id.progressBar);
        tvError = findViewById(R.id.tvError);
        tvSuccess = findViewById(R.id.tvSuccess);

        btnSend.setOnClickListener(v -> attemptSend());
        findViewById(R.id.tvBackToLogin).setOnClickListener(v -> finish());
    }

    private void attemptSend() {
        String email = etEmail.getText().toString().trim();

        tvError.setVisibility(View.GONE);
        tvSuccess.setVisibility(View.GONE);

        if (TextUtils.isEmpty(email)) {
            showError("Please enter your email address.");
            return;
        }

        setLoading(true);

        ApiService api = ApiClient.getService(this);
        api.forgotPassword(new AuthRequests.ForgotPasswordBody(email))
                .enqueue(new Callback<Map<String, String>>() {
                    @Override
                    public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                        setLoading(false);

                        if (response.isSuccessful() && response.body() != null) {
                            String message = response.body().get("message");
                            tvSuccess.setText(message != null ? message
                                    : "If an account exists with this email, a reset link has been sent.");
                            tvSuccess.setVisibility(View.VISIBLE);
                        } else {
                            showError(ErrorUtils.parse(response));
                        }
                    }

                    @Override
                    public void onFailure(Call<Map<String, String>> call, Throwable t) {
                        setLoading(false);
                        showError(ErrorUtils.networkMessage(t));
                    }
                });
    }

    private void setLoading(boolean loading) {
        btnSend.setEnabled(!loading);
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
    }

    private void showError(String message) {
        tvError.setText(message);
        tvError.setVisibility(View.VISIBLE);
    }
}
