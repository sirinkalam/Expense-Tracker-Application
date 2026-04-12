package com.expense.tracker.ui;

import com.expense.tracker.config.ApplicationContext;
import com.expense.tracker.ui.controller.MainController;

import javafx.application.Application;
import javafx.stage.Stage;

public class MainApp extends Application {
    @Override
    public void start(Stage primaryStage) {
        ApplicationContext context = new ApplicationContext();
        MainController controller = new MainController(primaryStage, context);
        controller.showLogin();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
