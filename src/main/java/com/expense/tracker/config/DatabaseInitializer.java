package com.expense.tracker.config;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseInitializer {
    private DatabaseInitializer() {
    }

    public static void initializeSchema(Connection connection) throws SQLException {
        try (connection; Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");

            statement.execute("""
                CREATE TABLE IF NOT EXISTS users (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    username TEXT NOT NULL UNIQUE,
                    password_hash TEXT NOT NULL,
                    salt TEXT NOT NULL,
                    created_at TEXT NOT NULL
                )
            """);

            statement.execute("""
                CREATE TABLE IF NOT EXISTS categories (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id INTEGER NOT NULL,
                    name TEXT NOT NULL,
                    type TEXT NOT NULL CHECK(type IN ('INCOME', 'EXPENSE')),
                    created_at TEXT NOT NULL,
                    UNIQUE(user_id, name, type),
                    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
                )
            """);

            statement.execute("""
                CREATE TABLE IF NOT EXISTS transactions (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id INTEGER NOT NULL,
                    category_id INTEGER NOT NULL,
                    type TEXT NOT NULL CHECK(type IN ('INCOME', 'EXPENSE')),
                    amount REAL NOT NULL CHECK(amount > 0),
                    transaction_date TEXT NOT NULL,
                    description TEXT,
                    created_at TEXT NOT NULL,
                    updated_at TEXT,
                    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
                    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE RESTRICT
                )
            """);

            statement.execute("""
                CREATE TABLE IF NOT EXISTS budgets (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id INTEGER NOT NULL,
                    category_id INTEGER NOT NULL,
                    month_year TEXT NOT NULL,
                    limit_amount REAL NOT NULL CHECK(limit_amount > 0),
                    created_at TEXT NOT NULL,
                    updated_at TEXT,
                    UNIQUE(user_id, category_id, month_year),
                    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
                    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE CASCADE
                )
            """);

            statement.execute("CREATE INDEX IF NOT EXISTS idx_transactions_user_date ON transactions(user_id, transaction_date)");
            statement.execute("CREATE INDEX IF NOT EXISTS idx_transactions_user_category ON transactions(user_id, category_id)");
            statement.execute("CREATE INDEX IF NOT EXISTS idx_budgets_user_month ON budgets(user_id, month_year)");
            statement.execute("CREATE INDEX IF NOT EXISTS idx_categories_user_type ON categories(user_id, type)");

            migrateLegacySchema(connection, statement);
        }
    }

    private static void migrateLegacySchema(Connection connection, Statement statement) throws SQLException {
        // Support older local DBs created before current schema fields existed.
        ensureColumn(connection, statement, "users", "password_hash", "TEXT NOT NULL DEFAULT ''");
        ensureColumn(connection, statement, "users", "salt", "TEXT NOT NULL DEFAULT ''");
        ensureColumn(connection, statement, "users", "created_at", "TEXT NOT NULL DEFAULT '1970-01-01T00:00:00'");

        ensureColumn(connection, statement, "categories", "created_at", "TEXT NOT NULL DEFAULT '1970-01-01T00:00:00'");
        ensureColumn(connection, statement, "transactions", "updated_at", "TEXT");
        ensureColumn(connection, statement, "budgets", "updated_at", "TEXT");
    }

    private static void ensureColumn(Connection connection, Statement statement, String tableName, String columnName,
                                     String definition) throws SQLException {
        if (columnExists(connection, tableName, columnName)) {
            return;
        }
        statement.execute("ALTER TABLE " + tableName + " ADD COLUMN " + columnName + " " + definition);
    }

    private static boolean columnExists(Connection connection, String tableName, String columnName) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("PRAGMA table_info(" + tableName + ")")) {
            while (resultSet.next()) {
                if (columnName.equalsIgnoreCase(resultSet.getString("name"))) {
                    return true;
                }
            }
            return false;
        }
    }
}
