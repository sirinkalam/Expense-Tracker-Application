package com.expense.tracker.ui.view;

import com.expense.tracker.domain.BudgetEvaluation;
import com.expense.tracker.domain.Category;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.YearMonth;

public class BudgetsView {
    private final VBox root;
    private final ComboBox<YearMonth> monthPicker;
    private final ComboBox<Category> categoryCombo;
    private final TextField amountField;
    private final Button saveBudgetButton;
    private final Button refreshButton;
    private final TableView<BudgetEvaluation> table;

    public BudgetsView() {
        root = new VBox(12);
        root.setPadding(new Insets(4));
        root.getStyleClass().add("screen-root");

        VBox formCard = new VBox(8);
        formCard.getStyleClass().add("panel-card");

        Label title = new Label("Monthly Budgets");
        title.getStyleClass().add("title-md");

        monthPicker = new ComboBox<>();
        categoryCombo = new ComboBox<>();
        amountField = new TextField();
        amountField.setPromptText("Budget amount");
        saveBudgetButton = new Button("Save Budget");
        saveBudgetButton.getStyleClass().add("primary-button");
        refreshButton = new Button("Refresh");

        HBox form = new HBox(8,
            new Label("Month"), monthPicker,
            new Label("Category"), categoryCombo,
            new Label("Amount"), amountField,
            saveBudgetButton,
            refreshButton
        );

        formCard.getChildren().addAll(title, form);

        VBox tableCard = new VBox(8);
        tableCard.getStyleClass().add("panel-card");

        Label tableTitle = new Label("Budget Health");
        tableTitle.getStyleClass().add("title-md");

        table = new TableView<>();
        table.setPlaceholder(new Label("No budgets available for selected month."));

        TableColumn<BudgetEvaluation, String> categoryCol = new TableColumn<>("Category");
        categoryCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
            cell.getValue().getBudget().getCategoryName()
        ));

        TableColumn<BudgetEvaluation, String> limitCol = new TableColumn<>("Budget");
        limitCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
            cell.getValue().getBudget().getLimitAmount().toPlainString()
        ));

        TableColumn<BudgetEvaluation, String> spentCol = new TableColumn<>("Spent");
        spentCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
            cell.getValue().getSpentAmount().toPlainString()
        ));

        TableColumn<BudgetEvaluation, String> remainingCol = new TableColumn<>("Remaining");
        remainingCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
            cell.getValue().getRemainingAmount().toPlainString()
        ));

        TableColumn<BudgetEvaluation, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
            cell.getValue().getStatus().name()
        ));

        table.getColumns().addAll(categoryCol, limitCol, spentCol, remainingCol, statusCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        tableCard.getChildren().addAll(tableTitle, table);

        root.getChildren().addAll(formCard, tableCard);
        VBox.setVgrow(tableCard, Priority.ALWAYS);
        VBox.setVgrow(table, Priority.ALWAYS);
    }

    public VBox root() { return root; }
    public ComboBox<YearMonth> monthPicker() { return monthPicker; }
    public ComboBox<Category> categoryCombo() { return categoryCombo; }
    public TextField amountField() { return amountField; }
    public Button saveBudgetButton() { return saveBudgetButton; }
    public Button refreshButton() { return refreshButton; }
    public TableView<BudgetEvaluation> table() { return table; }
}
