package com.example.lommepengeapp;

import java.io.Serializable;
import java.util.Date;

public class Transaction implements Serializable {

    public enum Type {
        ADD("Income"),
        SUBTRACT("Expense");

        private final String displayName;

        Type(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    private String id;
    private String description;
    private int amount;
    private Type type;
    private Date date;

    // No-argument constructor for Gson
    public Transaction() {
    }

    // Constructor
    public Transaction(String description, int amount, Type type) {
        this.id = String.valueOf(System.currentTimeMillis());
        this.description = description;
        this.amount = amount;
        this.type = type;
        this.date = new Date();
    }

    // Getters
    public String getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public int getAmount() {
        return amount;
    }

    public Type getType() {
        return type;
    }

    public Date getDate() {
        return date;
    }

    // Setters
    public void setId(String id) {
        this.id = id;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    public void setType(Type type) {
        this.type = type;
    }

    public void setDate(Date date) {
        this.date = date;
    }
}