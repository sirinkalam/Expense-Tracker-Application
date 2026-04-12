package com.expense.tracker.repository;

import com.expense.tracker.domain.Transaction;
import com.expense.tracker.domain.enums.TransactionType;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository {
    Transaction save(Transaction transaction);

    Transaction update(Transaction transaction);

    void deleteById(long transactionId, long userId);

    Optional<Transaction> findById(long transactionId, long userId);

    List<Transaction> findByUser(long userId);

    List<Transaction> findByFilter(long userId, LocalDate from, LocalDate to, TransactionType type, Long categoryId);

    double sumByTypeAndMonth(long userId, TransactionType type, String monthYear);

    double sumExpensesByCategoryAndMonth(long userId, long categoryId, String monthYear);
}
