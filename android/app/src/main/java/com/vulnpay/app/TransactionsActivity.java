package com.vulnpay.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.vulnpay.app.dto.TransactionResponse;
import com.vulnpay.app.network.ApiClient;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TransactionsActivity extends AppCompatActivity {

    private RecyclerView rvTransactions;
    private ProgressBar progressTransactions;
    private TextView tvTransactionsStatus;
    private SessionManager sessionManager;
    private TransactionAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transactions);

        sessionManager = new SessionManager(this);
        String token = sessionManager.getToken();
        if (token == null || token.isEmpty()) {
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }

        rvTransactions = findViewById(R.id.rvTransactions);
        progressTransactions = findViewById(R.id.progressTransactions);
        tvTransactionsStatus = findViewById(R.id.tvTransactionsStatus);

        adapter = new TransactionAdapter(new ArrayList<>(), this::fetchTransactionDetail);
        rvTransactions.setLayoutManager(new LinearLayoutManager(this));
        rvTransactions.setAdapter(adapter);

        loadTransactions(token);
    }

    private void loadTransactions(String token) {
        progressTransactions.setVisibility(View.VISIBLE);
        tvTransactionsStatus.setVisibility(View.GONE);

        ApiClient.getApi().getTransactions(token).enqueue(new Callback<List<TransactionResponse>>() {
            @Override
            public void onResponse(
                    Call<List<TransactionResponse>> call,
                    Response<List<TransactionResponse>> response) {
                progressTransactions.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().isEmpty()) {
                        showStatus("No transactions found.");
                    } else {
                        adapter.updateItems(response.body());
                    }
                } else {
                    showStatus("Failed to load transactions (HTTP " + response.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<List<TransactionResponse>> call, Throwable t) {
                progressTransactions.setVisibility(View.GONE);
                showStatus("Network error: " + (t.getMessage() != null ? t.getMessage() : "Unable to reach server"));
            }
        });
    }

    private void fetchTransactionDetail(TransactionResponse item) {
        String token = sessionManager.getToken();
        if (token == null || item.getId() == null) {
            return;
        }

        ApiClient.getApi().getTransactionById(token, item.getId()).enqueue(new Callback<TransactionResponse>() {
            @Override
            public void onResponse(
                    Call<TransactionResponse> call,
                    Response<TransactionResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    TransactionResponse detail = response.body();
                    String msg = "Tx #" + detail.getId()
                            + " | Amount: " + detail.getAmount()
                            + " | Note: " + (detail.getNote() != null ? detail.getNote() : "-");
                    Toast.makeText(TransactionsActivity.this, msg, Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(
                            TransactionsActivity.this,
                            "Detail lookup failed (HTTP " + response.code() + ")",
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<TransactionResponse> call, Throwable t) {
                Toast.makeText(
                        TransactionsActivity.this,
                        "Network error fetching detail",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showStatus(String message) {
        tvTransactionsStatus.setText(message);
        tvTransactionsStatus.setVisibility(View.VISIBLE);
    }

    private interface OnTransactionClickListener {
        void onTransactionClick(TransactionResponse item);
    }

    private static class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.TxViewHolder> {

        private final List<TransactionResponse> items;
        private final OnTransactionClickListener listener;

        TransactionAdapter(List<TransactionResponse> items, OnTransactionClickListener listener) {
            this.items = items;
            this.listener = listener;
        }

        void updateItems(List<TransactionResponse> newItems) {
            items.clear();
            items.addAll(newItems);
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public TxViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_transaction, parent, false);
            return new TxViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull TxViewHolder holder, int position) {
            TransactionResponse tx = items.get(position);
            holder.tvTxTitle.setText("#" + tx.getId() + "  •  Amount: " + tx.getAmount());
            holder.tvTxAccounts.setText(tx.getFromAccount() + "  →  " + tx.getToAccount());
            String note = tx.getNote() != null && !tx.getNote().isEmpty() ? tx.getNote() : "No note";
            String ts = tx.getTimestamp() != null ? tx.getTimestamp() : "";
            holder.tvTxMeta.setText(note + (ts.isEmpty() ? "" : "  •  " + ts));
            holder.itemView.setOnClickListener(v -> listener.onTransactionClick(tx));
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class TxViewHolder extends RecyclerView.ViewHolder {
            final TextView tvTxTitle;
            final TextView tvTxAccounts;
            final TextView tvTxMeta;

            TxViewHolder(@NonNull View itemView) {
                super(itemView);
                tvTxTitle = itemView.findViewById(R.id.tvTxTitle);
                tvTxAccounts = itemView.findViewById(R.id.tvTxAccounts);
                tvTxMeta = itemView.findViewById(R.id.tvTxMeta);
            }
        }
    }
}