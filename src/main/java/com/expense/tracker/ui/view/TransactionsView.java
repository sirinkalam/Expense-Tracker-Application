package com.expense.tracker.ui.view;

import com.expense.tracker.domain.Category;
import com.expense.tracker.domain.Transaction;
import com.expense.tracker.domain.enums.TransactionType;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.time.LocalDate;

public class TransactionsView {
    private final VBox root;

    private final DatePicker dateField;
    private final ComboBox<TransactionType> typeCombo;
    private final ComboBox<Category> categoryCombo;
    private final TextField amountField;
    private final TextField descriptionField;
    private final TextField newCategoryField;

    private final Button addCategoryButton;
    private final Button saveButton;
    private final Button updateButton;
    private final Button deleteButton;
    private final Button clearButton;

    private final DatePicker filterFromDate;
    private final DatePicker filterToDate;
    private final ComboBox<TransactionType> filterType;
    private final ComboBox<Category> filterCategory;
    private final Button applyFilterButton;
    private final Button resetFilterButton;

    private final TableView<Transaction> transactionTable;

    public TransactionsView() {
        root = new VBox(12);
        root.setPadding(new Insets(4));
        root.getStyleClass().add("screen-root");

        VBox formCard = new VBox(10);
        formCard.getStyleClass().add("panel-card");

        Label formTitle = new Label("Add or Edit Transaction");
        formTitle.getStyleClass().add("title-md");

        dateField = new DatePicker();
        typeCombo = new ComboBox<>();
        typeCombo.getItems().addAll(TransactionType.values());

        categoryCombo = new ComboBox<>();
        amountField = new TextField();
        descriptionField = new TextField();
        newCategoryField = new TextField();

        amountField.setPromptText("Amount");
        descriptionField.setPromptText("Description");
        newCategoryField.setPromptText("Add category for selected type");

        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(8);

        form.add(new Label("Date"), 0, 0);
        form.add(dateField, 1, 0);
        form.add(new Label("Type"), 2, 0);
        form.add(typeCombo, 3, 0);

        form.add(new Label("Category"), 0, 1);
        form.add(categoryCombo, 1, 1);
        form.add(new Label("Amount"), 2, 1);
        form.add(amountField, 3, 1);

        form.add(new Label("Description"), 0, 2);
        form.add(descriptionField, 1, 2, 3, 1);

        addCategoryButton = new Button("Add Category");
        saveButton = new Button("Save Transaction");
        saveButton.getStyleClass().add("primary-button");
        updateButton = new Button("Update Selected");
        deleteButton = new Button("Delete Selected");
        deleteButton.getStyleClass().add("danger-button");
        clearButton = new Button("Clear");

        HBox categoryRow = new HBox(8, newCategoryField, addCategoryButton, clearButton);
        HBox.setHgrow(newCategoryField, Priority.ALWAYS);

        HBox actions = new HBox(8, saveButton, updateButton, deleteButton);

        formCard.getChildren().addAll(formTitle, form, categoryRow, actions);

        VBox filtersCard = new VBox(8);
        filtersCard.getStyleClass().add("panel-card");
        Label filterTitle = new Label("Transaction Filters");
        filterTitle.getStyleClass().add("title-md");

        filterFromDate = new DatePicker();
        filterToDate = new DatePicker();
        filterType = new ComboBox<>();
        filterType.getItems().addAll(TransactionType.values());
        filterCategory = new ComboBox<>();

        applyFilterButton = new Button("Apply Filters");
        applyFilterButton.getStyleClass().add("primary-button");
        resetFilterButton = new Button("Reset");

        HBox filters = new HBox(8,
            new Label("From"), filterFromDate,
            new Label("To"), filterToDate,
            new Label("Type"), filterType,
            new Label("Category"), filterCategory,
            applyFilterButton, resetFilterButton
        );

        filtersCard.getChildren().addAll(filterTitle, filters);

        VBox tableCard = new VBox(8);
        tableCard.getStyleClass().add("panel-card");

        Label tableTitle = new Label("Transactions");
        tableTitle.getStyleClass().add("title-md");

        transactionTable = new TableView<>();
        transactionTable.setPlaceholder(new Label("No transactions yet. Add your first record above."));

        TableColumn<Transaction, LocalDate> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("transactionDate"));

        TableColumn<Transaction, TransactionType> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(new PropertyValueFactory<>("type"));

        TableColumn<Transaction, String> categoryCol = new TableColumn<>("Category");
        categoryCol.setCellValueFactory(new PropertyValueFactory<>("categoryName"));

        TableColumn<Transaction, BigDecimal> amountCol = new TableColumn<>("Amount");
        amountCol.setCellValueFactory(new PropertyValueFactory<>("amount"));

        TableColumn<Transaction, String> descriptionCol = new TableColumn<>("Description");
        descriptionCol.setCellValueFactory(new PropertyValueFactory<>("description"));

        transactionTable.getColumns().addAll(dateCol, typeCol, categoryCol, amountCol, descriptionCol);
        transactionTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        tableCard.getChildren().addAll(tableTitle, transactionTable);

        root.getChildren().addAll(formCard, filtersCard, tableCard);
        VBox.setVgrow(tableCard, Priority.ALWAYS);
        VBox.setVgrow(transactionTable, Priority.ALWAYS);
    }

    public VBox root() { return root; }
    public DatePicker dateField() { return dateField; }
    public ComboBox<TransactionType> typeCombo() { return typeCombo; }
    public ComboBox<Category> categoryCombo() { return categoryCombo; }
    public TextField amountField() { return amountField; }
    public TextField descriptionField() { return descriptionField; }
    public TextField newCategoryField() { return newCategoryField; }

    public Button addCategoryButton() { return addCategoryButton; }
    public Button saveButton() { return saveButton; }
    public Button updateButton() { return updateButton; }
    public Button deleteButton() { return deleteButton; }
    public Button clearButton() { return clearButton; }

    public DatePicker filterFromDate() { return filterFromDate; }
    public DatePicker filterToDate() { return filterToDate; }
    public ComboBox<TransactionType> filterType() { return filterType; }
    public ComboBox<Category> filterCategory() { return filterCategory; }
    public Button applyFilterButton() { return applyFilterButton; }
    public Button resetFilterButton() { return resetFilterButton; }
    public TableView<Transaction> transactionTable() { return transactionTable; }
}
