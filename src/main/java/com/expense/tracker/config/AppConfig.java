package com.expense.tracker.config;

import java.nio.file.Path;
import java.nio.file.Paths;

public final class AppConfig {
    public static final String APP_NAME = "Expense Tracker";
    public static final String DEFAULT_CURRENCY = "INR";
    public static final String DEFAULT_TIMEZONE = "Asia/Kolkata";

    private static final Path DATA_DIRECTORY = Paths.get(System.getProperty("user.home"), ".expense-tracker");
    private static final Path DATABASE_PATH = DATA_DIRECTORY.resolve("expense-tracker.db");

    private AppConfig() {
    }

    public static Path dataDirectory() {
        return DATA_DIRECTORY;
    }

    public static String defaultDatabaseUrl() {
        return "jdbc:sqlite:" + DATABASE_PATH;
    }
}
