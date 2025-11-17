package org.first;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class AccountingService {
    private AccountDAO accountDAO;
    private CategoryDAO categoryDAO;
    private TransactionDAO transactionDAO;

    public AccountingService() {
        this.accountDAO = new AccountDAO();
        this.categoryDAO = new CategoryDAO();
        this.transactionDAO = new TransactionDAO();
    }

    // Account operations
    public boolean addAccount(String name, double initialBalance, String currency) {
        return accountDAO.addAccount(name, initialBalance, currency);
    }

    public boolean removeAccount(String accountId) {
        return accountDAO.removeAccount(accountId);
    }

    public List<Account> getAllAccounts() {
        return accountDAO.getAllAccounts();
    }

    public double getAccountBalance(String accountId) {
        return accountDAO.getAccountBalance(accountId);
    }

    // Category operations
    public boolean addCategory(String name, String icon, CategoryType type) {
        return categoryDAO.addCategory(name, icon, type);
    }

    public boolean removeCategory(String categoryId) {
        return categoryDAO.removeCategory(categoryId);
    }

    public List<Category> getAllCategories() {
        return categoryDAO.getAllCategories();
    }

    // Transaction operations
    public boolean addTransaction(double amount, String accountId, String categoryId,
                                  String description, TransactionType type) {
        return transactionDAO.addTransaction(amount, accountId, categoryId, description, type);
    }

    public boolean removeTransaction(String transactionId) {
        return transactionDAO.removeTransaction(transactionId);
    }

    public List<Transaction> getTransactionsByDateRange(LocalDate startDate, LocalDate endDate) {
        return transactionDAO.getTransactionsByDateRange(startDate, endDate);
    }

    public Map<String, Double> getSummaryByCategory(CategoryType type, LocalDate startDate, LocalDate endDate) {
        return transactionDAO.getSummaryByCategory(type, startDate, endDate);
    }

    // Initialize default categories
    public void initializeDefaultCategories() {
        List<Category> existingCategories = getAllCategories();

        if (existingCategories.isEmpty()) {
            // 默认收入分类
            addCategory("工资", "💰", CategoryType.INCOME);
            addCategory("奖金", "🏆", CategoryType.INCOME);
            addCategory("投资收益", "📈", CategoryType.INCOME);

            // 默认支出分类
            addCategory("餐饮", "🍽️", CategoryType.EXPENSE);
            addCategory("交通", "🚗", CategoryType.EXPENSE);
            addCategory("购物", "🛍️", CategoryType.EXPENSE);
            addCategory("娱乐", "🎮", CategoryType.EXPENSE);
            addCategory("住房", "🏠", CategoryType.EXPENSE);
        }
    }
}
