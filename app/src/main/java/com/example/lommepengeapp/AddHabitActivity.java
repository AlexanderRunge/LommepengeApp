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

public class AddHabitActivity extends AppCompatActivity {

    private TextInputEditText etHabitTitle;
    private TextInputLayout tilHabitTitle;
    private RadioGroup rgRecurrence;
    private RadioButton rbDaily;
    private RadioButton rbWeekly;
    private RadioButton rbMonthly;
    private MaterialButton btnSave;
    private MaterialButton btnCancel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_habit);

        // Initialize views
        etHabitTitle = findViewById(R.id.etHabitTitle);
        tilHabitTitle = findViewById(R.id.tilHabitTitle);
        rgRecurrence = findViewById(R.id.rgRecurrence);
        rbDaily = findViewById(R.id.rbDaily);
        rbWeekly = findViewById(R.id.rbWeekly);
        rbMonthly = findViewById(R.id.rbMonthly);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);

        // Set default to Daily
        rbDaily.setChecked(true);

        // Setup toolbar
        MaterialToolbar toolbar = findViewById(R.id.topAppBar);
        toolbar.setNavigationOnClickListener(v -> finish());

        // Save button click listener
        btnSave.setOnClickListener(v -> saveHabit());

        // Cancel button click listener
        btnCancel.setOnClickListener(v -> finish());
    }

    private void saveHabit() {
        String habitTitle = etHabitTitle.getText().toString().trim();

        // Validate input
        if (TextUtils.isEmpty(habitTitle)) {
            tilHabitTitle.setError("Please enter a habit title");
            etHabitTitle.requestFocus();
            return;
        }

        // Clear any previous errors
        tilHabitTitle.setError(null);

        // Determine recurrence type
        Habit.RecurrenceType recurrence;
        if (rbDaily.isChecked()) {
            recurrence = Habit.RecurrenceType.DAILY;
        } else if (rbWeekly.isChecked()) {
            recurrence = Habit.RecurrenceType.WEEKLY;
        } else {
            recurrence = Habit.RecurrenceType.MONTHLY;
        }

        // Create new habit
        Habit newHabit = new Habit(habitTitle, recurrence);

        // Return result
        Intent resultIntent = new Intent();
        resultIntent.putExtra("new_habit", newHabit);
        setResult(RESULT_OK, resultIntent);

        // Show success message
        Toast.makeText(this, "Habit created!", Toast.LENGTH_SHORT).show();

        // Close activity
        finish();
    }
}