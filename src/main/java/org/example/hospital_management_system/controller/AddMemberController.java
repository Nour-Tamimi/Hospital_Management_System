
package org.example.hospital_management_system.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import javafx.stage.Stage;
import org.example.hospital_management_system.model.Role;
import org.example.hospital_management_system.service.UserService;

import java.sql.SQLException;

public class AddMemberController {

    @FXML private TextField fullNameField;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private ComboBox<Role> roleComboBox;
    @FXML private VBox doctorIdBox;
    @FXML private TextField doctorIdField;

    private final UserService userService = new UserService();

    @FXML
    private void initialize() {

        roleComboBox.getItems().setAll(
                Role.RECEPTIONIST,
                Role.DOCTOR
        );

        roleComboBox.valueProperty().addListener(
                (observable, oldRole, newRole) -> {
                    boolean isDoctor = newRole == Role.DOCTOR;

                    doctorIdBox.setVisible(isDoctor);
                    doctorIdBox.setManaged(isDoctor);
                }
        );
    }

    @FXML
    private void handleCreate() {

        try {
            Role role = roleComboBox.getValue();

            Integer doctorId = null;

            if (role == Role.DOCTOR) {
                doctorId = Integer.parseInt(
                        doctorIdField.getText().trim()
                );

                if (doctorId <= 0) {
                    throw new IllegalArgumentException(
                            "Doctor ID must be positive."
                    );
                }
            }

            userService.createUser(
                    usernameField.getText(),
                    passwordField.getText(),
                    fullNameField.getText(),
                    role,
                    doctorId
            );

            new Alert(
                    Alert.AlertType.INFORMATION,
                    "Member created successfully!"
            ).showAndWait();

            closeWindow();

        } catch (NumberFormatException e) {
            showError("Please enter a valid Doctor ID.");

        } catch (IllegalArgumentException | SecurityException e) {
            showError(e.getMessage());

        } catch (SQLException e) {
            e.printStackTrace();
            showError("Could not save the new member.");
        }
    }

    @FXML
    private void handleCancel() {
        closeWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) fullNameField
                .getScene()
                .getWindow();

        stage.close();
    }

    private void showError(String message) {
        new Alert(
                Alert.AlertType.ERROR,
                message
        ).showAndWait();
    }
}
