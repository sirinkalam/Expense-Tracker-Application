package com.expense.tracker.repository;

import com.expense.tracker.domain.Budget;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

public interface BudgetRepository {
    Budget upsert(Budget budget);

    Optional<Budget> findByUserCategoryAndMonth(long userId, long categoryId, YearMonth monthYear);

    List<Budget> findByUserAndMonth(long userId, YearMonth monthYear);

    List<Budget> findByUser(long userId);
}
