package org.example.hospital_management_system.service;

import org.example.hospital_management_system.dao.DepartmentDAO;
import org.example.hospital_management_system.model.Department;
import org.example.hospital_management_system.model.Role;
import org.example.hospital_management_system.util.Session;

import java.sql.SQLException;
import java.util.List;

public class DepartmentService {

    private final DepartmentDAO departmentDAO;

    public DepartmentService() {
        this.departmentDAO = new DepartmentDAO();
    }

    // View all departments
    public List<Department> getAllDepartments() throws SQLException {
        requireRole(Role.ADMINISTRATOR, Role.RECEPTIONIST);
        return departmentDAO.getAllDepartments();
    }

    // Search departments by name or location
    public List<Department> searchDepartments(String keyword)
            throws SQLException {

        requireRole(Role.ADMINISTRATOR, Role.RECEPTIONIST);

        if (keyword == null || keyword.isBlank()) {
            return departmentDAO.getAllDepartments();
        }

        return departmentDAO.searchDepartments(keyword.trim());
    }

    // Add a department
    public void addDepartment(Department department)
            throws SQLException {

        requireRole(Role.ADMINISTRATOR);
        validateDepartment(department);

        departmentDAO.addDepartment(department);
    }

    // Update a department
    public void updateDepartment(Department department)
            throws SQLException {

        requireRole(Role.ADMINISTRATOR);
        validateDepartment(department);

        if (department.getDepartmentId() <= 0) {
            throw new IllegalArgumentException(
                    "Select a valid department.");
        }

        departmentDAO.updateDepartment(department);
    }

    // Delete a department
    public void deleteDepartment(int departmentId)
            throws SQLException {

        requireRole(Role.ADMINISTRATOR);

        if (departmentId <= 0) {
            throw new IllegalArgumentException(
                    "Select a valid department.");
        }

        departmentDAO.deleteDepartment(departmentId);
    }

    // Check whether the current user has one of the allowed roles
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

    // Validate department information
    private void validateDepartment(Department department) {

        if (department == null) {
            throw new IllegalArgumentException(
                    "Department information is required.");
        }

        String name = department.getDepartmentName();

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Department name is required.");
        }

        if (name.trim().length() > 100) {
            throw new IllegalArgumentException(
                    "Department name cannot exceed 100 characters.");
        }

        if (department.getLocation() != null
                && department.getLocation().trim().length() > 100) {
            throw new IllegalArgumentException(
                    "Location cannot exceed 100 characters.");
        }

        if (department.getPhone() != null
                && department.getPhone().trim().length() > 25) {
            throw new IllegalArgumentException(
                    "Phone cannot exceed 25 characters.");
        }

        department.setDepartmentName(name.trim());

        if (department.getLocation() != null) {
            department.setLocation(
                    emptyToNull(department.getLocation()));
        }

        if (department.getPhone() != null) {
            department.setPhone(
                    emptyToNull(department.getPhone()));
        }
    }

    private String emptyToNull(String value) {
        return value == null || value.isBlank()
                ? null
                : value.trim();
    }
}