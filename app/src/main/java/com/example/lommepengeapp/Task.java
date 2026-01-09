package com.example.lommepengeapp;

import androidx.fragment.app.strictmode.SetTargetFragmentUsageViolation;

import java.io.Serializable;
import java.util.Date;

public class Task implements Serializable {

    private String id;
    private String title;
    private Date createdDate;
    private Status status;
    private boolean isHabit; // Add this field

    // Constructor
    public Task() {
        this.isHabit = false; // Regular tasks are not habits
    }

    public Task(String title) {
        this.id = String.valueOf(System.currentTimeMillis());
        this.title = title;
        this.createdDate = new Date();
        this.status = Status.ACTIVE;
        this.isHabit = false; // Regular tasks are not habits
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

    public static int getReward() {
        return 5;
    }

    public boolean isHabit() {
        return isHabit;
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

    public void setIsHabit(boolean isHabit) {
        this.isHabit = isHabit;
    }

    @Override
    public String toString() {
        return "Task{" +
                "id='" + id + '\'' +
                ", title='" + title + '\'' +
                ", createdDate=" + createdDate +
                ", status='" + status + '\'' +
                '}';
    }
}