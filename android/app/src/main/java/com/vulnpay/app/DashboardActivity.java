package com.vulnpay.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.vulnpay.app.dto.AccountResponse;
import com.vulnpay.app.network.ApiClient;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DashboardActivity extends AppCompatActivity {

    private TextView tvWelcome;
    private TextView tvBalance;
    private TextView tvAccountInfo;
    private TextView tvDashboardStatus;
    private ProgressBar progressDashboard;
    private MaterialButton btnLogout;
    private MaterialButton btnTransfer;
    private MaterialButton btnTransactions;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        sessionManager = new SessionManager(this);
        String token = sessionManager.getToken();
        if (token == null || token.isEmpty()) {
            redirectToLogin();
            return;
        }

        tvWelcome = findViewById(R.id.tvWelcome);
        tvBalance = findViewById(R.id.tvBalance);
        tvAccountInfo = findViewById(R.id.tvAccountInfo);
        tvDashboardStatus = findViewById(R.id.tvDashboardStatus);
        progressDashboard = findViewById(R.id.progressDashboard);
        btnLogout = findViewById(R.id.btnLogout);
        btnTransfer = findViewById(R.id.btnTransfer);
        btnTransactions = findViewById(R.id.btnTransactions);

        String username = sessionManager.getUsername();
        tvWelcome.setText(username != null && !username.isEmpty() ? "Hi, " + username : "Dashboard");

        btnLogout.setOnClickListener(v -> {
            sessionManager.clearSession();
            redirectToLogin();
        });

        btnTransfer.setOnClickListener(v ->
                startActivity(new Intent(DashboardActivity.this, TransferActivity.class)));

        btnTransactions.setOnClickListener(v ->
                startActivity(new Intent(DashboardActivity.this, TransactionsActivity.class)));

        loadAccounts(token);
    }

    @Override
    protected void onResume() {
        super.onResume();
        String token = sessionManager.getToken();
        if (token != null && !token.isEmpty()) {
            loadAccounts(token);
        }
    }

    private void loadAccounts(String token) {
        progressDashboard.setVisibility(View.VISIBLE);
        tvDashboardStatus.setVisibility(View.GONE);

        ApiClient.getApi().getAccounts(token).enqueue(new Callback<List<AccountResponse>>() {
            @Override
            public void onResponse(Call<List<AccountResponse>> call, Response<List<AccountResponse>> response) {
                progressDashboard.setVisibility(View.GONE);

                if (response.code() == 401 || response.code() == 403) {
                    sessionManager.clearSession();
                    redirectToLogin();
                    return;
                }

                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    AccountResponse primary = response.body().get(0);
                    tvBalance.setText("Balance: " + primary.getBalance());
                    tvAccountInfo.setText("Account: " + primary.getAccountNumber()
                            + " | UPI: " + primary.getUpiId());
                } else {
                    showStatus("Failed to load accounts (HTTP " + response.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<List<AccountResponse>> call, Throwable t) {
                progressDashboard.setVisibility(View.GONE);
                showStatus("Network error: " + (t.getMessage() != null ? t.getMessage() : "Unable to load accounts"));
            }
        });
    }

    private void showStatus(String message) {
        tvDashboardStatus.setText(message);
        tvDashboardStatus.setVisibility(View.VISIBLE);
    }

    private void redirectToLogin() {
        Intent intent = new Intent(DashboardActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}