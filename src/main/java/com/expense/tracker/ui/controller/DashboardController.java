package com.expense.tracker.ui.controller;

import com.expense.tracker.domain.MonthlySummary;
import com.expense.tracker.reporting.BudgetVsActualItem;
import com.expense.tracker.reporting.CategoryBreakdownItem;
import com.expense.tracker.service.ReportService;
import com.expense.tracker.ui.UiAlerts;
import com.expense.tracker.ui.view.DashboardView;
import com.expense.tracker.util.CurrencyUtils;

import javafx.collections.FXCollections;
import javafx.scene.Parent;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public class DashboardController {
    private final ReportService reportService;
    private final DashboardView view;

    public DashboardController(ReportService reportService) {
        this.reportService = reportService;
        this.view = new DashboardView();
        populateMonths();
        bindActions();
        refresh();
    }

    public Parent view() {
        return view.root();
    }

    public void refresh() {
        try {
            YearMonth month = selectedMonth();
            MonthlySummary summary = reportService.monthlySummary(month);
            view.incomeLabel().setText(CurrencyUtils.formatInr(summary.getTotalIncome()));
            view.expenseLabel().setText(CurrencyUtils.formatInr(summary.getTotalExpense()));
            view.netLabel().setText(CurrencyUtils.formatInr(summary.getNet()));

            List<CategoryBreakdownItem> breakdown = reportService.categoryBreakdown(month);
            List<PieChart.Data> pieData = new ArrayList<>();
            for (CategoryBreakdownItem item : breakdown) {
                pieData.add(new PieChart.Data(item.getCategoryName(), item.getAmount().doubleValue()));
            }
            if (pieData.isEmpty()) {
                pieData.add(new PieChart.Data("No expense data", 1));
            }
            view.categoryPieChart().setData(FXCollections.observableArrayList(pieData));

            List<BudgetVsActualItem> budgetRows = reportService.budgetVsActual(month);
            XYChart.Series<String, Number> budgetSeries = new XYChart.Series<>();
            budgetSeries.setName("Budget");
            XYChart.Series<String, Number> actualSeries = new XYChart.Series<>();
            actualSeries.setName("Actual");

            for (BudgetVsActualItem row : budgetRows) {
                budgetSeries.getData().add(new XYChart.Data<>(row.getCategoryName(), row.getBudgetAmount()));
                actualSeries.getData().add(new XYChart.Data<>(row.getCategoryName(), row.getActualAmount()));
            }

            if (budgetRows.isEmpty()) {
                budgetSeries.getData().add(new XYChart.Data<>("No budgets", BigDecimal.ZERO));
                actualSeries.getData().add(new XYChart.Data<>("No budgets", BigDecimal.ZERO));
            }

            BarChart<String, Number> chart = view.budgetBarChart();
            chart.getData().setAll(budgetSeries, actualSeries);
        } catch (Exception ex) {
            UiAlerts.error("Dashboard Error", ex.getMessage());
        }
    }

    private void bindActions() {
        view.monthPicker().setOnAction(event -> refresh());
    }

    private void populateMonths() {
        YearMonth current = YearMonth.now();
        for (int i = 0; i < 12; i++) {
            view.monthPicker().getItems().add(current.minusMonths(i));
        }
        view.monthPicker().setValue(current);
    }

    private YearMonth selectedMonth() {
        YearMonth month = view.monthPicker().getValue();
        return month == null ? YearMonth.now() : month;
    }
}
