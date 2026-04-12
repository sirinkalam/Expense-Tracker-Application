package com.expense.tracker.service.impl;

import com.expense.tracker.domain.Category;
import com.expense.tracker.domain.UserProfile;
import com.expense.tracker.domain.enums.TransactionType;
import com.expense.tracker.repository.CategoryRepository;
import com.expense.tracker.repository.UserRepository;
import com.expense.tracker.security.PasswordHasher;
import com.expense.tracker.security.SessionManager;
import com.expense.tracker.service.AuthService;
import com.expense.tracker.util.InputValidator;

import java.time.LocalDateTime;
import java.util.List;

public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final PasswordHasher passwordHasher;
    private final SessionManager sessionManager;

    public AuthServiceImpl(UserRepository userRepository,
                           CategoryRepository categoryRepository,
                           PasswordHasher passwordHasher,
                           SessionManager sessionManager) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.passwordHasher = passwordHasher;
        this.sessionManager = sessionManager;
    }

    @Override
    public UserProfile register(String username, String password) {
        String normalizedUsername = username == null ? null : username.trim();
        InputValidator.validateUsername(normalizedUsername);
        InputValidator.validatePassword(password);

        userRepository.findByUsername(normalizedUsername).ifPresent(existing -> {
            throw new IllegalArgumentException("Username already exists");
        });

        String salt = passwordHasher.generateSalt();
        String hash = passwordHasher.hashPassword(password, salt);
        UserProfile user = new UserProfile(0, normalizedUsername, hash, salt, LocalDateTime.now());
        UserProfile saved = userRepository.save(user);
        try {
            seedDefaultCategories(saved.getId());
        } catch (RuntimeException ex) {
            // Keep registration usable even when legacy DB/category constraints are inconsistent.
        }
        sessionManager.login(saved);
        return saved;
    }

    @Override
    public UserProfile login(String username, String password) {
        String normalizedUsername = username == null ? null : username.trim();
        InputValidator.validateUsername(normalizedUsername);
        InputValidator.validatePassword(password);

        UserProfile user = userRepository.findByUsername(normalizedUsername)
            .orElseThrow(() -> new IllegalArgumentException("Invalid username or password"));

        if (!passwordHasher.verifyPassword(password, user.getSalt(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid username or password");
        }

        sessionManager.login(user);
        return user;
    }

    @Override
    public void logout() {
        sessionManager.logout();
    }

    @Override
    public boolean isAuthenticated() {
        return sessionManager.isAuthenticated();
    }

    private void seedDefaultCategories(long userId) {
        List<String> incomeCategories = List.of("Salary", "Freelance", "Interest", "Bonus");
        List<String> expenseCategories = List.of("Food", "Transport", "Utilities", "Health", "Entertainment", "Shopping");

        incomeCategories.forEach(name -> createCategoryIfMissing(userId, name, TransactionType.INCOME));
        expenseCategories.forEach(name -> createCategoryIfMissing(userId, name, TransactionType.EXPENSE));
    }

    private void createCategoryIfMissing(long userId, String categoryName, TransactionType type) {
        categoryRepository.findByUserAndNameAndType(userId, categoryName, type)
            .orElseGet(() -> categoryRepository.save(new Category(0, userId, categoryName, type, LocalDateTime.now())));
    }
}
