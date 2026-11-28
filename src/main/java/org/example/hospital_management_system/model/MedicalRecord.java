package org.example.hospital_management_system.model;

import java.time.LocalDate;

public class MedicalRecord {

    private int recordId;
    private int patientId;
    private int doctorId;
    private int appointmentId;

    private LocalDate recordDate;

    private String symptoms;
    private String diagnosis;
    private String treatment;
    private String notes;

    // Display-only information from JOIN queries
    private String patientName;
    private String doctorName;

    public MedicalRecord(int patientId, int doctorId,
                         int appointmentId, LocalDate recordDate,
                         String symptoms, String diagnosis,
                         String treatment, String notes) {

        this.patientId = patientId;
        this.doctorId = doctorId;
        this.appointmentId = appointmentId;
        this.recordDate = recordDate;
        this.symptoms = symptoms;
        this.diagnosis = diagnosis;
        this.treatment = treatment;
        this.notes = notes;
    }

    public MedicalRecord(int recordId, int patientId, int doctorId,
                         int appointmentId, LocalDate recordDate,
                         String symptoms, String diagnosis,
                         String treatment, String notes,
                         String patientName, String doctorName) {

        this(patientId, doctorId, appointmentId, recordDate,
                symptoms, diagnosis, treatment, notes);

        this.recordId = recordId;
        this.patientName = patientName;
        this.doctorName = doctorName;
    }

    public int getRecordId() {
        return recordId;
    }

    public void setRecordId(int recordId) {
        this.recordId = recordId;
    }

    public int getPatientId() {
        return patientId;
    }

    public void setPatientId(int patientId) {
        this.patientId = patientId;
    }

    public int getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(int doctorId) {
        this.doctorId = doctorId;
    }

    public int getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(int appointmentId) {
        this.appointmentId = appointmentId;
    }

    public LocalDate getRecordDate() {
        return recordDate;
    }

    public void setRecordDate(LocalDate recordDate) {
        this.recordDate = recordDate;
    }

    public String getSymptoms() {
        return symptoms;
    }

    public void setSymptoms(String symptoms) {
        this.symptoms = symptoms;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }

    public String getTreatment() {
        return treatment;
    }

    public void setTreatment(String treatment) {
        this.treatment = treatment;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }
}