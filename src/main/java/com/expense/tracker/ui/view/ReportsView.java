package com.expense.tracker.ui.view;

import com.expense.tracker.domain.Category;
import com.expense.tracker.domain.enums.TransactionType;
import com.expense.tracker.reporting.ReportTransactionRow;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ReportsView {
    private final VBox root;
    private final DatePicker fromDate;
    private final DatePicker toDate;
    private final ComboBox<TransactionType> typeFilter;
    private final ComboBox<Category> categoryFilter;
    private final Button loadButton;
    private final Button resetButton;
    private final Button exportButton;
    private final Label statusLabel;
    private final TableView<ReportTransactionRow> table;

    public ReportsView() {
        root = new VBox(12);
        root.setPadding(new Insets(4));
        root.getStyleClass().add("screen-root");

        VBox filterCard = new VBox(8);
        filterCard.getStyleClass().add("panel-card");

        Label title = new Label("Reports & Export");
        title.getStyleClass().add("title-md");

        fromDate = new DatePicker();
        toDate = new DatePicker();
        typeFilter = new ComboBox<>();
        typeFilter.getItems().addAll(TransactionType.values());
        categoryFilter = new ComboBox<>();

        loadButton = new Button("Load Report");
        loadButton.getStyleClass().add("primary-button");
        resetButton = new Button("Reset");
        exportButton = new Button("Export CSV");

        HBox filters = new HBox(8,
            new Label("From"), fromDate,
            new Label("To"), toDate,
            new Label("Type"), typeFilter,
            new Label("Category"), categoryFilter,
            loadButton,
            resetButton,
            exportButton
        );

        statusLabel = new Label("Load report data to begin.");
        statusLabel.getStyleClass().add("subtle-text");

        filterCard.getChildren().addAll(title, filters, statusLabel);

        VBox tableCard = new VBox(8);
        tableCard.getStyleClass().add("panel-card");

        Label tableTitle = new Label("Filtered Report Data");
        tableTitle.getStyleClass().add("title-md");

        table = new TableView<>();
        table.setPlaceholder(new Label("No report rows loaded."));

        TableColumn<ReportTransactionRow, LocalDate> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));

        TableColumn<ReportTransactionRow, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(new PropertyValueFactory<>("type"));

        TableColumn<ReportTransactionRow, String> categoryCol = new TableColumn<>("Category");
        categoryCol.setCellValueFactory(new PropertyValueFactory<>("category"));

        TableColumn<ReportTransactionRow, BigDecimal> amountCol = new TableColumn<>("Amount");
        amountCol.setCellValueFactory(new PropertyValueFactory<>("amount"));

        TableColumn<ReportTransactionRow, String> descriptionCol = new TableColumn<>("Description");
        descriptionCol.setCellValueFactory(new PropertyValueFactory<>("description"));

        table.getColumns().addAll(dateCol, typeCol, categoryCol, amountCol, descriptionCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        tableCard.getChildren().addAll(tableTitle, table);

        root.getChildren().addAll(filterCard, tableCard);
        VBox.setVgrow(tableCard, Priority.ALWAYS);
        VBox.setVgrow(table, Priority.ALWAYS);
    }

    public VBox root() { return root; }
    public DatePicker fromDate() { return fromDate; }
    public DatePicker toDate() { return toDate; }
    public ComboBox<TransactionType> typeFilter() { return typeFilter; }
    public ComboBox<Category> categoryFilter() { return categoryFilter; }
    public Button loadButton() { return loadButton; }
    public Button resetButton() { return resetButton; }
    public Button exportButton() { return exportButton; }
    public Label statusLabel() { return statusLabel; }
    public TableView<ReportTransactionRow> table() { return table; }
}
