package com.expense.tracker.service.impl;

import com.expense.tracker.domain.Budget;
import com.expense.tracker.domain.MonthlySummary;
import com.expense.tracker.domain.Transaction;
import com.expense.tracker.domain.enums.TransactionType;
import com.expense.tracker.reporting.BudgetVsActualItem;
import com.expense.tracker.reporting.CategoryBreakdownItem;
import com.expense.tracker.reporting.ReportTransactionRow;
import com.expense.tracker.repository.BudgetRepository;
import com.expense.tracker.repository.CategoryRepository;
import com.expense.tracker.repository.TransactionRepository;
import com.expense.tracker.security.SessionManager;
import com.expense.tracker.service.ReportService;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ReportServiceImpl implements ReportService {
    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;
    private final BudgetRepository budgetRepository;
    private final SessionManager sessionManager;

    public ReportServiceImpl(TransactionRepository transactionRepository,
                             CategoryRepository categoryRepository,
                             BudgetRepository budgetRepository,
                             SessionManager sessionManager) {
        this.transactionRepository = transactionRepository;
        this.categoryRepository = categoryRepository;
        this.budgetRepository = budgetRepository;
        this.sessionManager = sessionManager;
    }

    @Override
    public MonthlySummary monthlySummary(YearMonth monthYear) {
        long userId = sessionManager.requireUserId();
        BigDecimal income = BigDecimal.valueOf(
            transactionRepository.sumByTypeAndMonth(userId, TransactionType.INCOME, monthYear.toString())
        );
        BigDecimal expense = BigDecimal.valueOf(
            transactionRepository.sumByTypeAndMonth(userId, TransactionType.EXPENSE, monthYear.toString())
        );
        return new MonthlySummary(monthYear, income, expense);
    }

    @Override
    public List<CategoryBreakdownItem> categoryBreakdown(YearMonth monthYear) {
        long userId = sessionManager.requireUserId();
        return categoryRepository.findByUserAndType(userId, TransactionType.EXPENSE)
            .stream()
            .map(category -> new CategoryBreakdownItem(
                category.getName(),
                BigDecimal.valueOf(transactionRepository.sumExpensesByCategoryAndMonth(
                    userId, category.getId(), monthYear.toString()))
            ))
            .filter(item -> item.getAmount().compareTo(BigDecimal.ZERO) > 0)
            .collect(Collectors.toList());
    }

    @Override
    public List<BudgetVsActualItem> budgetVsActual(YearMonth monthYear) {
        long userId = sessionManager.requireUserId();
        List<Budget> budgets = budgetRepository.findByUserAndMonth(userId, monthYear);
        List<BudgetVsActualItem> rows = new ArrayList<>();

        for (Budget budget : budgets) {
            BigDecimal actual = BigDecimal.valueOf(
                transactionRepository.sumExpensesByCategoryAndMonth(userId, budget.getCategoryId(), monthYear.toString())
            );
            rows.add(new BudgetVsActualItem(budget.getCategoryName(), budget.getLimitAmount(), actual));
        }

        return rows;
    }

    @Override
    public List<ReportTransactionRow> filteredTransactions(LocalDate from, LocalDate to, TransactionType type, Long categoryId) {
        long userId = sessionManager.requireUserId();
        List<Transaction> transactions = transactionRepository.findByFilter(userId, from, to, type, categoryId);
        return transactions.stream()
            .map(txn -> new ReportTransactionRow(
                txn.getTransactionDate(),
                txn.getType().name(),
                txn.getCategoryName(),
                txn.getAmount(),
                txn.getDescription() == null ? "" : txn.getDescription()
            ))
            .collect(Collectors.toList());
    }

    @Override
    public Path exportCsv(List<ReportTransactionRow> rows, Path outputPath) throws IOException {
        Files.createDirectories(outputPath.getParent());

        List<String> lines = new ArrayList<>();
        lines.add("Date,Type,Category,Amount,Description");
        for (ReportTransactionRow row : rows) {
            lines.add(String.join(",",
                row.getDate().toString(),
                csv(row.getType()),
                csv(row.getCategory()),
                row.getAmount().toPlainString(),
                csv(row.getDescription())
            ));
        }
        Files.write(outputPath, lines, StandardCharsets.UTF_8);
        return outputPath;
    }

    private String csv(String text) {
        String safe = text == null ? "" : text;
        String escaped = safe.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }
}
