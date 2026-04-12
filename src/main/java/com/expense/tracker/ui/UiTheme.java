package com.expense.tracker.ui;

import javafx.scene.Scene;

public final class UiTheme {
    private static final String THEME_CSS = "/styles/app-theme.css";

    private UiTheme() {
    }

    public static void apply(Scene scene) {
        if (scene == null) {
            return;
        }
        String css = UiTheme.class.getResource(THEME_CSS).toExternalForm();
        if (!scene.getStylesheets().contains(css)) {
            scene.getStylesheets().add(css);
        }
    }
}
