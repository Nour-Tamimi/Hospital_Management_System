package org.example.hospital_management_system.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import org.example.hospital_management_system.model.MedicalRecord;
import org.example.hospital_management_system.model.Role;
import org.example.hospital_management_system.service.MedicalRecordService;
import org.example.hospital_management_system.util.Session;

import java.sql.SQLException;
import java.time.LocalDate;

public class MedicalRecordController {

    @FXML private TextField searchField;
    @FXML private TextField patientHistoryIdField;

    @FXML private TableView<MedicalRecord> recordTable;
    @FXML private TableColumn<MedicalRecord, Integer> recordIdColumn;
    @FXML private TableColumn<MedicalRecord, Integer> patientIdColumn;
    @FXML private TableColumn<MedicalRecord, String> patientNameColumn;
    @FXML private TableColumn<MedicalRecord, String> doctorNameColumn;
    @FXML private TableColumn<MedicalRecord, Integer> appointmentIdColumn;
    @FXML private TableColumn<MedicalRecord, LocalDate> recordDateColumn;

    @FXML private TextField appointmentIdField;
    @FXML private DatePicker recordDatePicker;
    @FXML private TextArea symptomsArea;
    @FXML private TextArea diagnosisArea;
    @FXML private TextArea treatmentArea;
    @FXML private TextArea notesArea;

    @FXML private Button saveButton;

    private final MedicalRecordService medicalRecordService =
            new MedicalRecordService();

    private MedicalRecord selectedRecord;

    @FXML
    private void initialize() {

        recordIdColumn.setCellValueFactory(
                new PropertyValueFactory<>("recordId"));

        patientIdColumn.setCellValueFactory(
                new PropertyValueFactory<>("patientId"));

        patientNameColumn.setCellValueFactory(
                new PropertyValueFactory<>("patientName"));

        doctorNameColumn.setCellValueFactory(
                new PropertyValueFactory<>("doctorName"));

        appointmentIdColumn.setCellValueFactory(
                new PropertyValueFactory<>("appointmentId"));

        recordDateColumn.setCellValueFactory(
                new PropertyValueFactory<>("recordDate"));

        recordTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldValue, newValue) ->
                        showSelectedRecord(newValue));

        try {
            saveButton.setDisable(
                    Session.getCurrentRole() == Role.RECEPTIONIST);

            loadRecords();

        } catch (IllegalStateException | SecurityException e) {
            showError("Access denied", e.getMessage());
        }
    }


    @FXML
    private void loadRecords() {
        try {
            var records = medicalRecordService.getAllRecords();

            System.out.println("Current role: "
                    + Session.getCurrentRole());

            System.out.println("Medical records loaded: "
                    + records.size());

            for (MedicalRecord record : records) {
                System.out.println(
                        "Record ID: " + record.getRecordId()
                                + ", Patient: " + record.getPatientName()
                                + ", Doctor: " + record.getDoctorName()
                );
            }

            recordTable.setItems(
                    FXCollections.observableArrayList(records));

            recordTable.refresh();

        } catch (SQLException | SecurityException
                 | IllegalStateException e) {

            e.printStackTrace();
            showError("Could not load medical records",
                    e.getMessage());
        }
    }


    @FXML
    private void handleSearch() {

        try {
            recordTable.setItems(
                    FXCollections.observableArrayList(
                            medicalRecordService.searchRecords(
                                    searchField.getText())));

        } catch (SQLException | SecurityException e) {
            showError("Search failed", e.getMessage());
        }
    }

    @FXML
    private void handlePatientHistory() {

        try {
            int patientId = Integer.parseInt(
                    patientHistoryIdField.getText().trim());

            recordTable.setItems(
                    FXCollections.observableArrayList(
                            medicalRecordService.getPatientHistory(
                                    patientId)));

        } catch (NumberFormatException e) {
            showError("Invalid patient ID",
                    "Enter a valid numeric patient ID.");

        } catch (SQLException | SecurityException
                 | IllegalArgumentException e) {

            showError("Could not load patient history", e.getMessage());
        }
    }

    @FXML
    private void handleSave() {

        try {
            int appointmentId = Integer.parseInt(
                    appointmentIdField.getText().trim());

            MedicalRecord record = new MedicalRecord(
                    0,
                    0,
                    appointmentId,
                    recordDatePicker.getValue(),
                    emptyToNull(symptomsArea.getText()),
                    emptyToNull(diagnosisArea.getText()),
                    emptyToNull(treatmentArea.getText()),
                    emptyToNull(notesArea.getText())
            );

            if (selectedRecord == null) {
                medicalRecordService.addRecord(record);
            } else {
                record.setRecordId(selectedRecord.getRecordId());

                if (!medicalRecordService.updateRecord(record)) {
                    showError("Record not found",
                            "Refresh the medical record list.");
                    return;
                }
            }

            clearForm();
            loadRecords();

        } catch (NumberFormatException e) {
            showError("Invalid appointment ID",
                    "Enter a valid numeric appointment ID.");

        } catch (IllegalArgumentException | SecurityException e) {
            showError("Could not save medical record", e.getMessage());

        } catch (SQLException e) {
            showError(
                    "Could not save medical record",
                    "Check the appointment ID. A medical record may "
                            + "already exist for this appointment. "
                            + e.getMessage());
        }
    }

    @FXML
    private void handleClear() {
        clearForm();
    }

    private void showSelectedRecord(MedicalRecord record) {

        selectedRecord = record;

        if (record == null) {
            return;
        }

        appointmentIdField.setText(
                String.valueOf(record.getAppointmentId()));

        recordDatePicker.setValue(record.getRecordDate());

        symptomsArea.setText(record.getSymptoms());
        diagnosisArea.setText(record.getDiagnosis());
        treatmentArea.setText(record.getTreatment());
        notesArea.setText(record.getNotes());
    }

    private void clearForm() {

        selectedRecord = null;
        recordTable.getSelectionModel().clearSelection();

        appointmentIdField.clear();
        recordDatePicker.setValue(null);

        symptomsArea.clear();
        diagnosisArea.clear();
        treatmentArea.clear();
        notesArea.clear();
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