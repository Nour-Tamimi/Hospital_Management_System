package org.example.hospital_management_system.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import org.example.hospital_management_system.model.Department;
import org.example.hospital_management_system.model.Doctor;
import org.example.hospital_management_system.model.Role;
import org.example.hospital_management_system.service.DepartmentService;
import org.example.hospital_management_system.service.DoctorService;
import org.example.hospital_management_system.util.Session;

import java.sql.SQLException;

public class DoctorController {

    @FXML private TextField searchField;

    @FXML private TableView<Doctor> doctorTable;
    @FXML private TableColumn<Doctor, Integer> idColumn;
    @FXML private TableColumn<Doctor, String> firstNameColumn;
    @FXML private TableColumn<Doctor, String> lastNameColumn;
    @FXML private TableColumn<Doctor, String> specializationColumn;
    @FXML private TableColumn<Doctor, String> phoneColumn;
    @FXML private TableColumn<Doctor, String> emailColumn;
    @FXML private TableColumn<Doctor, String> departmentColumn;

    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;
    @FXML private TextField specializationField;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private ComboBox<Department> departmentComboBox;

    @FXML private Button saveButton;
    @FXML private Button deleteButton;

    private final DoctorService doctorService = new DoctorService();
    private final DepartmentService departmentService =
            new DepartmentService();

    private Doctor selectedDoctor;

    @FXML
    private void initialize() {

        idColumn.setCellValueFactory(
                new PropertyValueFactory<>("doctorId"));

        firstNameColumn.setCellValueFactory(
                new PropertyValueFactory<>("firstName"));

        lastNameColumn.setCellValueFactory(
                new PropertyValueFactory<>("lastName"));

        specializationColumn.setCellValueFactory(
                new PropertyValueFactory<>("specialization"));

        phoneColumn.setCellValueFactory(
                new PropertyValueFactory<>("phone"));

        emailColumn.setCellValueFactory(
                new PropertyValueFactory<>("email"));

        departmentColumn.setCellValueFactory(
                new PropertyValueFactory<>("departmentName"));

        doctorTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldValue, newValue) ->
                        showSelectedDoctor(newValue));

        try {
            boolean administrator =
                    Session.getCurrentRole() == Role.ADMINISTRATOR;

            saveButton.setDisable(!administrator);
            deleteButton.setDisable(!administrator);

            loadDepartments();
            loadDoctors();

        } catch (IllegalStateException | SecurityException e) {
            showError("Access denied", e.getMessage());
        }
    }

    private void loadDepartments() {

        try {
            departmentComboBox.setItems(
                    FXCollections.observableArrayList(
                            departmentService.getAllDepartments()));

        } catch (SQLException | SecurityException e) {
            showError("Could not load departments", e.getMessage());
        }
    }

    @FXML
    private void loadDoctors() {

        try {
            doctorTable.setItems(
                    FXCollections.observableArrayList(
                            doctorService.getAllDoctors()));

        } catch (SQLException | SecurityException e) {
            showError("Could not load doctors", e.getMessage());
        }
    }

    @FXML
    private void handleSearch() {

        try {
            doctorTable.setItems(
                    FXCollections.observableArrayList(
                            doctorService.searchDoctors(
                                    searchField.getText())));

        } catch (SQLException | SecurityException e) {
            showError("Search failed", e.getMessage());
        }
    }

    @FXML
    private void handleSave() {

        Department department = departmentComboBox.getValue();

        if (department == null) {
            showError("Department required",
                    "Choose a department for this doctor.");
            return;
        }

        Doctor doctor = new Doctor(
                firstNameField.getText(),
                lastNameField.getText(),
                specializationField.getText(),
                emptyToNull(phoneField.getText()),
                emptyToNull(emailField.getText()),
                department.getDepartmentId()
        );

        try {
            if (selectedDoctor == null) {
                doctorService.addDoctor(doctor);
            } else {
                doctor.setDoctorId(selectedDoctor.getDoctorId());
                doctorService.updateDoctor(doctor);
            }

            clearForm();
            loadDoctors();

        } catch (IllegalArgumentException | SecurityException e) {
            showError("Invalid doctor information", e.getMessage());

        } catch (SQLException e) {
            showError(
                    "Could not save doctor",
                    "Check whether the email is already used and "
                            + "whether the selected department exists. "
                            + e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {

        if (selectedDoctor == null) {
            showError("Select a doctor",
                    "Choose a doctor before deleting.");
            return;
        }

        Alert confirmation =
                new Alert(Alert.AlertType.CONFIRMATION);

        confirmation.setHeaderText("Delete doctor?");
        confirmation.setContentText(
                "Delete " + selectedDoctor.getFullName() + "?");

        if (confirmation.showAndWait().orElse(ButtonType.CANCEL)
                != ButtonType.OK) {
            return;
        }

        try {
            doctorService.deleteDoctor(selectedDoctor.getDoctorId());

            clearForm();
            loadDoctors();

        } catch (SQLException | SecurityException
                 | IllegalArgumentException e) {

            showError(
                    "Could not delete doctor",
                    "The doctor may have existing appointments or "
                            + "medical records. " + e.getMessage());
        }
    }

    @FXML
    private void handleClear() {
        clearForm();
    }

    private void showSelectedDoctor(Doctor doctor) {

        selectedDoctor = doctor;

        if (doctor == null) {
            return;
        }

        firstNameField.setText(doctor.getFirstName());
        lastNameField.setText(doctor.getLastName());
        specializationField.setText(doctor.getSpecialization());
        phoneField.setText(doctor.getPhone());
        emailField.setText(doctor.getEmail());

        for (Department department : departmentComboBox.getItems()) {
            if (department.getDepartmentId()
                    == doctor.getDepartmentId()) {

                departmentComboBox.setValue(department);
                break;
            }
        }
    }

    private void clearForm() {

        selectedDoctor = null;
        doctorTable.getSelectionModel().clearSelection();

        firstNameField.clear();
        lastNameField.clear();
        specializationField.clear();
        phoneField.clear();
        emailField.clear();

        departmentComboBox.setValue(null);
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