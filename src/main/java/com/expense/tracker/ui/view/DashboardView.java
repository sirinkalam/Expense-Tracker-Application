package com.expense.tracker.ui.view;

import javafx.geometry.Insets;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.YearMonth;

public class DashboardView {
    private final VBox root;
    private final ComboBox<YearMonth> monthPicker;
    private final Label incomeLabel;
    private final Label expenseLabel;
    private final Label netLabel;
    private final PieChart categoryPieChart;
    private final BarChart<String, Number> budgetBarChart;

    public DashboardView() {
        root = new VBox(12);
        root.setPadding(new Insets(4));
        root.getStyleClass().add("screen-root");

        VBox filterCard = new VBox(8);
        filterCard.getStyleClass().add("panel-card");

        Label pageTitle = new Label("Dashboard Insights");
        pageTitle.getStyleClass().add("title-md");

        monthPicker = new ComboBox<>();
        monthPicker.setPromptText("Select month");
        HBox filters = new HBox(8, new Label("Month"), monthPicker);

        filterCard.getChildren().addAll(pageTitle, filters);

        HBox summaryCards = new HBox(10);

        VBox incomeCard = metricCard("Total Income");
        incomeLabel = (Label) incomeCard.getChildren().get(1);

        VBox expenseCard = metricCard("Total Expense");
        expenseLabel = (Label) expenseCard.getChildren().get(1);

        VBox netCard = metricCard("Net Balance");
        netLabel = (Label) netCard.getChildren().get(1);

        summaryCards.getChildren().addAll(incomeCard, expenseCard, netCard);

        categoryPieChart = new PieChart();
        categoryPieChart.setTitle("Expense Breakdown by Category");

        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Amount");
        budgetBarChart = new BarChart<>(xAxis, yAxis);
        budgetBarChart.setTitle("Budget vs Actual (Expenses)");
        budgetBarChart.setLegendVisible(true);
        budgetBarChart.setCategoryGap(12);

        HBox charts = new HBox(12, categoryPieChart, budgetBarChart);
        HBox.setHgrow(categoryPieChart, Priority.ALWAYS);
        HBox.setHgrow(budgetBarChart, Priority.ALWAYS);
        categoryPieChart.setMinWidth(420);
        budgetBarChart.setMinWidth(420);

        root.getChildren().addAll(filterCard, summaryCards, charts);
    }

    private VBox metricCard(String title) {
        VBox card = new VBox(4);
        card.getStyleClass().add("metric-card");

        Label label = new Label(title);
        label.getStyleClass().add("metric-label");

        Label value = new Label("INR 0.00");
        value.getStyleClass().add("metric-value");

        card.getChildren().addAll(label, value);
        return card;
    }

    public VBox root() {
        return root;
    }

    public ComboBox<YearMonth> monthPicker() {
        return monthPicker;
    }

    public Label incomeLabel() {
        return incomeLabel;
    }

    public Label expenseLabel() {
        return expenseLabel;
    }

    public Label netLabel() {
        return netLabel;
    }

    public PieChart categoryPieChart() {
        return categoryPieChart;
    }

    public BarChart<String, Number> budgetBarChart() {
        return budgetBarChart;
    }
}
