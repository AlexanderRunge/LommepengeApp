package com.example.lommepengeapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class AddTaskActivity extends AppCompatActivity {

    private TextInputEditText etTaskTitle;
    private TextInputLayout tilTaskTitle;
    private MaterialButton btnSave;
    private MaterialButton btnCancel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        // Initialize views
        etTaskTitle = findViewById(R.id.etTaskTitle);
        tilTaskTitle = findViewById(R.id.tilTaskTitle);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);

        // Setup toolbar
        MaterialToolbar toolbar = findViewById(R.id.topAppBar);
        toolbar.setNavigationOnClickListener(v -> finish());

        // Save button click listener
        btnSave.setOnClickListener(v -> saveTask());

        // Cancel button click listener
        btnCancel.setOnClickListener(v -> finish());
    }

    private void saveTask() {
        String taskTitle = etTaskTitle.getText().toString().trim();

        // Validate input
        if (TextUtils.isEmpty(taskTitle)) {
            tilTaskTitle.setError("Please enter a task title");
            etTaskTitle.requestFocus();
            return;
        }

        // Clear any previous errors
        tilTaskTitle.setError(null);

        // Create new task
        Task newTask = new Task(taskTitle);

        // Return result
        Intent resultIntent = new Intent();
        resultIntent.putExtra("new_task", newTask);
        setResult(RESULT_OK, resultIntent);

        // Show success message
        Toast.makeText(this, "Task added!", Toast.LENGTH_SHORT).show();

        // Close activity
        finish();
    }
}