package com.expense.tracker.reporting;

import java.math.BigDecimal;

public class CategoryBreakdownItem {
    private final String categoryName;
    private final BigDecimal amount;

    public CategoryBreakdownItem(String categoryName, BigDecimal amount) {
        this.categoryName = categoryName;
        this.amount = amount;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public BigDecimal getAmount() {
        return amount;
    }
}
