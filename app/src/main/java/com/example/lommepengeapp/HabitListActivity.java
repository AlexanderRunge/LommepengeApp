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
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;
import android.util.Log;

public class HabitListActivity extends AppCompatActivity {

    private static final int ADD_HABIT_REQUEST = 1;

    private RecyclerView rvHabitList;
    private TextView tvEmptyState;
    private TextView tvBalance;
    private HabitAdapter adapter;
    private List<Habit> habitList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_habit_list);

        // Initialize views
        rvHabitList = findViewById(R.id.rvHabitList);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        tvBalance = findViewById(R.id.tvBalance);

        // Update balance display
        updateBalanceDisplay();

        // Load habits FIRST
        loadHabits();

        // Setup RecyclerView with loaded data
        adapter = new HabitAdapter(habitList);
        rvHabitList.setLayoutManager(new LinearLayoutManager(this));
        rvHabitList.setAdapter(adapter);

        // Update empty state
        updateEmptyState();

        // Floating Action Button
        FloatingActionButton fabAddHabit = findViewById(R.id.fabAddHabit);
        fabAddHabit.setOnClickListener(v -> {
            Intent intent = new Intent(HabitListActivity.this, AddHabitActivity.class);
            startActivityForResult(intent, ADD_HABIT_REQUEST);
        });

        // Setup bottom navigation
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setSelectedItemId(R.id.nav_habits);

        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_balance) {
                startActivity(new Intent(HabitListActivity.this, BalanceActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (itemId == R.id.nav_tasks) {
                startActivity(new Intent(HabitListActivity.this, TaskListActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (itemId == R.id.nav_habits) {
                // Already on habits
                return true;
            }

            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateBalanceDisplay();

        // Reload habits
        habitList = HabitManager.getHabits(this);

        // Recreate adapter with new data
        adapter = new HabitAdapter(habitList);
        rvHabitList.setAdapter(adapter);

        updateEmptyState();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == ADD_HABIT_REQUEST && resultCode == RESULT_OK && data != null) {
            Habit newHabit = (Habit) data.getSerializableExtra("new_habit");
            if (newHabit != null) {
                HabitManager.addHabit(this, newHabit);

                // Reload habits
                habitList = HabitManager.getHabits(this);

                // Update adapter's data
                adapter = new HabitAdapter(habitList);
                rvHabitList.setAdapter(adapter);

                updateEmptyState();
            }
        }
    }

    private void loadHabits() {
        habitList = HabitManager.getHabits(this);
        Log.d("HabitListActivity", "Loaded habits count: " + habitList.size());
        for (Habit habit : habitList) {
            Log.d("HabitListActivity", "Habit: " + habit.getTitle());
        }
    }

    private void updateEmptyState() {
        if (habitList.isEmpty()) {
            tvEmptyState.setVisibility(View.VISIBLE);
            rvHabitList.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            rvHabitList.setVisibility(View.VISIBLE);
        }
    }

    private void updateBalanceDisplay() {
        int balance = BalanceManager.getBalance(this);
        tvBalance.setText("Balance: " + balance + " kr.");
    }

    // RecyclerView Adapter
    private class HabitAdapter extends RecyclerView.Adapter<HabitAdapter.HabitViewHolder> {

        private List<Habit> habits;
        private SimpleDateFormat dateFormat;

        public HabitAdapter(List<Habit> habits) {
            this.habits = habits;
            this.dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        }

        @Override
        public HabitViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_habit, parent, false);
            return new HabitViewHolder(view);
        }

        @Override
        public void onBindViewHolder(HabitViewHolder holder, int position) {
            Habit habit = habits.get(position);
            holder.bind(habit, position);
        }

        @Override
        public int getItemCount() {
            return habits.size();
        }

        class HabitViewHolder extends RecyclerView.ViewHolder {

            private TextView tvHabitTitle;
            private Chip chipRecurrence;
            private TextView tvStreak;
            private TextView tvLast7Days;
            private TextView tvLast30Days;
            private TextView tvCreated;
            private TextView tvLastCompleted;
            private MaterialButton btnComplete;
            private MaterialButton btnDelete;

            public HabitViewHolder(View itemView) {
                super(itemView);
                tvHabitTitle = itemView.findViewById(R.id.tvHabitTitle);
                chipRecurrence = itemView.findViewById(R.id.chipRecurrence);
                tvStreak = itemView.findViewById(R.id.tvStreak);
                tvLast7Days = itemView.findViewById(R.id.tvLast7Days);
                tvLast30Days = itemView.findViewById(R.id.tvLast30Days);
                tvCreated = itemView.findViewById(R.id.tvCreated);
                tvLastCompleted = itemView.findViewById(R.id.tvLastCompleted);
                btnComplete = itemView.findViewById(R.id.btnComplete);
                btnDelete = itemView.findViewById(R.id.btnDelete);
            }

            public void bind(Habit habit, int position) {
                tvHabitTitle.setText(habit.getTitle());
                chipRecurrence.setText(habit.getRecurrence().getDisplayName());

                // Display streak with correct unit based on recurrence
                String streakUnit;
                switch (habit.getRecurrence()) {
                    case DAILY:
                        streakUnit = habit.getStreak() == 1 ? "day" : "days";
                        break;
                    case WEEKLY:
                        streakUnit = habit.getStreak() == 1 ? "week" : "weeks";
                        break;
                    case MONTHLY:
                        streakUnit = habit.getStreak() == 1 ? "month" : "months";
                        break;
                    default:
                        streakUnit = "days";
                }
                tvStreak.setText("🔥 " + habit.getStreak() + " " + streakUnit + " streak");

                // Show statistics
                tvLast7Days.setText(String.valueOf(habit.getCompletionsLast7Days()));
                tvLast30Days.setText(String.valueOf(habit.getCompletionsLast30Days()));

                // Show created date
                tvCreated.setText("Created: " + dateFormat.format(habit.getCreatedDate()));

                // Show last completed date
                if (habit.getLastCompletedDate() != null) {
                    tvLastCompleted.setText("Last completed: " + dateFormat.format(habit.getLastCompletedDate()));
                } else {
                    tvLastCompleted.setText("Last completed: Never");
                }

                // Check if habit is due today
                boolean isDue = habit.isDueToday();

                if (isDue) {
                    btnComplete.setText("Complete (+5 kr)");
                    btnComplete.setEnabled(true);
                    btnComplete.setAlpha(1.0f);

                    btnComplete.setOnClickListener(v -> {
                        // Complete the habit
                        habit.complete();
                        HabitManager.completeHabit(itemView.getContext(), habit);
                        updateBalanceDisplay();

                        // Reload all habits to get updated data
                        habitList.clear();
                        habitList.addAll(HabitManager.getHabits(itemView.getContext()));
                        notifyDataSetChanged();
                    });
                } else {
                    btnComplete.setText("Completed Today ✓");
                    btnComplete.setEnabled(false);
                    btnComplete.setAlpha(0.5f);
                }

                // Delete button
                btnDelete.setOnClickListener(v -> {
                    habits.remove(position);
                    HabitManager.saveHabits(itemView.getContext(), habits);
                    notifyItemRemoved(position);
                    notifyItemRangeChanged(position, habits.size());
                    updateEmptyState();
                });
            }
        }
    }
}