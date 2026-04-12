package com.expense.tracker.ui.view;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class SettingsView {
    private final VBox root;
    private final Label usernameValue;
    private final Label currencyValue;
    private final Label timezoneValue;

    public SettingsView() {
        root = new VBox(12);
        root.setPadding(new Insets(4));
        root.getStyleClass().add("screen-root");

        VBox profileCard = new VBox(8);
        profileCard.getStyleClass().add("panel-card");

        Label title = new Label("Settings");
        title.getStyleClass().add("title-md");

        Label activeUser = new Label("Active User");
        activeUser.getStyleClass().add("metric-label");
        usernameValue = new Label();
        usernameValue.getStyleClass().add("metric-value");

        Label currencyTitle = new Label("Default Currency");
        currencyTitle.getStyleClass().add("metric-label");
        currencyValue = new Label();
        currencyValue.getStyleClass().add("metric-value");

        Label timezoneTitle = new Label("Default Timezone");
        timezoneTitle.getStyleClass().add("metric-label");
        timezoneValue = new Label();
        timezoneValue.getStyleClass().add("metric-value");

        profileCard.getChildren().addAll(title, activeUser, usernameValue, currencyTitle, currencyValue, timezoneTitle, timezoneValue);

        VBox securityCard = new VBox(8);
        securityCard.getStyleClass().add("panel-card");
        Label securityTitle = new Label("Security Overview");
        securityTitle.getStyleClass().add("title-md");

        Label security1 = new Label("Password storage: PBKDF2 with per-user salted hash.");
        security1.getStyleClass().add("subtle-text");
        Label security2 = new Label("Access control: all functional tabs require an authenticated session.");
        security2.getStyleClass().add("subtle-text");
        Label security3 = new Label("Persistence: local SQLite with table constraints and foreign-key checks.");
        security3.getStyleClass().add("subtle-text");

        securityCard.getChildren().addAll(securityTitle, security1, security2, security3);

        root.getChildren().addAll(profileCard, securityCard);
    }

    public VBox root() {
        return root;
    }

    public Label usernameValue() {
        return usernameValue;
    }

    public Label currencyValue() {
        return currencyValue;
    }

    public Label timezoneValue() {
        return timezoneValue;
    }
}
