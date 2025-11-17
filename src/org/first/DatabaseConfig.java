package org.first;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.DriverManager;

public class DatabaseConfig {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/accounting_system";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "cjhnb";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }
}

