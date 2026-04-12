package com.expense.tracker.ui.controller;

import com.expense.tracker.config.AppConfig;
import com.expense.tracker.security.SessionManager;
import com.expense.tracker.ui.view.SettingsView;

import javafx.scene.Parent;

public class SettingsController {
    private final SessionManager sessionManager;
    private final SettingsView view;

    public SettingsController(SessionManager sessionManager) {
        this.sessionManager = sessionManager;
        this.view = new SettingsView();
        refresh();
    }

    public Parent view() {
        return view.root();
    }

    public void refresh() {
        String username = sessionManager.currentUser() == null ? "-" : sessionManager.currentUser().getUsername();
        view.usernameValue().setText(username);
        view.currencyValue().setText(AppConfig.DEFAULT_CURRENCY);
        view.timezoneValue().setText(AppConfig.DEFAULT_TIMEZONE);
    }
}
