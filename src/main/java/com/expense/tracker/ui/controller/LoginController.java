package com.expense.tracker.ui.controller;

import com.expense.tracker.service.AuthService;
import com.expense.tracker.ui.view.LoginView;

import javafx.scene.Parent;

public class LoginController {
    private final LoginView view;

    public LoginController(AuthService authService, Runnable onSuccess) {
        this.view = new LoginView();

        view.loginButton().setOnAction(event -> handle(() -> authService.login(
            view.usernameField().getText(),
            view.passwordField().getText()), onSuccess));

        view.registerButton().setOnAction(event -> handle(() -> authService.register(
            view.usernameField().getText(),
            view.passwordField().getText()), onSuccess));
    }

    public Parent view() {
        return view.root();
    }

    private void handle(Runnable operation, Runnable onSuccess) {
        try {
            operation.run();
            view.statusLabel().getStyleClass().setAll("status-success");
            view.statusLabel().setText("Authentication successful. Loading dashboard...");
            onSuccess.run();
        } catch (Exception ex) {
            view.statusLabel().getStyleClass().setAll("status-error");
            view.statusLabel().setText(ex.getMessage());
        }
    }
}
