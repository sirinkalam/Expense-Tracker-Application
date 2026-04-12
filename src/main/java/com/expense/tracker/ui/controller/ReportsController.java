package com.expense.tracker.ui.controller;

import com.expense.tracker.config.AppConfig;
import com.expense.tracker.domain.Category;
import com.expense.tracker.reporting.ReportTransactionRow;
import com.expense.tracker.service.ReportService;
import com.expense.tracker.service.TransactionService;
import com.expense.tracker.ui.UiAlerts;
import com.expense.tracker.ui.view.ReportsView;

import javafx.collections.FXCollections;
import javafx.scene.Parent;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ReportsController {
    private final ReportService reportService;
    private final TransactionService transactionService;
    private final ReportsView view;
    private List<ReportTransactionRow> currentRows;

    public ReportsController(ReportService reportService, TransactionService transactionService) {
        this.reportService = reportService;
        this.transactionService = transactionService;
        this.view = new ReportsView();
        this.currentRows = new ArrayList<>();
        initialize();
    }

    public Parent view() {
        return view.root();
    }

    public void refresh() {
        loadCategories();
    }

    private void initialize() {
        loadCategories();
        view.exportButton().setDisable(true);

        view.loadButton().setOnAction(event -> {
            try {
                validateDateRange(view.fromDate().getValue(), view.toDate().getValue());

                currentRows = reportService.filteredTransactions(
                    view.fromDate().getValue(),
                    view.toDate().getValue(),
                    view.typeFilter().getValue(),
                    selectedCategoryId()
                );
                view.table().setItems(FXCollections.observableArrayList(currentRows));
                view.statusLabel().setText("Loaded " + currentRows.size() + " rows.");
                view.exportButton().setDisable(currentRows.isEmpty());
            } catch (Exception ex) {
                UiAlerts.error("Report Error", ex.getMessage());
            }
        });

        view.resetButton().setOnAction(event -> {
            view.fromDate().setValue(null);
            view.toDate().setValue(null);
            view.typeFilter().setValue(null);
            view.categoryFilter().setValue(null);
            currentRows = new ArrayList<>();
            view.table().setItems(FXCollections.observableArrayList(currentRows));
            view.statusLabel().setText("Filters reset.");
            view.exportButton().setDisable(true);
        });

        view.exportButton().setOnAction(event -> {
            try {
                if (currentRows.isEmpty()) {
                    throw new IllegalArgumentException("No report rows available to export");
                }
                Path exportDir = AppConfig.dataDirectory().resolve("exports");
                String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
                Path output = exportDir.resolve("expense-report-" + timestamp + ".csv");
                Path exported = reportService.exportCsv(currentRows, output);
                UiAlerts.info("CSV Exported", "Report exported to:\n" + exported);
            } catch (Exception ex) {
                UiAlerts.error("Export Error", ex.getMessage());
            }
        });

        // Preload current month report.
        view.fromDate().setValue(LocalDate.now().withDayOfMonth(1));
        view.toDate().setValue(LocalDate.now());
        view.loadButton().fire();
    }

    private void loadCategories() {
        view.categoryFilter().setItems(FXCollections.observableArrayList(transactionService.allCategories()));
    }

    private Long selectedCategoryId() {
        Category category = view.categoryFilter().getValue();
        return category == null ? null : category.getId();
    }

    private void validateDateRange(LocalDate from, LocalDate to) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new IllegalArgumentException("From date cannot be after To date");
        }
    }
}
