package com.example.lommepengeapp;

import android.content.Context;
import android.content.SharedPreferences;

public class BalanceManager {

    private static final String PREFS_NAME = "LommepengePrefs";
    private static final String BALANCE_KEY = "Balance";

    // Get current balance
    public static int getBalance(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getInt(BALANCE_KEY, 0);
    }

    // Add to balance
    public static void addBalance(Context context, int amount) {
        int currentBalance = getBalance(context);
        setBalance(context, currentBalance + amount);
    }

    // Subtract from balance
    public static void subtractBalance(Context context, int amount) {
        int currentBalance = getBalance(context);
        setBalance(context, Math.max(0, currentBalance - amount)); // Don't go below 0
    }

    // Set balance directly
    public static void setBalance(Context context, int amount) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt(BALANCE_KEY, amount);
        editor.apply();
    }
}