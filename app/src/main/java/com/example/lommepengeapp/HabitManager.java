package com.example.lommepengeapp;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class HabitManager {

    private static final String PREFS_NAME = "HabitPrefs";
    private static final String HABITS_KEY = "habits";

    // Get all habits
    public static List<Habit> getHabits(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String json = prefs.getString(HABITS_KEY, null);

        if (json != null) {
            Gson gson = new Gson();
            Type type = new TypeToken<ArrayList<Habit>>(){}.getType();
            List<Habit> habits = gson.fromJson(json, type);
            return habits != null ? habits : new ArrayList<>();
        }

        return new ArrayList<>();
    }

    // Save habits
    public static void saveHabits(Context context, List<Habit> habits) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        Gson gson = new Gson();
        String json = gson.toJson(habits);
        editor.putString(HABITS_KEY, json);
        editor.apply();
    }

    // Add a habit
    public static void addHabit(Context context, Habit habit) {
        List<Habit> habits = getHabits(context);
        habits.add(0, habit); // Add to top
        saveHabits(context, habits);
    }

    // Complete a habit
    public static void completeHabit(Context context, Habit habit) {
        // Get all habits
        List<Habit> habits = getHabits(context);

        // Find and update the specific habit
        for (int i = 0; i < habits.size(); i++) {
            if (habits.get(i).getId().equals(habit.getId())) {
                habits.get(i).complete();
                break;
            }
        }

        // Save updated habits
        saveHabits(context, habits);

        // Create transaction
        String description = "Habit: " + habit.getTitle();
        Transaction transaction = new Transaction(description, Task.getReward(), Transaction.Type.ADD);
        TransactionManager.addTransaction(context, transaction);
    }
}