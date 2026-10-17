package com.bookstore.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseConnection {
    private DatabaseConnection() {}

    public static boolean isConfigured() {
        return present("DB_URL") && present("DB_USER") && present("DB_PASSWORD");
    }

    public static Connection getConnection() throws SQLException {
        String url = System.getenv("DB_URL");
        String user = System.getenv("DB_USER");
        String password = System.getenv("DB_PASSWORD");
        if (url == null || url.isBlank() || user == null || user.isBlank() || password == null) {
            throw new IllegalStateException(
                    "MySQL is not configured. Set DB_URL, DB_USER, and DB_PASSWORD before using this feature.");
        }
        if (!url.startsWith("jdbc:mysql:")) {
            throw new IllegalStateException("DB_URL must be a MySQL JDBC URL beginning with jdbc:mysql:.");
        }
        return DriverManager.getConnection(url, user, password);
    }

    private static boolean present(String name) {
        String value = System.getenv(name);
        return value != null && !value.isBlank();
    }
}
