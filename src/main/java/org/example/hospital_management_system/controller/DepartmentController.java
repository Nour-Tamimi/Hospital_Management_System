package org.example.hospital_management_system.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import org.example.hospital_management_system.model.Department;
import org.example.hospital_management_system.model.Role;
import org.example.hospital_management_system.service.DepartmentService;
import org.example.hospital_management_system.util.Session;

import java.sql.SQLException;

public class DepartmentController {

    @FXML private TextField searchField;
    @FXML private TableView<Department> departmentTable;

    @FXML private TableColumn<Department, Integer> idColumn;
    @FXML private TableColumn<Department, String> nameColumn;
    @FXML private TableColumn<Department, String> locationColumn;
    @FXML private TableColumn<Department, String> phoneColumn;

    @FXML private TextField nameField;
    @FXML private TextField locationField;
    @FXML private TextField phoneField;

    @FXML private Button saveButton;
    @FXML private Button deleteButton;

    private final DepartmentService departmentService =
            new DepartmentService();

    private Department selectedDepartment;

    @FXML
    private void initialize() {

        idColumn.setCellValueFactory(
                new PropertyValueFactory<>("departmentId"));

        nameColumn.setCellValueFactory(
                new PropertyValueFactory<>("departmentName"));

        locationColumn.setCellValueFactory(
                new PropertyValueFactory<>("location"));

        phoneColumn.setCellValueFactory(
                new PropertyValueFactory<>("phone"));

        departmentTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldValue, newValue) ->
                        showSelectedDepartment(newValue));

        try {
            boolean administrator =
                    Session.getCurrentRole() == Role.ADMINISTRATOR;

            saveButton.setDisable(!administrator);
            deleteButton.setDisable(!administrator);

            loadDepartments();

        } catch (IllegalStateException | SecurityException e) {
            showError("Access denied", e.getMessage());
        }
    }

    @FXML
    private void loadDepartments() {

        try {
            departmentTable.setItems(
                    FXCollections.observableArrayList(
                            departmentService.getAllDepartments()));

        } catch (SQLException | SecurityException e) {
            showError("Could not load departments", e.getMessage());
        }
    }

    @FXML
    private void handleSearch() {

        try {
            departmentTable.setItems(
                    FXCollections.observableArrayList(
                            departmentService.searchDepartments(
                                    searchField.getText())));

        } catch (SQLException | SecurityException e) {
            showError("Search failed", e.getMessage());
        }
    }

    @FXML
    private void handleSave() {

        Department department = new Department(
                nameField.getText(),
                emptyToNull(locationField.getText()),
                emptyToNull(phoneField.getText())
        );

        try {
            if (selectedDepartment == null) {
                departmentService.addDepartment(department);
            } else {
                department.setDepartmentId(
                        selectedDepartment.getDepartmentId());

                departmentService.updateDepartment(department);
            }

            clearForm();
            loadDepartments();

        } catch (IllegalArgumentException | SecurityException e) {
            showError("Invalid department", e.getMessage());

        } catch (SQLException e) {
            showError(
                    "Could not save department",
                    "Check whether the department name already exists. "
                            + e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {

        if (selectedDepartment == null) {
            showError("Select a department",
                    "Choose a department before deleting.");
            return;
        }

        Alert confirmation =
                new Alert(Alert.AlertType.CONFIRMATION);

        confirmation.setHeaderText("Delete department?");
        confirmation.setContentText(
                "Delete " + selectedDepartment.getDepartmentName() + "?");

        if (confirmation.showAndWait().orElse(ButtonType.CANCEL)
                != ButtonType.OK) {
            return;
        }

        try {
            departmentService.deleteDepartment(
                    selectedDepartment.getDepartmentId());

            clearForm();
            loadDepartments();

        } catch (SQLException | SecurityException
                 | IllegalArgumentException e) {

            showError(
                    "Could not delete department",
                    "It may still have doctors assigned to it. "
                            + e.getMessage());
        }
    }

    @FXML
    private void handleClear() {
        clearForm();
    }

    private void showSelectedDepartment(Department department) {

        selectedDepartment = department;

        if (department == null) {
            return;
        }

        nameField.setText(department.getDepartmentName());
        locationField.setText(department.getLocation());
        phoneField.setText(department.getPhone());
    }

    private void clearForm() {

        selectedDepartment = null;
        departmentTable.getSelectionModel().clearSelection();

        nameField.clear();
        locationField.clear();
        phoneField.clear();
    }

    private String emptyToNull(String value) {
        return value == null || value.isBlank()
                ? null
                : value.trim();
    }

    private void showError(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(
                message == null ? "An unexpected error occurred." : message);
        alert.showAndWait();
    }
}