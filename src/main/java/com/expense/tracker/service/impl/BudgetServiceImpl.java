package com.expense.tracker.service.impl;

import com.expense.tracker.domain.Budget;
import com.expense.tracker.domain.BudgetEvaluation;
import com.expense.tracker.domain.Category;
import com.expense.tracker.domain.enums.BudgetStatus;
import com.expense.tracker.domain.enums.TransactionType;
import com.expense.tracker.repository.BudgetRepository;
import com.expense.tracker.repository.CategoryRepository;
import com.expense.tracker.repository.TransactionRepository;
import com.expense.tracker.security.SessionManager;
import com.expense.tracker.service.BudgetService;
import com.expense.tracker.util.InputValidator;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public class BudgetServiceImpl implements BudgetService {
    private final BudgetRepository budgetRepository;
    private final CategoryRepository categoryRepository;
    private final TransactionRepository transactionRepository;
    private final SessionManager sessionManager;

    public BudgetServiceImpl(BudgetRepository budgetRepository,
                             CategoryRepository categoryRepository,
                             TransactionRepository transactionRepository,
                             SessionManager sessionManager) {
        this.budgetRepository = budgetRepository;
        this.categoryRepository = categoryRepository;
        this.transactionRepository = transactionRepository;
        this.sessionManager = sessionManager;
    }

    @Override
    public Budget setBudget(long categoryId, YearMonth monthYear, BigDecimal limitAmount) {
        long userId = sessionManager.requireUserId();
        InputValidator.validatePositiveAmount(limitAmount, "Budget amount");

        Category category = categoryRepository.findById(categoryId)
            .filter(c -> c.getUserId() == userId)
            .orElseThrow(() -> new IllegalArgumentException("Invalid category selected"));

        if (category.getType() != TransactionType.EXPENSE) {
            throw new IllegalArgumentException("Budgets can only be set for expense categories");
        }

        Budget budget = new Budget();
        budget.setUserId(userId);
        budget.setCategoryId(categoryId);
        budget.setMonthYear(monthYear);
        budget.setLimitAmount(limitAmount);
        return budgetRepository.upsert(budget);
    }

    @Override
    public Budget getBudget(long categoryId, YearMonth monthYear) {
        return budgetRepository.findByUserCategoryAndMonth(sessionManager.requireUserId(), categoryId, monthYear)
            .orElseThrow(() -> new IllegalArgumentException("Budget not found"));
    }

    @Override
    public List<Budget> listBudgets() {
        return budgetRepository.findByUser(sessionManager.requireUserId());
    }

    @Override
    public List<BudgetEvaluation> evaluateOverspend(YearMonth monthYear) {
        long userId = sessionManager.requireUserId();
        List<Budget> budgets = budgetRepository.findByUserAndMonth(userId, monthYear);
        List<BudgetEvaluation> evaluations = new ArrayList<>();

        for (Budget budget : budgets) {
            BigDecimal spent = BigDecimal.valueOf(
                transactionRepository.sumExpensesByCategoryAndMonth(userId, budget.getCategoryId(), monthYear.toString())
            );
            BigDecimal remaining = budget.getLimitAmount().subtract(spent);
            BudgetStatus status = resolveStatus(spent, budget.getLimitAmount());
            evaluations.add(new BudgetEvaluation(budget, spent, remaining, status));
        }

        return evaluations;
    }

    private BudgetStatus resolveStatus(BigDecimal spent, BigDecimal limit) {
        if (spent.compareTo(limit) > 0) {
            return BudgetStatus.OVER_LIMIT;
        }

        BigDecimal threshold = limit.multiply(BigDecimal.valueOf(0.8));
        if (spent.compareTo(threshold) >= 0) {
            return BudgetStatus.NEAR_LIMIT;
        }
        return BudgetStatus.UNDER_LIMIT;
    }
}
