package com.example.lommepengeapp;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class TransactionManager {

    private static final String PREFS_NAME = "LommepengePrefs";
    private static final String TRANSACTIONS_KEY = "transactions";

    // Get all transactions
    public static List<Transaction> getTransactions(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String json = prefs.getString(TRANSACTIONS_KEY, null);

        if (json != null) {
            Gson gson = new Gson();
            Type type = new TypeToken<ArrayList<Transaction>>(){}.getType();
            List<Transaction> transactions = gson.fromJson(json, type);
            return transactions != null ? transactions : new ArrayList<>();
        }

        return new ArrayList<>();
    }

    // Add a transaction
    public static void addTransaction(Context context, Transaction transaction) {
        List<Transaction> transactions = getTransactions(context);
        transactions.add(0, transaction); // Add to the top
        saveTransactions(context, transactions);

        // Update balance
        if (transaction.getType() == Transaction.Type.ADD) {
            BalanceManager.addBalance(context, transaction.getAmount());
        } else {
            BalanceManager.subtractBalance(context, transaction.getAmount());
        }
    }

    // Save transactions
    private static void saveTransactions(Context context, List<Transaction> transactions) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        Gson gson = new Gson();
        String json = gson.toJson(transactions);
        editor.putString(TRANSACTIONS_KEY, json);
        editor.apply();
    }
}