package com.expense.tracker.service.impl;

import com.expense.tracker.domain.Category;
import com.expense.tracker.domain.Transaction;
import com.expense.tracker.domain.enums.TransactionType;
import com.expense.tracker.repository.CategoryRepository;
import com.expense.tracker.repository.TransactionRepository;
import com.expense.tracker.security.SessionManager;
import com.expense.tracker.service.TransactionService;
import com.expense.tracker.util.InputValidator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class TransactionServiceImpl implements TransactionService {
    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;
    private final SessionManager sessionManager;

    public TransactionServiceImpl(TransactionRepository transactionRepository,
                                  CategoryRepository categoryRepository,
                                  SessionManager sessionManager) {
        this.transactionRepository = transactionRepository;
        this.categoryRepository = categoryRepository;
        this.sessionManager = sessionManager;
    }

    @Override
    public Transaction create(Transaction transaction) {
        long userId = sessionManager.requireUserId();
        validateTransaction(transaction);

        Category category = categoryRepository.findById(transaction.getCategoryId())
            .filter(c -> c.getUserId() == userId)
            .orElseThrow(() -> new IllegalArgumentException("Invalid category selected"));

        transaction.setUserId(userId);
        transaction.setType(category.getType());
        transaction.setCreatedAt(LocalDateTime.now());
        return transactionRepository.save(transaction);
    }

    @Override
    public Transaction update(Transaction transaction) {
        long userId = sessionManager.requireUserId();
        validateTransaction(transaction);

        Category category = categoryRepository.findById(transaction.getCategoryId())
            .filter(c -> c.getUserId() == userId)
            .orElseThrow(() -> new IllegalArgumentException("Invalid category selected"));

        transactionRepository.findById(transaction.getId(), userId)
            .orElseThrow(() -> new IllegalArgumentException("Transaction not found"));

        transaction.setUserId(userId);
        transaction.setType(category.getType());
        transaction.setUpdatedAt(LocalDateTime.now());
        return transactionRepository.update(transaction);
    }

    @Override
    public void delete(long transactionId) {
        transactionRepository.deleteById(transactionId, sessionManager.requireUserId());
    }

    @Override
    public List<Transaction> list() {
        return transactionRepository.findByUser(sessionManager.requireUserId());
    }

    @Override
    public List<Transaction> filter(LocalDate from, LocalDate to, TransactionType type, Long categoryId) {
        return transactionRepository.findByFilter(sessionManager.requireUserId(), from, to, type, categoryId);
    }

    @Override
    public Map<TransactionType, BigDecimal> calculateTotals(LocalDate from, LocalDate to) {
        Map<TransactionType, BigDecimal> totals = new EnumMap<>(TransactionType.class);
        totals.put(TransactionType.INCOME, BigDecimal.ZERO);
        totals.put(TransactionType.EXPENSE, BigDecimal.ZERO);

        List<Transaction> transactions = filter(from, to, null, null);
        for (Transaction transaction : transactions) {
            totals.compute(transaction.getType(), (key, amount) -> amount.add(transaction.getAmount()));
        }
        return totals;
    }

    @Override
    public Category ensureCategory(String name, TransactionType type) {
        long userId = sessionManager.requireUserId();
        InputValidator.validateCategoryName(name);

        return categoryRepository.findByUserAndNameAndType(userId, name.trim(), type)
            .orElseGet(() -> categoryRepository.save(new Category(0, userId, name.trim(), type, LocalDateTime.now())));
    }

    @Override
    public List<Category> categoriesByType(TransactionType type) {
        return categoryRepository.findByUserAndType(sessionManager.requireUserId(), type);
    }

    @Override
    public List<Category> allCategories() {
        return categoryRepository.findAllByUser(sessionManager.requireUserId());
    }

    private void validateTransaction(Transaction transaction) {
        InputValidator.validatePositiveAmount(transaction.getAmount(), "Amount");
        InputValidator.validateDate(transaction.getTransactionDate());
        if (transaction.getCategoryId() <= 0) {
            throw new IllegalArgumentException("Category is required");
        }
    }
}
