package org.example.hospital_management_system.service;

import org.example.hospital_management_system.dao.MedicalRecordDAO;
import org.example.hospital_management_system.model.MedicalRecord;
import org.example.hospital_management_system.model.Role;
import org.example.hospital_management_system.util.Session;

import java.sql.SQLException;
import java.util.List;

public class MedicalRecordService {

    private final MedicalRecordDAO medicalRecordDAO =
            new MedicalRecordDAO();

    // Administrator sees all records; doctor sees own records
    public List<MedicalRecord> getAllRecords() throws SQLException {

        Role role = requireLoggedIn();

        if (role == Role.ADMINISTRATOR) {
            return medicalRecordDAO.getAllRecords();
        }

        if (role == Role.DOCTOR) {
            int doctorId = getLoggedInDoctorId();
            return medicalRecordDAO.getRecordsForDoctor(doctorId);
        }

        throw new SecurityException(
                "You cannot view medical records.");
    }

    // Search within the current user's allowed records
    public List<MedicalRecord> searchRecords(String keyword)
            throws SQLException {

        Role role = requireLoggedIn();

        if (role != Role.ADMINISTRATOR && role != Role.DOCTOR) {
            throw new SecurityException(
                    "You cannot search medical records.");
        }

        if (keyword == null || keyword.isBlank()) {
            return getAllRecords();
        }

        Integer doctorId = null;

        if (role == Role.DOCTOR) {
            doctorId = getLoggedInDoctorId();
        }

        return medicalRecordDAO.searchRecords(
                keyword.trim(), doctorId);
    }

    // Create a medical record
    public void addRecord(MedicalRecord record)
            throws SQLException {

        Role role = requireLoggedIn();

        if (role != Role.ADMINISTRATOR && role != Role.DOCTOR) {
            throw new SecurityException(
                    "You cannot create medical records.");
        }

        validateRecord(record);

        Integer authorizedDoctorId = null;

        if (role == Role.DOCTOR) {
            authorizedDoctorId = getLoggedInDoctorId();
        }

        medicalRecordDAO.addRecord(
                record, authorizedDoctorId);
    }

    // Update a medical record
    public boolean updateRecord(MedicalRecord record)
            throws SQLException {

        Role role = requireLoggedIn();

        if (role != Role.ADMINISTRATOR && role != Role.DOCTOR) {
            throw new SecurityException(
                    "You cannot edit medical records.");
        }

        validateRecord(record);

        if (record.getRecordId() <= 0) {
            throw new IllegalArgumentException(
                    "Select a valid medical record.");
        }

        Integer authorizedDoctorId = null;

        if (role == Role.DOCTOR) {
            authorizedDoctorId = getLoggedInDoctorId();
        }

        return medicalRecordDAO.updateRecord(
                record, authorizedDoctorId);
    }

    // View one patient's medical history
    public List<MedicalRecord> getPatientHistory(int patientId)
            throws SQLException {

        Role role = requireLoggedIn();

        if (patientId <= 0) {
            throw new IllegalArgumentException(
                    "Enter a valid patient ID.");
        }

        if (role == Role.ADMINISTRATOR) {
            return medicalRecordDAO.getPatientHistory(
                    patientId, null);
        }

        if (role == Role.DOCTOR) {
            return medicalRecordDAO.getPatientHistory(
                    patientId, getLoggedInDoctorId());
        }

        throw new SecurityException(
                "You cannot view patient medical history.");
    }

    private void validateRecord(MedicalRecord record) {

        if (record == null) {
            throw new IllegalArgumentException(
                    "Medical record information is required.");
        }

        if (record.getAppointmentId() <= 0) {
            throw new IllegalArgumentException(
                    "Enter a valid appointment ID.");
        }

        if (record.getRecordDate() == null) {
            throw new IllegalArgumentException(
                    "Record date is required.");
        }

        record.setSymptoms(emptyToNull(record.getSymptoms()));
        record.setDiagnosis(emptyToNull(record.getDiagnosis()));
        record.setTreatment(emptyToNull(record.getTreatment()));
        record.setNotes(emptyToNull(record.getNotes()));
    }

    private String emptyToNull(String value) {
        return value == null || value.isBlank()
                ? null
                : value.trim();
    }

    private Role requireLoggedIn() {

        if (!Session.isLoggedIn()) {
            throw new SecurityException("Please log in first.");
        }

        return Session.getCurrentRole();
    }

    private int getLoggedInDoctorId() {

        Integer doctorId = Session.getDoctorId();

        if (doctorId == null || doctorId <= 0) {
            throw new SecurityException(
                    "This doctor account is not linked to a doctor profile.");
        }

        return doctorId;
    }
}