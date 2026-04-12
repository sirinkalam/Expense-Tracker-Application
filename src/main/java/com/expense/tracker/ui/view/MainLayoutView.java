package com.expense.tracker.ui.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;

public class MainLayoutView {
    private final BorderPane root;
    private final TabPane tabPane;
    private final Button logoutButton;
    private final Label userLabel;

    private final Tab dashboardTab;
    private final Tab transactionsTab;
    private final Tab budgetsTab;
    private final Tab reportsTab;
    private final Tab settingsTab;

    public MainLayoutView() {
        root = new BorderPane();
        root.getStyleClass().add("screen-root");

        Label title = new Label("Expense Tracker");
        title.getStyleClass().add("title-lg");

        userLabel = new Label();
        userLabel.getStyleClass().add("info-chip");

        logoutButton = new Button("Logout");
        logoutButton.getStyleClass().add("danger-button");

        Region spacer = new Region();
        HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);

        HBox topBar = new HBox(12, title, spacer, userLabel, logoutButton);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(12, 14, 10, 14));
        topBar.getStyleClass().add("panel-card");
        root.setTop(topBar);

        tabPane = new TabPane();
        tabPane.setTabMinWidth(130);
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        BorderPane.setMargin(tabPane, new Insets(12));

        dashboardTab = new Tab("Dashboard");
        transactionsTab = new Tab("Transactions");
        budgetsTab = new Tab("Budgets");
        reportsTab = new Tab("Reports");
        settingsTab = new Tab("Settings");

        dashboardTab.setClosable(false);
        transactionsTab.setClosable(false);
        budgetsTab.setClosable(false);
        reportsTab.setClosable(false);
        settingsTab.setClosable(false);

        tabPane.getTabs().addAll(dashboardTab, transactionsTab, budgetsTab, reportsTab, settingsTab);
        root.setCenter(tabPane);
    }

    public BorderPane root() {
        return root;
    }

    public Button logoutButton() {
        return logoutButton;
    }

    public Label userLabel() {
        return userLabel;
    }

    public TabPane tabPane() {
        return tabPane;
    }

    public Tab dashboardTab() {
        return dashboardTab;
    }

    public Tab transactionsTab() {
        return transactionsTab;
    }

    public Tab budgetsTab() {
        return budgetsTab;
    }

    public Tab reportsTab() {
        return reportsTab;
    }

    public Tab settingsTab() {
        return settingsTab;
    }
}
