package org.example.hospital_management_system.service;

import org.example.hospital_management_system.dao.DoctorDAO;
import org.example.hospital_management_system.model.Doctor;
import org.example.hospital_management_system.model.Role;
import org.example.hospital_management_system.util.Session;

import java.sql.SQLException;
import java.util.List;

public class DoctorService {

    private final DoctorDAO doctorDAO = new DoctorDAO();

    // View all doctors
    public List<Doctor> getAllDoctors() throws SQLException {

        requireRole(Role.ADMINISTRATOR, Role.RECEPTIONIST);

        return doctorDAO.getAllDoctors();
    }

    // Search doctors
    public List<Doctor> searchDoctors(String keyword)
            throws SQLException {

        requireRole(Role.ADMINISTRATOR, Role.RECEPTIONIST);

        if (keyword == null || keyword.isBlank()) {
            return doctorDAO.getAllDoctors();
        }

        return doctorDAO.searchDoctors(keyword.trim());
    }

    // Add a doctor
    public void addDoctor(Doctor doctor) throws SQLException {

        requireRole(Role.ADMINISTRATOR);
        validateDoctor(doctor);

        if (!doctorDAO.departmentExists(doctor.getDepartmentId())) {
            throw new IllegalArgumentException(
                    "The selected department does not exist.");
        }

        doctorDAO.addDoctor(doctor);
    }

    // Update a doctor
    public boolean updateDoctor(Doctor doctor) throws SQLException {

        requireRole(Role.ADMINISTRATOR);
        validateDoctor(doctor);

        if (doctor.getDoctorId() <= 0) {
            throw new IllegalArgumentException(
                    "Select a valid doctor.");
        }

        if (!doctorDAO.departmentExists(doctor.getDepartmentId())) {
            throw new IllegalArgumentException(
                    "The selected department does not exist.");
        }

        return doctorDAO.updateDoctor(doctor);
    }

    // Delete a doctor
    public boolean deleteDoctor(int doctorId) throws SQLException {

        requireRole(Role.ADMINISTRATOR);

        if (doctorId <= 0) {
            throw new IllegalArgumentException(
                    "Select a valid doctor.");
        }

        return doctorDAO.deleteDoctor(doctorId);
    }

    // Validate doctor information
    private void validateDoctor(Doctor doctor) {

        if (doctor == null) {
            throw new IllegalArgumentException(
                    "Doctor information is required.");
        }

        if (doctor.getFirstName() == null
                || doctor.getFirstName().isBlank()) {
            throw new IllegalArgumentException(
                    "First name is required.");
        }

        if (doctor.getLastName() == null
                || doctor.getLastName().isBlank()) {
            throw new IllegalArgumentException(
                    "Last name is required.");
        }

        if (doctor.getSpecialization() == null
                || doctor.getSpecialization().isBlank()) {
            throw new IllegalArgumentException(
                    "Specialization is required.");
        }

        if (doctor.getFirstName().trim().length() > 50
                || doctor.getLastName().trim().length() > 50) {
            throw new IllegalArgumentException(
                    "Names cannot exceed 50 characters.");
        }

        if (doctor.getSpecialization().trim().length() > 100) {
            throw new IllegalArgumentException(
                    "Specialization cannot exceed 100 characters.");
        }

        if (doctor.getPhone() != null
                && doctor.getPhone().trim().length() > 25) {
            throw new IllegalArgumentException(
                    "Phone cannot exceed 25 characters.");
        }

        if (doctor.getEmail() != null
                && !doctor.getEmail().isBlank()) {

            if (doctor.getEmail().trim().length() > 120) {
                throw new IllegalArgumentException(
                        "Email cannot exceed 120 characters.");
            }

            if (!doctor.getEmail().matches(
                    "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
                throw new IllegalArgumentException(
                        "Enter a valid email address.");
            }
        }

        if (doctor.getDepartmentId() <= 0) {
            throw new IllegalArgumentException(
                    "Choose a department.");
        }

        doctor.setFirstName(doctor.getFirstName().trim());
        doctor.setLastName(doctor.getLastName().trim());
        doctor.setSpecialization(
                doctor.getSpecialization().trim());

        doctor.setPhone(emptyToNull(doctor.getPhone()));
        doctor.setEmail(emptyToNull(doctor.getEmail()));
    }

    private String emptyToNull(String value) {
        return value == null || value.isBlank()
                ? null
                : value.trim();
    }

    // Check the authenticated user's role
    private void requireRole(Role... allowedRoles) {

        if (!Session.isLoggedIn()) {
            throw new SecurityException("Please log in first.");
        }

        Role currentRole = Session.getCurrentRole();

        for (Role allowedRole : allowedRoles) {
            if (currentRole == allowedRole) {
                return;
            }
        }

        throw new SecurityException(
                "You do not have permission to perform this operation.");
    }
}