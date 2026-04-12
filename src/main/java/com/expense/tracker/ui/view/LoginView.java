package com.expense.tracker.ui.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class LoginView {
    private final HBox root;
    private final TextField usernameField;
    private final PasswordField passwordField;
    private final Button loginButton;
    private final Button registerButton;
    private final Label statusLabel;

    public LoginView() {
        root = new HBox(24);
        root.setPadding(new Insets(28));
        root.setAlignment(Pos.CENTER);
        root.getStyleClass().add("login-root");

        VBox heroPane = new VBox(10);
        heroPane.setPrefWidth(420);
        heroPane.setPadding(new Insets(20));
        heroPane.getStyleClass().add("panel-card");

        Label appName = new Label("Expense Tracker");
        appName.getStyleClass().add("title-xl");

        Label subtitle = new Label("Track spending, plan budgets, and review reports from one clean desktop workspace.");
        subtitle.getStyleClass().add("subtle-text");
        subtitle.setWrapText(true);

        Label feature1 = new Label("- Fast income/expense entries");
        feature1.getStyleClass().add("subtle-text");
        Label feature2 = new Label("- Monthly budget health indicators");
        feature2.getStyleClass().add("subtle-text");
        Label feature3 = new Label("- Chart dashboards + CSV export");
        feature3.getStyleClass().add("subtle-text");

        heroPane.getChildren().addAll(appName, subtitle, feature1, feature2, feature3);

        VBox loginCard = new VBox(14);
        loginCard.setPadding(new Insets(26));
        loginCard.setMaxWidth(360);
        loginCard.setAlignment(Pos.CENTER_LEFT);
        loginCard.getStyleClass().add("login-card");

        Label heading = new Label("Welcome back");
        heading.getStyleClass().add("title-lg");

        Label hint = new Label("Login to continue, or register if this is your first time.");
        hint.getStyleClass().add("subtle-text");
        hint.setWrapText(true);

        usernameField = new TextField();
        usernameField.setPromptText("Username");

        passwordField = new PasswordField();
        passwordField.setPromptText("Password");

        loginButton = new Button("Login");
        loginButton.getStyleClass().add("primary-button");
        loginButton.setMaxWidth(Double.MAX_VALUE);

        registerButton = new Button("Register New Profile");
        registerButton.setMaxWidth(Double.MAX_VALUE);

        statusLabel = new Label("Use Register for first-time setup.");
        statusLabel.getStyleClass().add("status-info");
        statusLabel.setWrapText(true);

        loginCard.getChildren().addAll(heading, hint, usernameField, passwordField, loginButton, registerButton, statusLabel);

        HBox.setHgrow(heroPane, Priority.ALWAYS);
        HBox.setHgrow(loginCard, Priority.NEVER);
        root.getChildren().addAll(heroPane, loginCard);
    }

    public HBox root() {
        return root;
    }

    public TextField usernameField() {
        return usernameField;
    }

    public PasswordField passwordField() {
        return passwordField;
    }

    public Button loginButton() {
        return loginButton;
    }

    public Button registerButton() {
        return registerButton;
    }

    public Label statusLabel() {
        return statusLabel;
    }
}
