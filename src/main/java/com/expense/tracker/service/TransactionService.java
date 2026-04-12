package com.expense.tracker.service;

import com.expense.tracker.domain.Category;
import com.expense.tracker.domain.Transaction;
import com.expense.tracker.domain.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface TransactionService {
    Transaction create(Transaction transaction);

    Transaction update(Transaction transaction);

    void delete(long transactionId);

    List<Transaction> list();

    List<Transaction> filter(LocalDate from, LocalDate to, TransactionType type, Long categoryId);

    Map<TransactionType, BigDecimal> calculateTotals(LocalDate from, LocalDate to);

    Category ensureCategory(String name, TransactionType type);

    List<Category> categoriesByType(TransactionType type);

    List<Category> allCategories();
}
