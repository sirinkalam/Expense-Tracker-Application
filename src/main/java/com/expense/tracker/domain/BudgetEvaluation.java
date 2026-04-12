package com.expense.tracker.domain;

import com.expense.tracker.domain.enums.BudgetStatus;

import java.math.BigDecimal;

public class BudgetEvaluation {
    private final Budget budget;
    private final BigDecimal spentAmount;
    private final BigDecimal remainingAmount;
    private final BudgetStatus status;

    public BudgetEvaluation(Budget budget, BigDecimal spentAmount, BigDecimal remainingAmount, BudgetStatus status) {
        this.budget = budget;
        this.spentAmount = spentAmount;
        this.remainingAmount = remainingAmount;
        this.status = status;
    }

    public Budget getBudget() {
        return budget;
    }

    public BigDecimal getSpentAmount() {
        return spentAmount;
    }

    public BigDecimal getRemainingAmount() {
        return remainingAmount;
    }

    public BudgetStatus getStatus() {
        return status;
    }
}
