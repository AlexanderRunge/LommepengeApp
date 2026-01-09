package com.example.lommepengeapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;
import android.util.TypedValue;

public class BalanceActivity extends AppCompatActivity {
    private static final int ADD_TRANSACTION_REQUEST = 1;

    private TextView tvBalanceAmount;
    private RecyclerView rvTransactions;
    private TextView tvEmptyState;
    private TransactionAdapter adapter;
    private List<Transaction> transactionList;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_balance);

        // Initialize views
        tvBalanceAmount = findViewById(R.id.tvBalanceAmount);
        rvTransactions = findViewById(R.id.rvTransactions);
        tvEmptyState = findViewById(R.id.tvEmptyState);

        // Display balance
        updateBalanceDisplay();

        // Load transactions
        loadTransactions();

        // Setup RecyclerView
        adapter = new TransactionAdapter(transactionList);
        rvTransactions.setLayoutManager(new LinearLayoutManager(this));
        rvTransactions.setAdapter(adapter);

        // Update empty state
        updateEmptyState();

        // Floating Action Button
        FloatingActionButton fabAddTransaction = findViewById(R.id.fabAddTransaction);
        fabAddTransaction.setOnClickListener(v -> {
            Intent intent = new Intent(BalanceActivity.this, AddTransactionActivity.class);
            startActivityForResult(intent, ADD_TRANSACTION_REQUEST);
        });

        // Setup bottom navigation
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setSelectedItemId(R.id.nav_balance);

        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_balance) {
                // Already on balance page
                return true;
            } else if (itemId == R.id.nav_tasks) {
                startActivity(new Intent(BalanceActivity.this, TaskListActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (itemId == R.id.nav_habits) {
                startActivity(new Intent(BalanceActivity.this, HabitListActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            }

            return false;
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == ADD_TRANSACTION_REQUEST && resultCode == RESULT_OK) {
            // Reload transactions
            transactionList.clear();
            transactionList.addAll(TransactionManager.getTransactions(this));

            // Update adapter
            adapter.notifyDataSetChanged();

            // Update balance display
            updateBalanceDisplay();

            // Update empty state
            updateEmptyState();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateBalanceDisplay();

        // Reload transactions into existing list
        transactionList.clear();
        transactionList.addAll(TransactionManager.getTransactions(this));

        adapter.notifyDataSetChanged();
        updateEmptyState();
    }

    private void loadTransactions() {
        transactionList = TransactionManager.getTransactions(this);
    }

    private void updateBalanceDisplay() {
        int balance = BalanceManager.getBalance(this);
        tvBalanceAmount.setText(balance + " kr.");
    }

    private void updateEmptyState() {
        if (transactionList.isEmpty()) {
            tvEmptyState.setVisibility(View.VISIBLE);
            rvTransactions.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            rvTransactions.setVisibility(View.VISIBLE);
        }
    }

    // RecyclerView Adapter
    private class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder> {

        private List<Transaction> transactions;
        private SimpleDateFormat dateFormat;

        public TransactionAdapter(List<Transaction> transactions) {
            this.transactions = transactions;
            this.dateFormat = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
        }

        @Override
        public TransactionViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_transaction, parent, false);
            return new TransactionViewHolder(view);
        }

        @Override
        public void onBindViewHolder(TransactionViewHolder holder, int position) {
            Transaction transaction = transactions.get(position);
            holder.bind(transaction);
        }

        @Override
        public int getItemCount() {
            return transactions.size();
        }

        class TransactionViewHolder extends RecyclerView.ViewHolder {

            private TextView tvTransactionIcon;
            private TextView tvTransactionDescription;
            private TextView tvTransactionDate;
            private TextView tvTransactionAmount;

            public TransactionViewHolder(View itemView) {
                super(itemView);
                tvTransactionIcon = itemView.findViewById(R.id.tvTransactionIcon);
                tvTransactionDescription = itemView.findViewById(R.id.tvTransactionDescription);
                tvTransactionDate = itemView.findViewById(R.id.tvTransactionDate);
                tvTransactionAmount = itemView.findViewById(R.id.tvTransactionAmount);
            }

            public void bind(Transaction transaction) {
                tvTransactionDescription.setText(transaction.getDescription());
                tvTransactionDate.setText(dateFormat.format(transaction.getDate()));

                // Set icon and amount based on type
                if (transaction.getType() == Transaction.Type.ADD) {
                    tvTransactionIcon.setText("+");
                    tvTransactionIcon.setBackgroundColor(
                            itemView.getContext().getColor(R.color.status_completed));
                    tvTransactionAmount.setText("+" + transaction.getAmount() + " kr");
                    tvTransactionAmount.setTextColor(
                            itemView.getContext().getColor(R.color.status_completed));
                } else {
                    tvTransactionIcon.setText("-");

                    // Get error color from theme instead of hardcoded
                    TypedValue typedValue = new TypedValue();
                    itemView.getContext().getTheme().resolveAttribute(
                            com.google.android.material.R.attr.colorError,
                            typedValue,
                            true
                    );
                    int errorColor = typedValue.data;

                    tvTransactionIcon.setBackgroundColor(errorColor);
                    tvTransactionAmount.setText("-" + transaction.getAmount() + " kr");
                    tvTransactionAmount.setTextColor(errorColor);
                }
            }
        }
    }
}