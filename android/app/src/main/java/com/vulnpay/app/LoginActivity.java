package com.vulnpay.app;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.vulnpay.app.dto.LoginRequest;
import com.vulnpay.app.dto.LoginResponse;
import com.vulnpay.app.network.ApiClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etUsername;
    private TextInputEditText etPassword;
    private MaterialButton btnLogin;
    private ProgressBar progressBar;
    private TextView tvError;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        if (sessionManager.getToken() != null && !sessionManager.getToken().isEmpty()) {
            openDashboard();
            return;
        }

        setContentView(R.layout.activity_login);

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        progressBar = findViewById(R.id.progressBar);
        tvError = findViewById(R.id.tvError);

        btnLogin.setOnClickListener(v -> attemptLogin());
    }

    private void attemptLogin() {
        String username = etUsername.getText() != null
                ? etUsername.getText().toString().trim()
                : "";
        String password = etPassword.getText() != null
                ? etPassword.getText().toString()
                : "";

        if (TextUtils.isEmpty(username)) {
            showError("Username is required");
            return;
        }
        if (TextUtils.isEmpty(password)) {
            showError("Password is required");
            return;
        }

        setLoading(true);

        LoginRequest request = new LoginRequest(username, password);
        ApiClient.getApi().login(request).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                setLoading(false);

                if (response.isSuccessful() && response.body() != null) {
                    String rawToken = response.body().getToken();
                    if (rawToken != null && !rawToken.isEmpty()) {
                        String bearerToken = rawToken.startsWith("Bearer ")
                                ? rawToken
                                : "Bearer " + rawToken;
                        String resolvedUser = response.body().getUsername() != null
                                ? response.body().getUsername()
                                : username;

                        long userId = response.body().getUserId() != null
                                ? response.body().getUserId()
                                : -1L;

                        sessionManager.saveSession(bearerToken, userId, resolvedUser);
                        openDashboard();
                        return;
                    }
                }

                showError("Invalid username or password");
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                setLoading(false);
                showError("Network error: " + (t.getMessage() != null ? t.getMessage() : "Unable to reach server"));
            }
        });
    }

    private void setLoading(boolean loading) {
        btnLogin.setEnabled(!loading);
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        if (loading) {
            tvError.setVisibility(View.GONE);
        }
    }

    private void showError(String message) {
        tvError.setText(message);
        tvError.setVisibility(View.VISIBLE);
    }

    private void openDashboard() {
        Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}