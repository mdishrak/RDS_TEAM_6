
package com.nsu.rds.view;

import com.nsu.rds.model.Course;
import com.nsu.rds.model.CourseRequisite;
import com.nsu.rds.service.CourseService;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.sql.SQLException;

public class RequisiteManagementView extends VBox {

    private final CourseService courseService = new CourseService();

    private final TableView<CourseRequisite> table = new TableView<>();

    private final Label heading = new Label("Course Requirements");

    private final Label result = new Label("Select a course to view its requirements.");

    private Course currentCourse;

    private final Button addButton = new Button("Add Requisite");

    private final Button editGradeButton = new Button("Edit Grade");

    private final Button removeButton = new Button("Remove Requisite");

    public RequisiteManagementView() {

        setSpacing(10);

        getStyleClass().add("requisite-panel");

        heading.getStyleClass().add("section-title");
        result.getStyleClass().add("result-label");

        // Requisite course code
        TableColumn<CourseRequisite, String> code = new TableColumn<>("Course Code");

        code.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(
                data.getValue().getRequisiteCode()));

        // Requisite type
        TableColumn<CourseRequisite, String> type = new TableColumn<>("Requisite Type");

        type.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(
                data.getValue().getRequisiteType()));

        // Minimum required grade
        TableColumn<CourseRequisite, String> grade = new TableColumn<>("Minimum Grade");

        grade.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(
                data.getValue().getMinGrade()));

        table.getColumns().addAll(code, type, grade);

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        table.setPlaceholder(
                new Label("Select a course first."));

        table.setPrefHeight(180);
        table.setMinHeight(140);

        addButton.setDisable(true);

        addButton.setOnAction(e -> showAddRequisite());

        editGradeButton.disableProperty().bind(
                table.getSelectionModel()
                        .selectedItemProperty().isNull());

        editGradeButton.setOnAction(e -> showEditGrade());

        removeButton.disableProperty().bind(
                table.getSelectionModel()
                        .selectedItemProperty().isNull());

        removeButton.setOnAction(e -> removeRequisite());

        addButton.getStyleClass().add("primary-button");
        removeButton.getStyleClass().add("danger-button");

        HBox managementBar = new HBox(10,
                addButton, editGradeButton, removeButton);

        getChildren().addAll(
                heading, managementBar, table, result);

        VBox.setVgrow(table, Priority.ALWAYS);
    }

    public void setCourse(Course course) {

        currentCourse = course;

        addButton.setDisable(true);

        table.getItems().clear();

        if (course == null) {

            heading.setText("Course Requirements");

            result.setText(
                    "Select a course to view its requirements.");

            table.setPlaceholder(
                    new Label("Select a course first."));

            return;
        }

        heading.setText(
                course.getCourseCode() + " - Course Requirements");

        try {

            table.setItems(FXCollections.observableArrayList(
                    courseService.getRequisites(
                            course.getCourseCode())));

            table.setPlaceholder(
                    new Label("No requisites assigned."));

            result.setText(
                    "Total requisites: " + table.getItems().size());
            addButton.setDisable(false);

        } catch (SQLException e) {

            result.setText(
                    "Failed to load requisites: " + e.getMessage());

            table.setPlaceholder(
                    new Label("Unable to load requisites."));
        }
    }

    private void removeRequisite() {

        CourseRequisite selected = table.getSelectionModel()
                .getSelectedItem();

        Course course = currentCourse;

        if (selected == null || course == null) {
            return;
        }

        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION);

        confirmation.setTitle("Remove Requisite");

        confirmation.setHeaderText(
                "Remove " + selected.getRequisiteCode()
                        + " from " + course.getCourseCode() + "?");

        confirmation.setContentText(
                "This will remove the requisite relationship "
                        + "without deleting either course.");

        confirmation.showAndWait().ifPresent(response -> {

            if (response != ButtonType.OK) {
                return;
            }

            try {

                if (courseService.deleteRequisite(
                        selected.getRequisiteId())) {

                    setCourse(course);

                    new Alert(
                            Alert.AlertType.INFORMATION,
                            "Requisite removed successfully!").showAndWait();

                } else {

                    new Alert(
                            Alert.AlertType.ERROR,
                            "Requisite could not be removed.").showAndWait();
                }

            } catch (SQLException | IllegalArgumentException e) {

                new Alert(
                        Alert.AlertType.ERROR,
                        e.getMessage()).showAndWait();
            }
        });
    }

    private void showEditGrade() {

        CourseRequisite selected = table.getSelectionModel()
                .getSelectedItem();

        Course course = currentCourse;

        if (selected == null || course == null) {
            return;
        }

        ChoiceDialog<String> dialog = new ChoiceDialog<>(
                selected.getMinGrade(),
                "A", "A-", "B+", "B", "B-",
                "C+", "C", "C-", "D+", "D");

        dialog.setTitle("Edit Minimum Grade");

        dialog.setHeaderText(
                course.getCourseCode() + " requires "
                        + selected.getRequisiteCode());

        dialog.setContentText("Minimum required grade:");

        dialog.showAndWait().ifPresent(newGrade -> {

            if (newGrade.equals(selected.getMinGrade())) {
                return;
            }

            try {

                if (courseService.updateMinimumGrade(
                        selected.getRequisiteId(), newGrade)) {

                    setCourse(course);

                    new Alert(
                            Alert.AlertType.INFORMATION,
                            "Minimum grade updated successfully!").showAndWait();

                } else {

                    new Alert(
                            Alert.AlertType.ERROR,
                            "Minimum grade could not be updated.").showAndWait();
                }

            } catch (SQLException | IllegalArgumentException e) {

                new Alert(
                        Alert.AlertType.ERROR,
                        e.getMessage()).showAndWait();
            }
        });
    }

    private void showAddRequisite() {

        Course course = currentCourse;

        if (course == null) {
            return;
        }

        try {

            Dialog<CourseRequisite> dialog = new Dialog<>();

            dialog.setTitle("Add Requisite");

            dialog.setHeaderText(
                    "Add requirement for " + course.getCourseCode());

            ButtonType saveButton = new ButtonType(
                    "Save", ButtonBar.ButtonData.OK_DONE);

            dialog.getDialogPane().getButtonTypes()
                    .addAll(saveButton, ButtonType.CANCEL);

            // Select requisite course
            ComboBox<String> requisiteCode = new ComboBox<>();

            courseService.getAllCourses().stream()
                    .map(Course::getCourseCode)
                    .filter(code -> !code.equals(course.getCourseCode()))
                    .sorted()
                    .forEach(requisiteCode.getItems()::add);

            requisiteCode.setPromptText("Select course");

            // Select requisite type
            ComboBox<String> type = new ComboBox<>();

            type.getItems().addAll(
                    "PREREQUISITE", "COREQUISITE");

            type.setValue("PREREQUISITE");

            // Select minimum required grade
            ComboBox<String> grade = new ComboBox<>();

            grade.getItems().addAll(
                    "A", "A-", "B+", "B", "B-",
                    "C+", "C", "C-", "D+", "D");

            grade.setValue("C");

            GridPane grid = new GridPane();

            grid.setHgap(12);
            grid.setVgap(12);

            grid.setPadding(new javafx.geometry.Insets(20));

            grid.addRow(0,
                    new Label("Course:"),
                    new Label(course.getCourseCode()));

            grid.addRow(1,
                    new Label("Required Course:"),
                    requisiteCode);

            grid.addRow(2,
                    new Label("Requisite Type:"),
                    type);

            grid.addRow(3,
                    new Label("Minimum Grade:"),
                    grade);

            dialog.getDialogPane().setContent(grid);

            // Disable Save until a requisite is selected
            dialog.getDialogPane().lookupButton(saveButton)
                    .disableProperty().bind(
                            requisiteCode.valueProperty().isNull());

            dialog.setResultConverter(button -> {

                if (button == saveButton) {

                    return new CourseRequisite(
                            course.getCourseCode(),
                            requisiteCode.getValue(),
                            type.getValue(),
                            grade.getValue());
                }

                return null;
            });

            dialog.showAndWait().ifPresent(requisite -> {

                try {

                    if (courseService.addRequisite(requisite)) {

                        setCourse(course);

                        new Alert(
                                Alert.AlertType.INFORMATION,
                                "Requisite added successfully!").showAndWait();

                    } else {

                        new Alert(
                                Alert.AlertType.ERROR,
                                "Requisite could not be added.").showAndWait();
                    }

                } catch (SQLException | IllegalArgumentException e) {

                    new Alert(
                            Alert.AlertType.ERROR,
                            e.getMessage()).showAndWait();
                }
            });

        } catch (SQLException e) {

            new Alert(
                    Alert.AlertType.ERROR,
                    e.getMessage()).showAndWait();
        }
    }

}
