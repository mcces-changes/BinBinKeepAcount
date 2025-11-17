package org.first;

import java.time.LocalDateTime;

public class Account {
    private String id;
    private String name;
    private double balance;
    private String currency;
    private LocalDateTime createdAt;

    public Account(String id, String name, double balance, String currency) {
        this.id = id;
        this.name = name;
        this.balance = balance;
        this.currency = currency;
        this.createdAt = LocalDateTime.now();
    }

    // Getters and Setters
    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public double getBalance() { return balance; }
    public String getCurrency() { return currency; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setBalance(double balance) { this.balance = balance; }
}
