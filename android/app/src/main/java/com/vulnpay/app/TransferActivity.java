package com.vulnpay.app;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.vulnpay.app.dto.TransferRequest;
import com.vulnpay.app.dto.TransferResponse;
import com.vulnpay.app.network.ApiClient;

import java.math.BigDecimal;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TransferActivity extends AppCompatActivity {

    private static final String TAG = "VulnPayTransfer";

    private TextInputEditText etRecipient;
    private TextInputEditText etAmount;
    private TextInputEditText etNote;
    private MaterialButton btnSendTransfer;
    private ProgressBar progressTransfer;
    private TextView tvTransferResult;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transfer);

        sessionManager = new SessionManager(this);

        etRecipient = findViewById(R.id.etRecipient);
        etAmount = findViewById(R.id.etAmount);
        etNote = findViewById(R.id.etNote);
        btnSendTransfer = findViewById(R.id.btnSendTransfer);
        progressTransfer = findViewById(R.id.progressTransfer);
        tvTransferResult = findViewById(R.id.tvTransferResult);

        btnSendTransfer.setOnClickListener(v -> submitTransfer());
    }

    private void submitTransfer() {
        String token = sessionManager.getToken();
        if (token == null || token.isEmpty()) {
            showResult("Missing session token. Please sign in again.", true);
            return;
        }

        String recipient = etRecipient.getText() != null
                ? etRecipient.getText().toString().trim()
                : "";
        String amountRaw = etAmount.getText() != null
                ? etAmount.getText().toString().trim()
                : "";
        String note = etNote.getText() != null
                ? etNote.getText().toString().trim()
                : "";

        if (TextUtils.isEmpty(recipient)) {
            showResult("Recipient UPI ID or account number is required.", true);
            return;
        }

        BigDecimal amount;
        try {
            amount = new BigDecimal(amountRaw);
        } catch (NumberFormatException e) {
            showResult("Enter a valid numeric amount.", true);
            return;
        }

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            showResult("Amount must be greater than zero.", true);
            return;
        }

        // Intentional client-side flaw: logs bearer token, recipient, and raw
        // amount before dispatch with no confirmation step or idempotency guard.
        Log.d(TAG, "Dispatching transfer recipient=" + recipient
                + " amount=" + amount
                + " note=" + note
                + " token=" + token);

        setLoading(true);

        TransferRequest request = new TransferRequest(recipient, amount, note);
        ApiClient.getApi().transfer(token, request).enqueue(new Callback<TransferResponse>() {
            @Override
            public void onResponse(Call<TransferResponse> call, Response<TransferResponse> response) {
                setLoading(false);

                if (response.isSuccessful() && response.body() != null) {
                    TransferResponse body = response.body();
                    String summary = "Transfer complete (#" + body.getTransactionId() + ")\n"
                            + "From: " + body.getFromAccount() + "\n"
                            + "To: " + body.getToAccount() + "\n"
                            + "Amount: " + body.getAmount() + "\n"
                            + "New Balance: " + body.getNewBalance();
                    showResult(summary, false);
                } else {
                    showResult("Transfer failed (HTTP " + response.code() + ")", true);
                }
            }

            @Override
            public void onFailure(Call<TransferResponse> call, Throwable t) {
                setLoading(false);
                showResult("Network error: " + (t.getMessage() != null ? t.getMessage() : "Unable to complete transfer"), true);
            }
        });
    }

    private void setLoading(boolean loading) {
        btnSendTransfer.setEnabled(!loading);
        progressTransfer.setVisibility(loading ? View.VISIBLE : View.GONE);
        if (loading) {
            tvTransferResult.setVisibility(View.GONE);
        }
    }

    private void showResult(String text, boolean isError) {
        tvTransferResult.setText(text);
        tvTransferResult.setTextColor(isError ? 0xFFB00020 : 0xFF1B5E20);
        tvTransferResult.setVisibility(View.VISIBLE);
    }
}
