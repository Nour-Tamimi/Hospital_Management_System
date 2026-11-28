package org.example.hospital_management_system.dao;

import org.example.hospital_management_system.config.DatabaseConnection;
import org.example.hospital_management_system.model.MedicalRecord;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MedicalRecordDAO {

    private static final String SELECT_COLUMNS = """
            SELECT mr.RecordID,
                   mr.PatientID,
                   mr.DoctorID,
                   mr.AppointmentID,
                   mr.RecordDate,
                   mr.Symptoms,
                   mr.Diagnosis,
                   mr.Treatment,
                   mr.Notes,
                   CONCAT(p.FirstName, ' ', p.LastName) AS PatientName,
                   CONCAT(d.FirstName, ' ', d.LastName) AS DoctorName
            FROM MedicalRecord mr
            JOIN Patient p ON mr.PatientID = p.PatientID
            JOIN Doctor d ON mr.DoctorID = d.DoctorID
            """;

    // Administrator: retrieve all medical records
    public List<MedicalRecord> getAllRecords() throws SQLException {

        String sql = SELECT_COLUMNS + " ORDER BY mr.RecordDate DESC";

        List<MedicalRecord> records = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                records.add(readRecord(rs));
            }
        }

        return records;
    }

    // Doctor: retrieve only records belonging to that doctor
    public List<MedicalRecord> getRecordsForDoctor(int doctorId)
            throws SQLException {

        String sql = SELECT_COLUMNS + """
                WHERE mr.DoctorID = ?
                ORDER BY mr.RecordDate DESC
                """;

        List<MedicalRecord> records = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, doctorId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    records.add(readRecord(rs));
                }
            }
        }

        return records;
    }

    // Search all records, or restrict the search to one doctor
    public List<MedicalRecord> searchRecords(
            String keyword, Integer doctorId) throws SQLException {

        StringBuilder sql = new StringBuilder(SELECT_COLUMNS);

        sql.append("""
                WHERE (
                    CAST(mr.RecordID AS CHAR) LIKE ?
                    OR CAST(mr.PatientID AS CHAR) LIKE ?
                    OR p.FirstName LIKE ?
                    OR p.LastName LIKE ?
                    OR mr.Diagnosis LIKE ?
                )
                """);

        if (doctorId != null) {
            sql.append(" AND mr.DoctorID = ? ");
        }

        sql.append(" ORDER BY mr.RecordDate DESC");

        List<MedicalRecord> records = new ArrayList<>();
        String search = "%" + keyword.trim() + "%";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt =
                     conn.prepareStatement(sql.toString())) {

            for (int i = 1; i <= 5; i++) {
                stmt.setString(i, search);
            }

            if (doctorId != null) {
                stmt.setInt(6, doctorId);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    records.add(readRecord(rs));
                }
            }
        }

        return records;
    }

    // Retrieve a patient's medical history
    // doctorId == null means administrator access
    public List<MedicalRecord> getPatientHistory(
            int patientId, Integer doctorId) throws SQLException {

        StringBuilder sql = new StringBuilder(SELECT_COLUMNS);
        sql.append(" WHERE mr.PatientID = ? ");

        if (doctorId != null) {
            sql.append(" AND mr.DoctorID = ? ");
        }

        sql.append(" ORDER BY mr.RecordDate DESC");

        List<MedicalRecord> records = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt =
                     conn.prepareStatement(sql.toString())) {

            stmt.setInt(1, patientId);

            if (doctorId != null) {
                stmt.setInt(2, doctorId);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    records.add(readRecord(rs));
                }
            }
        }

        return records;
    }

    // Add a medical record using the appointment's actual patient and doctor
    public void addRecord(
            MedicalRecord record, Integer authorizedDoctorId)
            throws SQLException {

        String appointmentSql = """
                SELECT PatientID, DoctorID
                FROM Appointment
                WHERE AppointmentID = ?
                FOR UPDATE
                """;

        String insertSql = """
                INSERT INTO MedicalRecord
                (PatientID, DoctorID, AppointmentID, RecordDate,
                 Symptoms, Diagnosis, Treatment, Notes)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                int patientId;
                int doctorId;

                // Lock and retrieve the appointment
                try (PreparedStatement stmt =
                             conn.prepareStatement(appointmentSql)) {

                    stmt.setInt(1, record.getAppointmentId());

                    try (ResultSet rs = stmt.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                    "The selected appointment does not exist.");
                        }

                        patientId = rs.getInt("PatientID");
                        doctorId = rs.getInt("DoctorID");
                    }
                }

                // A doctor can only create a record for their own appointment
                if (authorizedDoctorId != null
                        && authorizedDoctorId != doctorId) {

                    throw new SecurityException(
                            "You cannot create a record for another doctor's appointment.");
                }

                // Insert the record using the IDs from the appointment
                try (PreparedStatement stmt =
                             conn.prepareStatement(
                                     insertSql,
                                     Statement.RETURN_GENERATED_KEYS)) {

                    stmt.setInt(1, patientId);
                    stmt.setInt(2, doctorId);
                    stmt.setInt(3, record.getAppointmentId());
                    stmt.setDate(4,
                            Date.valueOf(record.getRecordDate()));
                    stmt.setString(5, record.getSymptoms());
                    stmt.setString(6, record.getDiagnosis());
                    stmt.setString(7, record.getTreatment());
                    stmt.setString(8, record.getNotes());

                    stmt.executeUpdate();

                    try (ResultSet keys = stmt.getGeneratedKeys()) {
                        if (keys.next()) {
                            record.setRecordId(keys.getInt(1));
                        }
                    }
                }

                conn.commit();

            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // Edit a record without changing its patient, doctor, or appointment
    public boolean updateRecord(
            MedicalRecord record, Integer authorizedDoctorId)
            throws SQLException {

        String checkSql = """
                SELECT DoctorID
                FROM MedicalRecord
                WHERE RecordID = ?
                FOR UPDATE
                """;

        String updateSql = """
                UPDATE MedicalRecord
                SET RecordDate = ?,
                    Symptoms = ?,
                    Diagnosis = ?,
                    Treatment = ?,
                    Notes = ?
                WHERE RecordID = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                int recordDoctorId;

                try (PreparedStatement stmt =
                             conn.prepareStatement(checkSql)) {

                    stmt.setInt(1, record.getRecordId());

                    try (ResultSet rs = stmt.executeQuery()) {

                        if (!rs.next()) {
                            conn.rollback();
                            return false;
                        }

                        recordDoctorId = rs.getInt("DoctorID");
                    }
                }

                if (authorizedDoctorId != null
                        && authorizedDoctorId != recordDoctorId) {

                    throw new SecurityException(
                            "You cannot edit another doctor's medical record.");
                }

                boolean updated;

                try (PreparedStatement stmt =
                             conn.prepareStatement(updateSql)) {

                    stmt.setDate(1,
                            Date.valueOf(record.getRecordDate()));
                    stmt.setString(2, record.getSymptoms());
                    stmt.setString(3, record.getDiagnosis());
                    stmt.setString(4, record.getTreatment());
                    stmt.setString(5, record.getNotes());
                    stmt.setInt(6, record.getRecordId());

                    updated = stmt.executeUpdate() > 0;
                }

                conn.commit();
                return updated;

            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private MedicalRecord readRecord(ResultSet rs)
            throws SQLException {

        return new MedicalRecord(
                rs.getInt("RecordID"),
                rs.getInt("PatientID"),
                rs.getInt("DoctorID"),
                rs.getInt("AppointmentID"),
                rs.getDate("RecordDate").toLocalDate(),
                rs.getString("Symptoms"),
                rs.getString("Diagnosis"),
                rs.getString("Treatment"),
                rs.getString("Notes"),
                rs.getString("PatientName"),
                rs.getString("DoctorName")
        );
    }
}