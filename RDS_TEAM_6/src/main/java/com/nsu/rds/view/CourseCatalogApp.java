
package com.nsu.rds.view;

import com.nsu.rds.model.Course;
import com.nsu.rds.service.CourseService;

import javafx.application.Application;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.sql.SQLException;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class CourseCatalogApp extends Application {

    private final CourseService courseService = new CourseService();

    @Override
    public void start(Stage stage) {

        Label heading = new Label("NSU RDS");
        heading.getStyleClass().add("app-title");

        Label subtitle = new Label(
                "Course Catalog & Prerequisite Management");

        subtitle.getStyleClass().add("app-subtitle");

        TableView<Course> table = new TableView<>();

        // Course code column
        TableColumn<Course, String> code = new TableColumn<>("Course Code");
        code.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getCourseCode()));

        // Course title column
        TableColumn<Course, String> title = new TableColumn<>("Course Title");
        title.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getTitle()));

        // Credits column
        TableColumn<Course, BigDecimal> credits = new TableColumn<>("Credits");
        credits.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getCredits()));

        // Department column
        TableColumn<Course, String> department = new TableColumn<>("Department");
        department.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getDepartmentCode()));

        // Status column
        TableColumn<Course, String> status = new TableColumn<>("Status");
        status.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getStatus()));

        status.setCellFactory(column -> new TableCell<Course, String>() {

            @Override
            protected void updateItem(String item, boolean empty) {

                super.updateItem(item, empty);

                getStyleClass().removeAll(
                        "status-active", "status-inactive");

                if (empty || item == null) {

                    setText(null);

                } else {

                    setText(item);

                    if ("ACTIVE".equals(item)) {
                        getStyleClass().add("status-active");
                    } else {
                        getStyleClass().add("status-inactive");
                    }
                }
            }
        });

        table.getColumns().addAll(code, title, credits, department, status);

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        Label result = new Label();

        // Retrieve courses from PostgreSQL
        try {
            table.setItems(FXCollections.observableArrayList(
                    courseService.getAllCourses()));

            result.setText("Total courses: " + table.getItems().size());

        } catch (SQLException e) {
            result.setText("Failed to load courses: " + e.getMessage());
        }

        // Search by course code only
        TextField search = new TextField();
        search.setPromptText("Enter course code");
        search.setPrefWidth(250);

        Button searchButton = new Button("Search");
        Button resetButton = new Button("Reset");

        Runnable applySearch = () -> {
            try {
                String keyword = search.getText().trim()
                        .toUpperCase(java.util.Locale.ROOT);

                table.setItems(FXCollections.observableArrayList(
                        courseService.getAllCourses()
                                .stream()
                                .filter(course -> course.getCourseCode()
                                        .toUpperCase(java.util.Locale.ROOT)
                                        .contains(keyword))
                                .toList()));

                result.setText("Total courses: " + table.getItems().size());

            } catch (SQLException e) {
                result.setText("Search failed: " + e.getMessage());
            }
        };

        searchButton.setOnAction(e -> applySearch.run());
        search.setOnAction(e -> applySearch.run());

        resetButton.setOnAction(e -> {
            search.clear();
            applySearch.run();
        });

        HBox searchBar = new HBox(10,
                search, searchButton, resetButton);

        // Course management controls
        Button addButton = new Button("Add Course");

        addButton.setOnAction(e -> {

            CourseForm.showAddForm().ifPresent(course -> {

                try {
                    if (courseService.addCourse(course)) {

                        search.clear();
                        applySearch.run();

                        new Alert(
                                Alert.AlertType.INFORMATION,
                                "Course added successfully!").showAndWait();

                    } else {
                        new Alert(
                                Alert.AlertType.ERROR,
                                "Course could not be added.").showAndWait();
                    }

                } catch (SQLException | IllegalArgumentException ex) {

                    new Alert(
                            Alert.AlertType.ERROR,
                            ex.getMessage()).showAndWait();
                }
            });
        });

        Button editButton = new Button("Edit Course");

        // Disable editing when no course is selected
        editButton.disableProperty().bind(
                table.getSelectionModel()
                        .selectedItemProperty().isNull());

        editButton.setOnAction(e -> {

            Course selected = table.getSelectionModel()
                    .getSelectedItem();

            if (selected == null) {
                return;
            }

            CourseForm.showEditForm(selected).ifPresent(course -> {

                try {
                    if (courseService.updateCourse(course)) {

                        applySearch.run();

                        new Alert(
                                Alert.AlertType.INFORMATION,
                                "Course updated successfully!").showAndWait();

                    } else {
                        new Alert(
                                Alert.AlertType.ERROR,
                                "Course could not be updated.").showAndWait();
                    }

                } catch (SQLException | IllegalArgumentException ex) {

                    new Alert(
                            Alert.AlertType.ERROR,
                            ex.getMessage()).showAndWait();
                }
            });
        });

        Button deleteButton = new Button("Delete Course");

        // Disable deletion when no course is selected
        deleteButton.disableProperty().bind(
                table.getSelectionModel()
                        .selectedItemProperty().isNull());

        deleteButton.setOnAction(e -> {

            Course selected = table.getSelectionModel()
                    .getSelectedItem();

            if (selected == null) {
                return;
            }

            // Confirm before deleting
            Alert confirmation = new Alert(
                    Alert.AlertType.CONFIRMATION);

            confirmation.setTitle("Delete Course");
            confirmation.setHeaderText(
                    "Delete " + selected.getCourseCode() + "?");

            confirmation.setContentText(
                    "This will permanently delete the course and "
                            + "all associated prerequisite and corequisite "
                            + "relationships. This action cannot be undone.");

            confirmation.showAndWait().ifPresent(response -> {

                if (response == ButtonType.OK) {

                    try {
                        if (courseService.deleteCourse(
                                selected.getCourseCode())) {

                            applySearch.run();

                            new Alert(
                                    Alert.AlertType.INFORMATION,
                                    "Course deleted successfully!").showAndWait();

                        } else {
                            new Alert(
                                    Alert.AlertType.ERROR,
                                    "Course could not be deleted.").showAndWait();
                        }

                    } catch (SQLException | IllegalArgumentException ex) {

                        new Alert(
                                Alert.AlertType.ERROR,
                                ex.getMessage()).showAndWait();
                    }
                }
            });
        });

        HBox managementBar = new HBox(10,
                addButton, editButton, deleteButton);

        // Embedded requisite management panel
        RequisiteManagementView requisiteView = new RequisiteManagementView();

        // Automatically load requisites when a course is selected
        table.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldCourse, newCourse) -> {
                    requisiteView.setCourse(newCourse);
                });

        // Apply button styles
        searchButton.getStyleClass().add("primary-button");
        addButton.getStyleClass().add("primary-button");
        deleteButton.getStyleClass().add("danger-button");

        result.getStyleClass().add("result-label");

        // Application header
        ImageView logo = new ImageView(
                new Image(getClass()
                        .getResourceAsStream("/nsu-logo.png")));

        logo.setFitHeight(75);
        logo.setPreserveRatio(true);
        logo.setSmooth(true);

        VBox headerText = new VBox(5, heading, subtitle);

        HBox header = new HBox(16, logo, headerText);
        header.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        header.getStyleClass().add("app-header");

        // Course catalog heading
        Label catalogHeading = new Label("Course Catalog");
        catalogHeading.getStyleClass().add("section-title");

        searchBar.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        search.setPrefWidth(320);
        search.setMaxWidth(320);

        // Main content area
        VBox content = new VBox(12,
                catalogHeading,
                searchBar,
                managementBar,
                table,
                result,
                requisiteView);

        content.getStyleClass().add("content-area");

        VBox.setVgrow(table, Priority.ALWAYS);

        // Main application layout
        VBox root = new VBox(header, content);

        VBox.setVgrow(content, Priority.ALWAYS);

        Scene scene = new Scene(root, 1100, 800);

        // Load CSS stylesheet
        scene.getStylesheets().add(
                getClass().getResource("/styles.css")
                        .toExternalForm());

        stage.setTitle("NSU RDS - Course Catalog");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
