package com.expense.tracker.ui.controller;

import com.expense.tracker.domain.Category;
import com.expense.tracker.domain.enums.TransactionType;
import com.expense.tracker.service.BudgetService;
import com.expense.tracker.service.TransactionService;
import com.expense.tracker.ui.UiAlerts;
import com.expense.tracker.ui.view.BudgetsView;

import javafx.collections.FXCollections;
import javafx.scene.Parent;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

public class BudgetsController {
    private final BudgetService budgetService;
    private final TransactionService transactionService;
    private final BudgetsView view;

    public BudgetsController(BudgetService budgetService, TransactionService transactionService) {
        this.budgetService = budgetService;
        this.transactionService = transactionService;
        this.view = new BudgetsView();
        initialize();
    }

    public Parent view() {
        return view.root();
    }

    public void refresh() {
        YearMonth month = selectedMonth();
        view.table().setItems(FXCollections.observableArrayList(budgetService.evaluateOverspend(month)));
        loadCategories();
    }

    private void initialize() {
        YearMonth current = YearMonth.now();
        for (int i = 0; i < 12; i++) {
            view.monthPicker().getItems().add(current.minusMonths(i));
        }
        view.monthPicker().setValue(current);

        loadCategories();

        view.saveBudgetButton().setOnAction(event -> {
            try {
                Category category = view.categoryCombo().getValue();
                if (category == null) {
                    throw new IllegalArgumentException("Select an expense category");
                }
                BigDecimal amount;
                try {
                    amount = new BigDecimal(view.amountField().getText().trim());
                } catch (Exception ex) {
                    throw new IllegalArgumentException("Enter a valid budget amount");
                }

                budgetService.setBudget(category.getId(), selectedMonth(), amount);
                view.amountField().clear();
                refresh();
            } catch (Exception ex) {
                UiAlerts.error("Budget Error", ex.getMessage());
            }
        });

        view.refreshButton().setOnAction(event -> refresh());
        view.monthPicker().setOnAction(event -> refresh());

        refresh();
    }

    private void loadCategories() {
        List<Category> categories = transactionService.categoriesByType(TransactionType.EXPENSE);
        view.categoryCombo().setItems(FXCollections.observableArrayList(categories));
        if (!categories.isEmpty() && view.categoryCombo().getValue() == null) {
            view.categoryCombo().setValue(categories.get(0));
        }
    }

    private YearMonth selectedMonth() {
        YearMonth selected = view.monthPicker().getValue();
        return selected == null ? YearMonth.now() : selected;
    }
}
