package com.expense.tracker.ui.controller;

import com.expense.tracker.config.ApplicationContext;
import com.expense.tracker.ui.UiAlerts;
import com.expense.tracker.ui.UiTheme;
import com.expense.tracker.ui.view.MainLayoutView;

import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainController {
    private final Stage stage;
    private final ApplicationContext context;

    private LoginController loginController;
    private MainLayoutView mainLayoutView;
    private DashboardController dashboardController;
    private TransactionsController transactionsController;
    private BudgetsController budgetsController;
    private ReportsController reportsController;
    private SettingsController settingsController;

    public MainController(Stage stage, ApplicationContext context) {
        this.stage = stage;
        this.context = context;
    }

    public void showLogin() {
        loginController = new LoginController(context.authService(), this::showMain);
        Scene scene = new Scene(loginController.view(), 1020, 720);
        UiTheme.apply(scene);
        stage.setScene(scene);
        stage.setTitle("Expense Tracker - Login");
        stage.setMinWidth(960);
        stage.setMinHeight(680);
        stage.show();
    }

    public void showMain() {
        if (!context.authService().isAuthenticated()) {
            UiAlerts.error("Session Error", "Please login to continue.");
            showLogin();
            return;
        }

        dashboardController = new DashboardController(context.reportService());
        transactionsController = new TransactionsController(context.transactionService());
        budgetsController = new BudgetsController(context.budgetService(), context.transactionService());
        reportsController = new ReportsController(context.reportService(), context.transactionService());
        settingsController = new SettingsController(context.sessionManager());

        mainLayoutView = new MainLayoutView();
        mainLayoutView.userLabel().setText("User: " + context.sessionManager().currentUser().getUsername());

        mainLayoutView.dashboardTab().setContent(dashboardController.view());
        mainLayoutView.transactionsTab().setContent(transactionsController.view());
        mainLayoutView.budgetsTab().setContent(budgetsController.view());
        mainLayoutView.reportsTab().setContent(reportsController.view());
        mainLayoutView.settingsTab().setContent(settingsController.view());

        mainLayoutView.tabPane().getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            if (newTab == mainLayoutView.dashboardTab()) {
                dashboardController.refresh();
            } else if (newTab == mainLayoutView.transactionsTab()) {
                transactionsController.refresh();
            } else if (newTab == mainLayoutView.budgetsTab()) {
                budgetsController.refresh();
            } else if (newTab == mainLayoutView.reportsTab()) {
                reportsController.refresh();
            } else if (newTab == mainLayoutView.settingsTab()) {
                settingsController.refresh();
            }
        });

        mainLayoutView.logoutButton().setOnAction(event -> {
            context.authService().logout();
            showLogin();
        });

        Scene scene = new Scene(mainLayoutView.root(), 1280, 780);
        UiTheme.apply(scene);
        stage.setScene(scene);
        stage.setTitle("Expense Tracker");
        stage.show();
    }
}
