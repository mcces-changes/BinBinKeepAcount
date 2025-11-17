package org.first;

import java.time.LocalDateTime;

public class Transaction {
    private String id;
    private double amount;
    private String accountId;
    private String categoryId;
    private String description;
    private LocalDateTime transactionTime;
    private TransactionType type;

    public Transaction(String id, double amount, String accountId,
                       String categoryId, String description, TransactionType type) {
        this.id = id;
        this.amount = amount;
        this.accountId = accountId;
        this.categoryId = categoryId;
        this.description = description;
        this.type = type;
        this.transactionTime = LocalDateTime.now();
    }

    // Getters and Setters
    public String getId() { return id; }
    public double getAmount() { return amount; }
    public String getAccountId() { return accountId; }
    public String getCategoryId() { return categoryId; }
    public String getDescription() { return description; }
    public LocalDateTime getTransactionTime() { return transactionTime; }
    public TransactionType getType() { return type; }
}

