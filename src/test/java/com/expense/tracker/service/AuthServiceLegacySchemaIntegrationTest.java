package com.expense.tracker.service;

import com.expense.tracker.config.DatabaseManager;
import com.expense.tracker.domain.UserProfile;
import com.expense.tracker.repository.CategoryRepository;
import com.expense.tracker.repository.UserRepository;
import com.expense.tracker.repository.jdbc.JdbcCategoryRepository;
import com.expense.tracker.repository.jdbc.JdbcUserRepository;
import com.expense.tracker.security.PasswordHasher;
import com.expense.tracker.security.SessionManager;
import com.expense.tracker.service.impl.AuthServiceImpl;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthServiceLegacySchemaIntegrationTest {
    private Path tempDb;

    @BeforeEach
    void setUp() throws Exception {
        tempDb = Files.createTempFile("expense-tracker-legacy", ".db");
        DatabaseManager.setDatabaseUrl("jdbc:sqlite:" + tempDb);

        // Simulate an older DB schema missing salt/created_at and category created_at.
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + tempDb);
             Statement statement = connection.createStatement()) {
            statement.execute("CREATE TABLE users (id INTEGER PRIMARY KEY AUTOINCREMENT, username TEXT UNIQUE NOT NULL, password_hash TEXT)");
            statement.execute("CREATE TABLE categories (id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER NOT NULL, name TEXT NOT NULL, type TEXT NOT NULL)");
        }

        // Should migrate legacy schema and create missing tables/indexes.
        DatabaseManager.initialize();
    }

    @AfterEach
    void tearDown() throws Exception {
        DatabaseManager.resetDefaultDatabaseUrl();
        Files.deleteIfExists(tempDb);
    }

    @Test
    void registerWorksAfterLegacySchemaMigration() {
        UserRepository userRepository = new JdbcUserRepository();
        CategoryRepository categoryRepository = new JdbcCategoryRepository();
        SessionManager sessionManager = new SessionManager();

        AuthService authService = new AuthServiceImpl(userRepository, categoryRepository, new PasswordHasher(), sessionManager);

        UserProfile created = authService.register("legacy_user", "secure123");

        assertTrue(created.getId() > 0);
        assertTrue(authService.isAuthenticated());
        assertEquals("legacy_user", sessionManager.currentUser().getUsername());

        long categoryCount = categoryRepository.findAllByUser(created.getId()).size();
        assertTrue(categoryCount >= 1);
    }
}
