package com.example.lommepengeapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class AddTransactionActivity extends AppCompatActivity {

    private TextInputEditText etDescription;
    private TextInputEditText etAmount;
    private TextInputLayout tilDescription;
    private TextInputLayout tilAmount;
    private RadioGroup rgTransactionType;
    private RadioButton rbAdd;
    private RadioButton rbSubtract;
    private MaterialButton btnSave;
    private MaterialButton btnCancel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_transaction);

        // Initialize views
        etDescription = findViewById(R.id.etDescription);
        etAmount = findViewById(R.id.etAmount);
        tilDescription = findViewById(R.id.tilDescription);
        tilAmount = findViewById(R.id.tilAmount);
        rgTransactionType = findViewById(R.id.rgTransactionType);
        rbAdd = findViewById(R.id.rbAdd);
        rbSubtract = findViewById(R.id.rbSubtract);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);

        // Set default to ADD
        rbAdd.setChecked(true);

        // Setup toolbar
        MaterialToolbar toolbar = findViewById(R.id.topAppBar);
        toolbar.setNavigationOnClickListener(v -> finish());

        // Save button click listener
        btnSave.setOnClickListener(v -> saveTransaction());

        // Cancel button click listener
        btnCancel.setOnClickListener(v -> finish());
    }

    private void saveTransaction() {
        String description = etDescription.getText().toString().trim();
        String amountStr = etAmount.getText().toString().trim();

        // Validate inputs
        boolean isValid = true;

        if (TextUtils.isEmpty(description)) {
            tilDescription.setError("Please enter a description");
            isValid = false;
        } else {
            tilDescription.setError(null);
        }

        if (TextUtils.isEmpty(amountStr)) {
            tilAmount.setError("Please enter an amount");
            isValid = false;
        } else {
            tilAmount.setError(null);
        }

        if (!isValid) {
            return;
        }

        // Parse amount
        int amount;
        try {
            amount = Integer.parseInt(amountStr);
            if (amount <= 0) {
                tilAmount.setError("Amount must be greater than 0");
                return;
            }
        } catch (NumberFormatException e) {
            tilAmount.setError("Please enter a valid number");
            return;
        }

        // Determine transaction type
        Transaction.Type type = rbAdd.isChecked() ? Transaction.Type.ADD : Transaction.Type.SUBTRACT;

        // Create transaction
        Transaction transaction = new Transaction(description, amount, type);

        // Add transaction (this will also update balance)
        TransactionManager.addTransaction(this, transaction);

        // Show success message
        String message = type == Transaction.Type.ADD ? "Money added!" : "Money spent!";
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();

        // Return result to BalanceActivity
        setResult(RESULT_OK);
        finish();
    }
}