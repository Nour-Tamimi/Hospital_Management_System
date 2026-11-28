
package org.example.hospital_management_system.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.hospital_management_system.model.Role;
import org.example.hospital_management_system.model.User;
import org.example.hospital_management_system.service.UserService;
import javafx.scene.control.ButtonType;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Dialog;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.sql.SQLException;

public class UserController {

    @FXML private TableView<User> usersTable;

    @FXML private TableColumn<User, String> usernameColumn;
    @FXML private TableColumn<User, String> fullNameColumn;
    @FXML private TableColumn<User, Role> roleColumn;
    @FXML private TableColumn<User, String> statusColumn;

    private final UserService userService = new UserService();

    @FXML
    private void initialize() {
        usernameColumn.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getUsername()
                )
        );

        fullNameColumn.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getFullName()
                )
        );

        roleColumn.setCellValueFactory(
                data -> new javafx.beans.property.SimpleObjectProperty<>(
                        data.getValue().getRole()
                )
        );

        statusColumn.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(
                        data.getValue().isActive()
                                ? "Active" : "Inactive"
                )
        );

        loadUsers();
    }

    private void loadUsers() {
        try {
            usersTable.getItems().setAll(userService.getAllUsers());
        } catch (SQLException | SecurityException e) {
            showError("Could not load users.");
        }
    }

    @FXML
    private void handleAddMember() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/add-member.fxml")
            );

            Parent root = loader.load();

            Stage dialog = new Stage();
            dialog.setTitle("Add New Member");
            dialog.initOwner(usersTable.getScene().getWindow());
            dialog.initModality(Modality.WINDOW_MODAL);
            Scene scene = new Scene(root);

            scene.getStylesheets().add(
                    getClass().getResource("/css/hospital.css").toExternalForm()
            );

            dialog.setScene(scene);
            dialog.showAndWait();

            loadUsers();

        } catch (IOException e) {
            e.printStackTrace();
            showError("Could not open Add Member form.");
        }
    }

    private void showError(String message) {
        new Alert(
                Alert.AlertType.ERROR,
                message
        ).showAndWait();
    }

    @FXML
    private void handleToggleActive() {
        User selected = usersTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showError("Please select a user first.");
            return;
        }

        boolean newStatus = !selected.isActive();

        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION,
                "Are you sure you want to " +
                        (newStatus ? "activate " : "deactivate ") +
                        selected.getUsername() + "?"
        );

        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    userService.setUserActive(selected.getUserId(), newStatus);
                    loadUsers();

                } catch (SQLException | SecurityException |
                         IllegalArgumentException e) {
                    showError(e.getMessage());
                }
            }
        });
    }


    @FXML
    private void handleResetPassword() {

        User selected = usersTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showError("Please select a user first.");
            return;
        }

        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Reset Password");
        dialog.setHeaderText(
                "Reset password for: " + selected.getUsername()
        );

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("New password");

        PasswordField confirmField = new PasswordField();
        confirmField.setPromptText("Confirm new password");

        VBox fields = new VBox(10, passwordField, confirmField);

        dialog.getDialogPane().setContent(fields);

        dialog.getDialogPane().getButtonTypes().addAll(
                ButtonType.OK,
                ButtonType.CANCEL
        );

        dialog.setResultConverter(button -> {
            if (button == ButtonType.OK) {
                return passwordField.getText();
            }
            return null;
        });

        dialog.showAndWait().ifPresent(newPassword -> {

            if (!newPassword.equals(confirmField.getText())) {
                showError("Passwords do not match.");
                return;
            }

            try {
                userService.resetPassword(
                        selected.getUserId(),
                        newPassword
                );

                new Alert(
                        Alert.AlertType.INFORMATION,
                        "Password reset successfully."
                ).showAndWait();

            } catch (SQLException | IllegalArgumentException |
                     SecurityException e) {

                showError(e.getMessage());
            }
        });
    }

}
