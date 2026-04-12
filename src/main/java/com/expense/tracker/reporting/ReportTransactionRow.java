package com.expense.tracker.reporting;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ReportTransactionRow {
    private final LocalDate date;
    private final String type;
    private final String category;
    private final BigDecimal amount;
    private final String description;

    public ReportTransactionRow(LocalDate date, String type, String category, BigDecimal amount, String description) {
        this.date = date;
        this.type = type;
        this.category = category;
        this.amount = amount;
        this.description = description;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getType() {
        return type;
    }

    public String getCategory() {
        return category;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }
}
