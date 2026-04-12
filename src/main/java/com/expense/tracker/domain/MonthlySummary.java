package com.expense.tracker.domain;

import java.math.BigDecimal;
import java.time.YearMonth;

public class MonthlySummary {
    private YearMonth month;
    private BigDecimal totalIncome;
    private BigDecimal totalExpense;
    private BigDecimal net;

    public MonthlySummary(YearMonth month, BigDecimal totalIncome, BigDecimal totalExpense) {
        this.month = month;
        this.totalIncome = totalIncome;
        this.totalExpense = totalExpense;
        this.net = totalIncome.subtract(totalExpense);
    }

    public YearMonth getMonth() {
        return month;
    }

    public BigDecimal getTotalIncome() {
        return totalIncome;
    }

    public BigDecimal getTotalExpense() {
        return totalExpense;
    }

    public BigDecimal getNet() {
        return net;
    }
}
