
package org.example.hospital_management_system.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import org.example.hospital_management_system.model.Role;
import org.example.hospital_management_system.util.Session;

import java.io.IOException;

public class DashboardController {

    @FXML
    private Label welcomeLabel;

    @FXML
    private StackPane contentArea;

    @FXML
    private StackPane dashboardHome;

    @FXML
    private Button patientsButton;

    @FXML
    private Button appointmentsButton;

    @FXML
    private Button doctorsButton;

    @FXML
    private Button departmentsButton;

    @FXML
    private Button medicalRecordsButton;

    @FXML
    private Button usersButton;

    @FXML
    private void initialize() {

        Role role = Session.getCurrentRole();

        welcomeLabel.setText("Welcome, " + role);

        boolean isAdmin = role == Role.ADMINISTRATOR;
        boolean isDoctor = role == Role.DOCTOR;

        usersButton.setVisible(isAdmin);
        usersButton.setManaged(isAdmin);

        doctorsButton.setVisible(!isDoctor);
        doctorsButton.setManaged(!isDoctor);

        departmentsButton.setVisible(!isDoctor);
        departmentsButton.setManaged(!isDoctor);

        medicalRecordsButton.setVisible(isAdmin || isDoctor);
        medicalRecordsButton.setManaged(isAdmin || isDoctor);
    }

    private void loadPage(String path) {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(path)
            );

            Parent page = loader.load();

            if (path.equals("/fxml/patients.fxml")) {

                PatientController patientController =
                        loader.getController();

                patientController.setOpenAppointmentsAction(
                        this::openAppointments
                );
            }

            contentArea.getChildren().setAll(page);

        } catch (IOException | RuntimeException e) {

            e.printStackTrace();

            showError(
                    "Navigation Error",
                    "Could not open the selected page.\n"
                            + e.getMessage()
            );
        }
    }

    @FXML
    private void showDashboard() {

        contentArea.getChildren().setAll(dashboardHome);
    }

    @FXML
    private void showPatients() {

        loadPage("/fxml/patients.fxml");
    }

    @FXML
    private void showAppointments() {

        loadPage("/fxml/appointments.fxml");
    }

    @FXML
    private void showDoctors() {

        loadPage("/fxml/doctors.fxml");
    }

    @FXML
    private void showDepartments() {

        loadPage("/fxml/departments.fxml");
    }

    @FXML
    private void showMedicalRecords() {

        Role role = Session.getCurrentRole();

        if (role != Role.ADMINISTRATOR
                && role != Role.DOCTOR) {
            return;
        }

        loadPage("/fxml/medical-records.fxml");
    }

    @FXML
    private void showUsers() {

        if (Session.getCurrentRole()
                != Role.ADMINISTRATOR) {
            return;
        }

        loadPage("/fxml/users.fxml");
    }

    @FXML
    private void handleLogout() {

        try {
            Parent root = FXMLLoader.load(
                    getClass().getResource("/fxml/login.fxml")
            );

            Stage stage = (Stage)
                    contentArea.getScene().getWindow();

            Session.clear();

            stage.getScene().setRoot(root);

        } catch (IOException e) {

            e.printStackTrace();

            showError(
                    "Logout Error",
                    "Could not open the login page."
            );
        }
    }

    public void openAppointments() {

        if (!Session.isLoggedIn()) {
            return;
        }

        showAppointments();
    }

    private void showError(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle("Error");
        alert.setHeaderText(title);
        alert.setContentText(message);

        alert.showAndWait();
    }
}
