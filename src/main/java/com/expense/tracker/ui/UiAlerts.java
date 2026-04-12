package com.expense.tracker.ui;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;

public final class UiAlerts {
    private UiAlerts() {
    }

    public static void info(String title, String message) {
        show(Alert.AlertType.INFORMATION, title, message);
    }

    public static void error(String title, String message) {
        show(Alert.AlertType.ERROR, title, message);
    }

    private static void show(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(title);

        DialogPane pane = alert.getDialogPane();
        pane.getStyleClass().add("panel-card");
        pane.setPrefWidth(420);

        try {
            String css = UiTheme.class.getResource("/styles/app-theme.css").toExternalForm();
            pane.getStylesheets().add(css);
        } catch (Exception ignored) {
            // Fallback silently if stylesheet is unavailable.
        }

        alert.showAndWait();
    }
}
