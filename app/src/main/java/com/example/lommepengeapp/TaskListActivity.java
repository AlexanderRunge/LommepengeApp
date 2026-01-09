package com.example.lommepengeapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.util.TypedValue;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.chip.Chip;
import com.example.lommepengeapp.Transaction;

public class TaskListActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "TaskPrefs";
    private static final String TASKS_KEY = "tasks";
    private static final int ADD_TASK_REQUEST = 1;

    private RecyclerView rvTaskList;
    private FloatingActionButton fabAddTask;
    private TextView tvEmptyState;
    private TextView tvBalance;
    private TaskAdapter adapter;
    private List<Task> taskList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_list);

        // Initialize views
        rvTaskList = findViewById(R.id.rvTaskList);
        FloatingActionButton fabAddTask = findViewById(R.id.fabAddTask);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        tvBalance = findViewById(R.id.tvBalance);

        // Load tasks from storage
        loadTasks();

        // Update balance display
        updateBalanceDisplay();

        // Setup RecyclerView
        adapter = new TaskAdapter(taskList);
        rvTaskList.setLayoutManager(new LinearLayoutManager(this));
        rvTaskList.setAdapter(adapter);

        // Add task button click listener
        fabAddTask.setOnClickListener(v -> {
            Intent intent = new Intent(TaskListActivity.this, AddTaskActivity.class);
            startActivityForResult(intent, ADD_TASK_REQUEST);
        });

        updateEmptyState();

        // Setup bottom navigation
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setSelectedItemId(R.id.nav_tasks);

        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_balance) {
                startActivity(new Intent(TaskListActivity.this, BalanceActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (itemId == R.id.nav_tasks) {
                // Already on tasks, do nothing
                return true;
            } else if (itemId == R.id.nav_habits) {
                startActivity(new Intent(TaskListActivity.this, HabitListActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            }

            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Update balance display
        updateBalanceDisplay();

        // Reload tasks into existing list
        taskList.clear();
        taskList.addAll(loadTasksFromStorage());

        // Notify adapter of changes
        adapter.notifyDataSetChanged();

        // Update empty state
        updateEmptyState();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == ADD_TASK_REQUEST && resultCode == RESULT_OK && data != null) {
            Task newTask = (Task) data.getSerializableExtra("new_task");
            if (newTask != null) {
                taskList.add(0, newTask); // Adds to position 0 (the top)
                adapter.notifyItemInserted(0);
                saveTasks();
                updateEmptyState();
            }
        }
    }

    private void updateEmptyState() {
        if (taskList.isEmpty()) {
            tvEmptyState.setVisibility(View.VISIBLE);
            rvTaskList.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            rvTaskList.setVisibility(View.VISIBLE);
        }
    }

    private void loadTasks() {
        taskList = loadTasksFromStorage();
    }

    private List<Task> loadTasksFromStorage() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String json = prefs.getString(TASKS_KEY, null);

        if (json != null) {
            Gson gson = new Gson();
            Type type = new TypeToken<ArrayList<Task>>(){}.getType();
            List<Task> tasks = gson.fromJson(json, type);

            if (tasks == null) {
                return new ArrayList<>();
            }
            return tasks;
        } else {
            return new ArrayList<>();
        }
    }

    // Save tasks to storage
    private void saveTasks() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        Gson gson = new Gson();
        String json = gson.toJson(taskList);
        editor.putString(TASKS_KEY, json);
        editor.apply();
    }

    private void updateBalanceDisplay() {
        int balance = BalanceManager.getBalance(this);
        tvBalance.setText("Balance: " + balance + " kr.");
    }

    // RecyclerView Adapter
    private class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

        private List<Task> tasks;
        private SimpleDateFormat dateFormat;

        public TaskAdapter(List<Task> tasks) {
            this.tasks = tasks;
            this.dateFormat = new SimpleDateFormat("dd MMM, yyyy HH:mm", Locale.getDefault());
        }

        @Override
        public TaskViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_task, parent, false);
            return new TaskViewHolder(view);
        }

        @Override
        public void onBindViewHolder(TaskViewHolder holder, int position) {
            Task task = tasks.get(position);
            holder.bind(task, position);
        }

        @Override
        public int getItemCount() {
            return tasks.size();
        }

        class TaskViewHolder extends RecyclerView.ViewHolder {

            private TextView tvTaskTitle;
            private Chip chipStatus;
            private TextView tvCreatedDate;
            private Button btnDelete;
            private Button btnChangeStatus;

            public TaskViewHolder(View itemView) {
                super(itemView);
                tvTaskTitle = itemView.findViewById(R.id.tvTaskTitle);
                chipStatus = itemView.findViewById(R.id.chipStatus);
                tvCreatedDate = itemView.findViewById(R.id.tvCreatedDate);
                btnDelete = itemView.findViewById(R.id.btnDelete);
                btnChangeStatus = itemView.findViewById(R.id.btnChangeStatus);
            }

            public void bind(Task task, int position) {
                tvTaskTitle.setText(task.getTitle());
                chipStatus.setText(task.getStatusName());
                tvCreatedDate.setText("Created: " + dateFormat.format(task.getCreatedDate()));

                int chipColor;
                switch (task.getStatus()) {
                    case ACTIVE:
                        chipColor = itemView.getContext().getColor(R.color.status_active);
                        break;
                    case COMPLETED:
                        chipColor = itemView.getContext().getColor(R.color.status_completed);
                        break;
                    default:
                        TypedValue typedValue = new TypedValue();
                        itemView.getContext().getTheme().resolveAttribute(
                                com.google.android.material.R.attr.colorSecondary,
                                typedValue,
                                true
                        );
                        chipColor = typedValue.data;
                }
                chipStatus.setChipBackgroundColorResource(android.R.color.transparent);
                chipStatus.setTextColor(chipColor);

                // Complete Task button
                if (task.getStatus() == Status.COMPLETED) {
                    btnChangeStatus.setText("Completed ✓");
                    btnChangeStatus.setEnabled(false);
                    btnChangeStatus.setAlpha(0.5f);
                } else {
                    btnChangeStatus.setText("Complete (+" + Task.getReward() + " kr)");
                    btnChangeStatus.setEnabled(true);
                    btnChangeStatus.setAlpha(1.0f);

                    btnChangeStatus.setOnClickListener(v -> {
                        // Mark task as completed
                        task.setStatus(Status.COMPLETED);

                        // Create a transaction for completing the task
                        String description = "Task: " + task.getTitle();
                        Transaction transaction = new Transaction(description, Task.getReward(), Transaction.Type.ADD);
                        TransactionManager.addTransaction(itemView.getContext(), transaction);

                        // Update display
                        updateBalanceDisplay();

                        // Save tasks
                        saveTasks();
                        notifyItemChanged(position);
                    });
                }

                // Delete button
                btnDelete.setOnClickListener(v -> {
                    tasks.remove(position);
                    notifyItemRemoved(position);
                    notifyItemRangeChanged(position, tasks.size());
                    saveTasks();
                    updateEmptyState();
                });
            }
        }
    }
}