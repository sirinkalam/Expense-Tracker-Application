package com.expense.tracker.service;

import com.expense.tracker.domain.Budget;
import com.expense.tracker.domain.BudgetEvaluation;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

public interface BudgetService {
    Budget setBudget(long categoryId, YearMonth monthYear, BigDecimal limitAmount);

    Budget getBudget(long categoryId, YearMonth monthYear);

    List<Budget> listBudgets();

    List<BudgetEvaluation> evaluateOverspend(YearMonth monthYear);
}
