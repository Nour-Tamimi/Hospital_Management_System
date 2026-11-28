package org.example.hospital_management_system.dao;

import org.example.hospital_management_system.config.DatabaseConnection;
import org.example.hospital_management_system.model.Doctor;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DoctorDAO {

    // Retrieve all doctors with their department names
    public List<Doctor> getAllDoctors() throws SQLException {

        String sql = """
                SELECT d.DoctorID, d.FirstName, d.LastName,
                       d.Specialization, d.Phone, d.Email,
                       d.DepartmentID, dep.DepartmentName
                FROM Doctor d
                JOIN Department dep
                    ON d.DepartmentID = dep.DepartmentID
                ORDER BY d.DoctorID
                """;

        List<Doctor> doctors = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                doctors.add(readDoctor(rs));
            }
        }

        return doctors;
    }

    // Find a doctor by ID
    public Doctor getDoctorById(int doctorId) throws SQLException {

        String sql = """
                SELECT d.DoctorID, d.FirstName, d.LastName,
                       d.Specialization, d.Phone, d.Email,
                       d.DepartmentID, dep.DepartmentName
                FROM Doctor d
                JOIN Department dep
                    ON d.DepartmentID = dep.DepartmentID
                WHERE d.DoctorID = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, doctorId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return readDoctor(rs);
                }
            }
        }

        return null;
    }

    // Search by ID, first name, last name, or specialization
    public List<Doctor> searchDoctors(String keyword)
            throws SQLException {

        String sql = """
                SELECT d.DoctorID, d.FirstName, d.LastName,
                       d.Specialization, d.Phone, d.Email,
                       d.DepartmentID, dep.DepartmentName
                FROM Doctor d
                JOIN Department dep
                    ON d.DepartmentID = dep.DepartmentID
                WHERE CAST(d.DoctorID AS CHAR) LIKE ?
                   OR d.FirstName LIKE ?
                   OR d.LastName LIKE ?
                   OR d.Specialization LIKE ?
                ORDER BY d.DoctorID
                """;

        List<Doctor> doctors = new ArrayList<>();
        String search = "%" + keyword.trim() + "%";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            for (int i = 1; i <= 4; i++) {
                stmt.setString(i, search);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    doctors.add(readDoctor(rs));
                }
            }
        }

        return doctors;
    }

    // Add a new doctor
    public void addDoctor(Doctor doctor) throws SQLException {

        String sql = """
                INSERT INTO Doctor
                (FirstName, LastName, Specialization,
                 Phone, Email, DepartmentID)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            setDoctorValues(stmt, doctor);
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    doctor.setDoctorId(keys.getInt(1));
                }
            }
        }
    }

    // Update an existing doctor
    public boolean updateDoctor(Doctor doctor) throws SQLException {

        String sql = """
                UPDATE Doctor
                SET FirstName = ?,
                    LastName = ?,
                    Specialization = ?,
                    Phone = ?,
                    Email = ?,
                    DepartmentID = ?
                WHERE DoctorID = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            setDoctorValues(stmt, doctor);
            stmt.setInt(7, doctor.getDoctorId());

            return stmt.executeUpdate() > 0;
        }
    }

    // Delete a doctor
    public boolean deleteDoctor(int doctorId) throws SQLException {

        String sql = "DELETE FROM Doctor WHERE DoctorID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, doctorId);
            return stmt.executeUpdate() > 0;
        }
    }

    // Check that a department exists
    public boolean departmentExists(int departmentId)
            throws SQLException {

        String sql = """
                SELECT 1
                FROM Department
                WHERE DepartmentID = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, departmentId);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Set the six values used by INSERT and UPDATE
    private void setDoctorValues(PreparedStatement stmt, Doctor doctor)
            throws SQLException {

        stmt.setString(1, doctor.getFirstName());
        stmt.setString(2, doctor.getLastName());
        stmt.setString(3, doctor.getSpecialization());
        stmt.setString(4, doctor.getPhone());
        stmt.setString(5, doctor.getEmail());
        stmt.setInt(6, doctor.getDepartmentId());
    }

    // Convert one database row into a Doctor object
    private Doctor readDoctor(ResultSet rs) throws SQLException {

        return new Doctor(
                rs.getInt("DoctorID"),
                rs.getString("FirstName"),
                rs.getString("LastName"),
                rs.getString("Specialization"),
                rs.getString("Phone"),
                rs.getString("Email"),
                rs.getInt("DepartmentID"),
                rs.getString("DepartmentName")
        );
    }
}