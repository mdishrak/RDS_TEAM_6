
package com.nsu.rds.view;

import com.nsu.rds.model.Course;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Optional;

public class CourseForm {

    public static Optional<Course> showAddForm() {
        return showForm(null);
    }

    public static Optional<Course> showEditForm(Course course) {
        return showForm(course);
    }

    private static Optional<Course> showForm(Course existing) {

        Dialog<Course> dialog = new Dialog<>();
        boolean editing = existing != null;

        dialog.setTitle(editing ? "Edit Course" : "Add Course");

        dialog.setHeaderText(editing
                ? "Update existing course information"
                : "Enter new course information");

        ButtonType saveButton = new ButtonType(
                "Save", ButtonBar.ButtonData.OK_DONE);

        dialog.getDialogPane().getButtonTypes()
                .addAll(saveButton, ButtonType.CANCEL);

        TextField code = new TextField();
        TextField title = new TextField();
        TextField credits = new TextField();

        ComboBox<String> department = new ComboBox<>();
        department.getItems().addAll(
                "ECE", "MAT", "ENH", "MGT", "ECO");

        ComboBox<String> status = new ComboBox<>();
        status.getItems().addAll("ACTIVE", "INACTIVE");
        status.setValue("ACTIVE");

        code.setPromptText("e.g. CSE999");
        credits.setPromptText("e.g. 3.0");

        // Populate existing information when editing
        if (editing) {
            code.setText(existing.getCourseCode());
            title.setText(existing.getTitle());
            credits.setText(existing.getCredits().toPlainString());
            department.setValue(existing.getDepartmentCode());
            status.setValue(existing.getStatus());

            code.setEditable(false);
        }

        Label error = new Label();
        error.setStyle("-fx-text-fill: red;");

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.setPadding(new Insets(20));

        grid.addRow(0, new Label("Course Code:"), code);
        grid.addRow(1, new Label("Course Title:"), title);
        grid.addRow(2, new Label("Credits:"), credits);
        grid.addRow(3, new Label("Department:"), department);
        grid.addRow(4, new Label("Status:"), status);
        grid.add(error, 0, 5, 2, 1);

        dialog.getDialogPane().setContent(grid);

        // Validate before closing the form
        dialog.getDialogPane().lookupButton(saveButton)
                .addEventFilter(javafx.event.ActionEvent.ACTION, event -> {

                    try {
                        BigDecimal value = new BigDecimal(
                                credits.getText().trim());

                        if (code.getText().isBlank()
                                || title.getText().isBlank()
                                || department.getValue() == null) {

                            throw new IllegalArgumentException(
                                    "Please complete all fields.");
                        }

                        if (code.getText().trim().length() > 8) {
                            throw new IllegalArgumentException(
                                    "Course code cannot exceed 8 characters.");
                        }

                        if (title.getText().trim().length() > 140) {
                            throw new IllegalArgumentException(
                                    "Course title cannot exceed 140 characters.");
                        }

                        if (value.compareTo(new BigDecimal("0.5")) < 0
                                || value.compareTo(new BigDecimal("12.0")) > 0) {

                            throw new IllegalArgumentException(
                                    "Credits must be between 0.5 and 12.0.");
                        }

                        if (value.stripTrailingZeros().scale() > 1) {
                            throw new IllegalArgumentException(
                                    "Use at most one decimal place for credits.");
                        }

                    } catch (NumberFormatException e) {
                        error.setText("Enter valid credit hours.");
                        event.consume();

                    } catch (IllegalArgumentException e) {
                        error.setText(e.getMessage());
                        event.consume();
                    }
                });

        dialog.setResultConverter(button -> {

            if (button == saveButton) {

                return new Course(
                        code.getText().trim().toUpperCase(Locale.ROOT),
                        title.getText().trim(),
                        new BigDecimal(credits.getText().trim()),
                        department.getValue(),
                        status.getValue());
            }

            return null;
        });

        return dialog.showAndWait();
    }
}
