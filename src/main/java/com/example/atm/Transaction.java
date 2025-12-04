package com.example.atm;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transaction {

    private TransactionType type;
    private double amount;
    private String remarks;
    private LocalDateTime dateTime;

    public Transaction(TransactionType type, double amount, String remarks) {
        this.type = type;
        this.amount = amount;
        this.remarks = remarks;
        this.dateTime = LocalDateTime.now();
    }

    public TransactionType getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public String getRemarks() {
        return remarks;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
        String dt = dateTime.format(fmt);
        return dt + " | " + type + " | ₹" + amount + " | " + remarks;
    }
}
