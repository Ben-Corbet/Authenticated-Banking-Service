package com.example;
import java.time.LocalDateTime;
import java.io.Serializable;

public class Transaction implements Serializable {
    private String customerId;
    private TransactionType type;
    private double amount;
    private LocalDateTime timestamp;

    public Transaction(){}

    public Transaction(String customerId, TransactionType type, double amount){
        this.customerId = customerId;
        this.type = type;
        this.amount = amount;
        this.timestamp = LocalDateTime.now();
    }

    public String getCustomerId(){ return customerId; }

    public TransactionType getType(){ return type; }

    public Double getAmount(){ return amount; }

    public LocalDateTime getTimeStamp() { return timestamp; }

    public void setCustomerId(String customerId){ this.customerId = customerId; }

    public void setType(TransactionType type){ this.type = type; }

    public void setAmount(double amount){ this.amount = amount; }

    public void setTimeStampNow() { timestamp = LocalDateTime.now(); }

}