package org.first;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class TransactionDAO {

    public boolean addTransaction(double amount, String accountId, String categoryId,
                                  String description, TransactionType type) {
        String sql = "INSERT INTO transactions (id, amount, account_id, category_id, description, type) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            // Start transaction
            conn.setAutoCommit(false);

            try {
                String id = UUID.randomUUID().toString();

                // Insert transaction
                stmt.setString(1, id);
                stmt.setDouble(2, amount);
                stmt.setString(3, accountId);
                stmt.setString(4, categoryId);
                stmt.setString(5, description);
                stmt.setString(6, type.name());

                int rowsAffected = stmt.executeUpdate();

                if (rowsAffected <= 0) {
                    conn.rollback();
                    return false;
                }

                // Update account balance
                String updateAccountSql = "UPDATE accounts SET balance = balance " +
                        (type == TransactionType.INCOME ? "+" : "-") +
                        " ? WHERE id = ?";

                try (PreparedStatement updateStmt = conn.prepareStatement(updateAccountSql)) {
                    updateStmt.setDouble(1, amount);
                    updateStmt.setString(2, accountId);

                    int updateRows = updateStmt.executeUpdate();
                    if (updateRows <= 0) {
                        conn.rollback();
                        return false;
                    }
                }

                // Commit transaction
                conn.commit();
                return true;

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean removeTransaction(String transactionId) {
        String selectSql = "SELECT account_id, amount, type FROM transactions WHERE id = ?";
        String deleteSql = "DELETE FROM transactions WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement selectStmt = conn.prepareStatement(selectSql);
             PreparedStatement deleteStmt = conn.prepareStatement(deleteSql)) {

            // Start transaction
            conn.setAutoCommit(false);

            try {
                // Get transaction details before deletion
                selectStmt.setString(1, transactionId);
                ResultSet rs = selectStmt.executeQuery();

                if (rs.next()) {
                    String accountId = rs.getString("account_id");
                    double amount = rs.getDouble("amount");
                    TransactionType type = TransactionType.valueOf(rs.getString("type"));

                    // Delete the transaction
                    deleteStmt.setString(1, transactionId);
                    int rowsAffected = deleteStmt.executeUpdate();

                    if (rowsAffected > 0) {
                        // Rollback account balance
                        String updateAccountSql = "UPDATE accounts SET balance = balance " +
                                (type == TransactionType.INCOME ? "-" : "+") +
                                " ? WHERE id = ?";

                        try (PreparedStatement updateStmt = conn.prepareStatement(updateAccountSql)) {
                            updateStmt.setDouble(1, amount);
                            updateStmt.setString(2, accountId);

                            int updateRows = updateStmt.executeUpdate();
                            if (updateRows <= 0) {
                                conn.rollback();
                                return false;
                            }
                        }

                        // Commit transaction
                        conn.commit();
                        return true;
                    }
                }

                conn.rollback();
                return false;

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Transaction> getTransactionsByDateRange(LocalDate startDate, LocalDate endDate) {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE DATE(transaction_time) BETWEEN ? AND ? ORDER BY transaction_time DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, java.sql.Date.valueOf(startDate));
            stmt.setDate(2, java.sql.Date.valueOf(endDate));

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Transaction transaction = new Transaction(
                        rs.getString("id"),
                        rs.getDouble("amount"),
                        rs.getString("account_id"),
                        rs.getString("category_id"),
                        rs.getString("description"),
                        TransactionType.valueOf(rs.getString("type"))
                );
                transactions.add(transaction);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return transactions;
    }

    public Map<String, Double> getSummaryByCategory(CategoryType type, LocalDate startDate, LocalDate endDate) {
        Map<String, Double> summary = new HashMap<>();
        String sql = "SELECT c.name, SUM(t.amount) as total " +
                "FROM transactions t " +
                "JOIN categories c ON t.category_id = c.id " +
                "WHERE c.type = ? AND DATE(t.transaction_time) BETWEEN ? AND ? " +
                "GROUP BY c.name";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, type.name());
            stmt.setDate(2, java.sql.Date.valueOf(startDate));
            stmt.setDate(3, java.sql.Date.valueOf(endDate));

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                summary.put(rs.getString("name"), rs.getDouble("total"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return summary;
    }
}
