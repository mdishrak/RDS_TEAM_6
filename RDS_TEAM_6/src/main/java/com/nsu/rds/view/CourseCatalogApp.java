package com.nsu.rds.view;

/**
 * CourseCatalogApp
 *
 * Functionalities:
 * 1. Launches the Course Catalog desktop application.
 * 2. Creates the main JavaFX application window.
 * 3. Displays the application title and welcome message.
 * 4. Provides the initial dashboard layout.
 */

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class CourseCatalogApp extends Application {

    @Override
    public void start(Stage stage) {

        // Application heading
        Label heading = new Label("NSU Course Catalog System");

        // Welcome message
        Label welcome = new Label(
                "Welcome to the Course Catalog & Prerequisite Management System!"
        );

        // Main layout
        VBox root = new VBox(20);
        root.getChildren().addAll(heading, welcome);

        // Create scene
        Scene scene = new Scene(root, 800, 500);

        // Configure window
        stage.setTitle("NSU Course Catalog");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}