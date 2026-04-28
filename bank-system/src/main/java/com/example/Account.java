package com.example;

public class Account {
    private String customerId;
    private String password;
    private double balance;

    public Account(String customerId, String password, double initialBalance){
        this.customerId = customerId;
        this.password = password;
        this.balance = initialBalance;
    }

    public String getCustomerId(){ return customerId; }
    public String getPassword(){ return password; }

    public double getBalance(){
        return balance;
    }

    public void deposit(double amount) {
        if (amount > 0) balance += amount;
    }

    public boolean withdraw(double amount) {
        if (amount > 0 && balance >= amount) {
            balance -= amount;
            return true;
        }
        return false;
    }
}
