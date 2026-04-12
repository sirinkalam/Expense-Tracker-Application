package com.expense.tracker.service;

import com.expense.tracker.domain.MonthlySummary;
import com.expense.tracker.domain.enums.TransactionType;
import com.expense.tracker.reporting.BudgetVsActualItem;
import com.expense.tracker.reporting.CategoryBreakdownItem;
import com.expense.tracker.reporting.ReportTransactionRow;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

public interface ReportService {
    MonthlySummary monthlySummary(YearMonth monthYear);

    List<CategoryBreakdownItem> categoryBreakdown(YearMonth monthYear);

    List<BudgetVsActualItem> budgetVsActual(YearMonth monthYear);

    List<ReportTransactionRow> filteredTransactions(LocalDate from, LocalDate to, TransactionType type, Long categoryId);

    Path exportCsv(List<ReportTransactionRow> rows, Path outputPath) throws IOException;
}
