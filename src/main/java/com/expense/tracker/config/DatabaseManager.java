package com.expense.tracker.config;

import java.io.IOException;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseManager {
    private static String databaseUrl = AppConfig.defaultDatabaseUrl();

    private DatabaseManager() {
    }

    public static void initialize() {
        try {
            Files.createDirectories(AppConfig.dataDirectory());
            DatabaseInitializer.initializeSchema(getConnection());
        } catch (IOException e) {
            throw new IllegalStateException("Unable to create application data directory", e);
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to initialize database", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        Connection connection = DriverManager.getConnection(databaseUrl);
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }
        return connection;
    }

    public static void setDatabaseUrl(String url) {
        databaseUrl = url;
    }

    public static void resetDefaultDatabaseUrl() {
        databaseUrl = AppConfig.defaultDatabaseUrl();
    }
}
