package com.example.lommepengeapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Display welcome message with balance
        TextView tvWelcome = findViewById(R.id.tvWelcome);
        TextView tvBalance = findViewById(R.id.tvBalanceHome);

        int balance = BalanceManager.getBalance(this);
        tvBalance.setText(balance + " kr.");

        // Setup bottom navigation
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.getMenu().setGroupCheckable(0, true, false); // Allow no selection
        for (int i = 0; i < bottomNav.getMenu().size(); i++) {
            bottomNav.getMenu().getItem(i).setChecked(false);
        }

        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_balance) {
                startActivity(new Intent(MainActivity.this, BalanceActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (itemId == R.id.nav_tasks) {
                startActivity(new Intent(MainActivity.this, TaskListActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (itemId == R.id.nav_habits) {
                startActivity(new Intent(MainActivity.this, HabitListActivity.class));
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
        // Update balance when returning to home
        TextView tvBalance = findViewById(R.id.tvBalanceHome);
        int balance = BalanceManager.getBalance(this);
        tvBalance.setText(balance + " kr.");
    }
}