package com.expense.tracker.ui.controller;

import com.expense.tracker.domain.Category;
import com.expense.tracker.domain.Transaction;
import com.expense.tracker.domain.enums.TransactionType;
import com.expense.tracker.service.TransactionService;
import com.expense.tracker.ui.UiAlerts;
import com.expense.tracker.ui.view.TransactionsView;

import javafx.collections.FXCollections;
import javafx.scene.Parent;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class TransactionsController {
    private final TransactionService transactionService;
    private final TransactionsView view;

    public TransactionsController(TransactionService transactionService) {
        this.transactionService = transactionService;
        this.view = new TransactionsView();
        initialize();
    }

    public Parent view() {
        return view.root();
    }

    public void refresh() {
        loadCategoriesForType();
        loadFilterCategories();
        loadTable(transactionService.list());
        updateActionButtons();
    }

    public void clearForm() {
        view.dateField().setValue(LocalDate.now());
        view.amountField().clear();
        view.descriptionField().clear();
        view.newCategoryField().clear();
        view.transactionTable().getSelectionModel().clearSelection();
        updateActionButtons();
    }

    private void initialize() {
        view.typeCombo().setValue(TransactionType.EXPENSE);
        view.dateField().setValue(LocalDate.now());

        view.typeCombo().setOnAction(event -> loadCategoriesForType());

        view.addCategoryButton().setOnAction(event -> {
            try {
                TransactionType type = view.typeCombo().getValue();
                if (type == null) {
                    throw new IllegalArgumentException("Select a type before creating a category");
                }
                String categoryName = view.newCategoryField().getText();
                if (categoryName == null || categoryName.isBlank()) {
                    throw new IllegalArgumentException("Enter a category name before adding it");
                }

                Category category = transactionService.ensureCategory(categoryName, type);
                view.newCategoryField().clear();
                loadCategoriesForType();
                view.categoryCombo().setValue(category);
            } catch (Exception ex) {
                UiAlerts.error("Category Error", ex.getMessage());
            }
        });

        view.saveButton().setOnAction(event -> {
            try {
                Transaction transaction = formToTransaction();
                transactionService.create(transaction);
                refresh();
                clearForm();
            } catch (Exception ex) {
                UiAlerts.error("Save Error", ex.getMessage());
            }
        });

        view.updateButton().setOnAction(event -> {
            try {
                Transaction selected = view.transactionTable().getSelectionModel().getSelectedItem();
                if (selected == null) {
                    throw new IllegalArgumentException("Select a transaction to update");
                }
                Transaction updated = formToTransaction();
                updated.setId(selected.getId());
                transactionService.update(updated);
                refresh();
                clearForm();
            } catch (Exception ex) {
                UiAlerts.error("Update Error", ex.getMessage());
            }
        });

        view.deleteButton().setOnAction(event -> {
            try {
                Transaction selected = view.transactionTable().getSelectionModel().getSelectedItem();
                if (selected == null) {
                    throw new IllegalArgumentException("Select a transaction to delete");
                }
                transactionService.delete(selected.getId());
                refresh();
                clearForm();
            } catch (Exception ex) {
                UiAlerts.error("Delete Error", ex.getMessage());
            }
        });

        view.clearButton().setOnAction(event -> clearForm());

        view.applyFilterButton().setOnAction(event -> {
            try {
                LocalDate from = view.filterFromDate().getValue();
                LocalDate to = view.filterToDate().getValue();
                if (from != null && to != null && from.isAfter(to)) {
                    throw new IllegalArgumentException("From date cannot be after To date");
                }

                TransactionType type = view.filterType().getValue();
                Category category = view.filterCategory().getValue();
                Long categoryId = category == null ? null : category.getId();

                loadTable(transactionService.filter(from, to, type, categoryId));
            } catch (Exception ex) {
                UiAlerts.error("Filter Error", ex.getMessage());
            }
        });

        view.resetFilterButton().setOnAction(event -> {
            view.filterFromDate().setValue(null);
            view.filterToDate().setValue(null);
            view.filterType().setValue(null);
            view.filterCategory().setValue(null);
            loadTable(transactionService.list());
        });

        view.transactionTable().getSelectionModel().selectedItemProperty().addListener((obs, oldValue, selected) -> {
            if (selected == null) {
                updateActionButtons();
                return;
            }
            view.dateField().setValue(selected.getTransactionDate());
            view.typeCombo().setValue(selected.getType());
            loadCategoriesForType();
            view.amountField().setText(selected.getAmount().toPlainString());
            view.descriptionField().setText(selected.getDescription() == null ? "" : selected.getDescription());
            view.categoryCombo().getItems().stream()
                .filter(category -> category.getId() == selected.getCategoryId())
                .findFirst()
                .ifPresent(category -> view.categoryCombo().setValue(category));
            updateActionButtons();
        });

        refresh();
        clearForm();
    }

    private Transaction formToTransaction() {
        Category category = view.categoryCombo().getValue();
        if (category == null) {
            throw new IllegalArgumentException("Please select a category");
        }

        LocalDate date = view.dateField().getValue();
        if (date == null) {
            throw new IllegalArgumentException("Please select a transaction date");
        }

        BigDecimal amount;
        try {
            amount = new BigDecimal(view.amountField().getText().trim());
        } catch (Exception ex) {
            throw new IllegalArgumentException("Enter a valid amount");
        }

        Transaction transaction = new Transaction();
        transaction.setCategoryId(category.getId());
        transaction.setTransactionDate(date);
        transaction.setAmount(amount);
        transaction.setDescription(view.descriptionField().getText().trim());
        transaction.setType(view.typeCombo().getValue());
        return transaction;
    }

    private void loadCategoriesForType() {
        TransactionType type = view.typeCombo().getValue();
        List<Category> categories = type == null ? List.of() : transactionService.categoriesByType(type);
        view.categoryCombo().setItems(FXCollections.observableArrayList(categories));
        if (!categories.isEmpty() && view.categoryCombo().getValue() == null) {
            view.categoryCombo().setValue(categories.get(0));
        }
    }

    private void loadFilterCategories() {
        view.filterCategory().setItems(FXCollections.observableArrayList(transactionService.allCategories()));
    }

    private void loadTable(List<Transaction> transactions) {
        view.transactionTable().setItems(FXCollections.observableArrayList(transactions));
    }

    private void updateActionButtons() {
        boolean selected = view.transactionTable().getSelectionModel().getSelectedItem() != null;
        view.updateButton().setDisable(!selected);
        view.deleteButton().setDisable(!selected);
    }
}
