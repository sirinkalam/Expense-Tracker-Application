package com.expense.tracker.reporting;

import java.math.BigDecimal;

public class BudgetVsActualItem {
    private final String categoryName;
    private final BigDecimal budgetAmount;
    private final BigDecimal actualAmount;

    public BudgetVsActualItem(String categoryName, BigDecimal budgetAmount, BigDecimal actualAmount) {
        this.categoryName = categoryName;
        this.budgetAmount = budgetAmount;
        this.actualAmount = actualAmount;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public BigDecimal getBudgetAmount() {
        return budgetAmount;
    }

    public BigDecimal getActualAmount() {
        return actualAmount;
    }
}
