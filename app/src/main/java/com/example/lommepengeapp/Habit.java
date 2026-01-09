package com.example.lommepengeapp;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class Habit implements Serializable {

    public enum RecurrenceType {
        DAILY("Daily"),
        WEEKLY("Weekly"),
        MONTHLY("Monthly");

        private final String displayName;

        RecurrenceType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    // Basic fields
    private String id;
    private String title;
    private Date createdDate;
    private Status status;

    // Habit-specific fields
    private RecurrenceType recurrence;
    private Date lastCompletedDate;
    private int streak;
    private List<Date> completionHistory;

    // No-argument constructor for Gson
    public Habit() {
        this.completionHistory = new ArrayList<>();
    }

    // Constructor
    public Habit(String title, RecurrenceType recurrence) {
        this.id = String.valueOf(System.currentTimeMillis());
        this.title = title;
        this.createdDate = new Date();
        this.status = Status.ACTIVE;
        this.recurrence = recurrence;
        this.lastCompletedDate = null;
        this.streak = 0;
        this.completionHistory = new ArrayList<>();
    }

    // Getters
    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public Date getCreatedDate() {
        return createdDate;
    }

    public Status getStatus() {
        return status;
    }

    public String getStatusName() {
        return status.getDisplayName();
    }

    public RecurrenceType getRecurrence() {
        return recurrence;
    }

    public Date getLastCompletedDate() {
        return lastCompletedDate;
    }

    public int getStreak() {
        return streak;
    }

    public List<Date> getCompletionHistory() {
        if (completionHistory == null) {
            completionHistory = new ArrayList<>();
        }
        return completionHistory;
    }

    // Setters
    public void setId(String id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setCreatedDate(Date createdDate) {
        this.createdDate = createdDate;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public void setRecurrence(RecurrenceType recurrence) {
        this.recurrence = recurrence;
    }

    public void setLastCompletedDate(Date lastCompletedDate) {
        this.lastCompletedDate = lastCompletedDate;
    }

    public void setStreak(int streak) {
        this.streak = streak;
    }

    public void setCompletionHistory(List<Date> completionHistory) {
        this.completionHistory = completionHistory;
    }

    // Statistics methods
    public int getCompletionsInLastDays(int days) {
        if (completionHistory == null) {
            completionHistory = new ArrayList<>();
        }

        long daysInMillis = days * 24L * 60 * 60 * 1000;
        long cutoffTime = new Date().getTime() - daysInMillis;

        int count = 0;
        for (Date completion : completionHistory) {
            if (completion.getTime() >= cutoffTime) {
                count++;
            }
        }
        return count;
    }

    public int getCompletionsLast7Days() {
        return getCompletionsInLastDays(7);
    }

    public int getCompletionsLast30Days() {
        return getCompletionsInLastDays(30);
    }

    // Check if habit is due today
    public boolean isDueToday() {
        if (lastCompletedDate == null) {
            return true; // Never completed, so it's due
        }

        long daysSinceCompletion = getDaysSince(lastCompletedDate);

        switch (recurrence) {
            case DAILY:
                return daysSinceCompletion >= 1;
            case WEEKLY:
                return daysSinceCompletion >= 7;
            case MONTHLY:
                return daysSinceCompletion >= 30;
            default:
                return false;
        }
    }

    // Complete the habit
    public void complete() {
        Date now = new Date();

        // Add to completion history
        if (completionHistory == null) {
            completionHistory = new ArrayList<>();
        }
        completionHistory.add(now);

        // Update last completed date
        this.lastCompletedDate = now;

        // Calculate new streak
        this.streak = calculateCurrentStreak();

        this.status = Status.ACTIVE;
    }

    // Calculate current streak based on recurrence type
    private int calculateCurrentStreak() {
        if (completionHistory == null || completionHistory.isEmpty()) {
            return 0;
        }

        // Sort completions (most recent first)
        List<Date> sorted = new ArrayList<>(completionHistory);
        sorted.sort((d1, d2) -> d2.compareTo(d1));

        int currentStreak = 0;
        Calendar calendar = Calendar.getInstance();

        for (Date completion : sorted) {
            calendar.setTime(completion);

            // Calculate expected date for this position in streak
            Calendar expectedDate = Calendar.getInstance();

            switch (recurrence) {
                case DAILY:
                    expectedDate.add(Calendar.DAY_OF_YEAR, -currentStreak);
                    break;
                case WEEKLY:
                    expectedDate.add(Calendar.WEEK_OF_YEAR, -currentStreak);
                    break;
                case MONTHLY:
                    expectedDate.add(Calendar.MONTH, -currentStreak);
                    break;
            }

            // Check if completion is within expected window
            long daysDiff = Math.abs(getDaysBetween(calendar.getTime(), expectedDate.getTime()));

            // Allow some tolerance (2 days for daily, 3 days for weekly, 5 days for monthly)
            int tolerance;
            switch (recurrence) {
                case DAILY:
                    tolerance = 2;
                    break;
                case WEEKLY:
                    tolerance = 3;
                    break;
                case MONTHLY:
                    tolerance = 5;
                    break;
                default:
                    tolerance = 2;
            }

            if (daysDiff <= tolerance) {
                currentStreak++;
            } else {
                // Streak broken
                break;
            }
        }

        return currentStreak;
    }

    // Helper method to calculate days between two dates
    private long getDaysBetween(Date date1, Date date2) {
        long diff = Math.abs(date1.getTime() - date2.getTime());
        return diff / (1000 * 60 * 60 * 24);
    }

    // Helper method to calculate days since a date
    private long getDaysSince(Date date) {
        long diff = new Date().getTime() - date.getTime();
        return diff / (1000 * 60 * 60 * 24);
    }
}