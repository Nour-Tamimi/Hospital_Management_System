
package org.example.hospital_management_system.service;

import org.example.hospital_management_system.dao.UserDAO;
import org.example.hospital_management_system.model.Role;
import org.example.hospital_management_system.model.User;
import org.example.hospital_management_system.util.PasswordUtil;
import org.example.hospital_management_system.util.Session;

import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.List;

public class UserService {

    private final UserDAO userDAO = new UserDAO();

    // Only administrators can manage user accounts
    private void requireAdmin() {
        if (!Session.isLoggedIn()
                || Session.getCurrentRole() != Role.ADMINISTRATOR) {

            throw new SecurityException(
                    "Access denied: Administrator only."
            );
        }
    }

    // Validate passwords for both account creation and reset
    private void validatePassword(String password) {

        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters."
            );
        }

        int byteLength = password.getBytes(
                StandardCharsets.UTF_8
        ).length;

        if (byteLength > 72) {
            throw new IllegalArgumentException(
                    "Password is too long for BCrypt (maximum 72 bytes)."
            );
        }
    }

    // Get all users - Admin only
    public List<User> getAllUsers() throws SQLException {
        requireAdmin();
        return userDAO.findAll();
    }

    // Create new Doctor or Receptionist account - Admin only
    public void createUser(
            String username,
            String password,
            String fullName,
            Role role,
            Integer doctorId
    ) throws SQLException {

        requireAdmin();

        // Check required fields
        if (username == null || username.isBlank()
                || password == null || password.isBlank()
                || fullName == null || fullName.isBlank()
                || role == null) {

            throw new IllegalArgumentException(
                    "All required fields must be filled."
            );
        }

        // Validate password
        validatePassword(password);

        // Only Doctor and Receptionist accounts can be created
        if (role != Role.DOCTOR && role != Role.RECEPTIONIST) {
            throw new IllegalArgumentException(
                    "Only Doctor and Receptionist accounts can be created here."
            );
        }

        // Doctor account must have a valid Doctor ID
        if (role == Role.DOCTOR
                && (doctorId == null || doctorId <= 0)) {

            throw new IllegalArgumentException(
                    "A valid Doctor ID is required."
            );
        }

        // Receptionist must not have a Doctor ID
        if (role == Role.RECEPTIONIST && doctorId != null) {
            throw new IllegalArgumentException(
                    "Receptionist accounts must not have a Doctor ID."
            );
        }

        String cleanUsername = username.trim();
        String cleanFullName = fullName.trim();

        // Check for duplicate username
        if (userDAO.findByUsername(cleanUsername) != null) {
            throw new IllegalArgumentException(
                    "Username already exists."
            );
        }

        // Hash the password before saving
        String hash = PasswordUtil.hashPassword(password);

        userDAO.createUser(
                cleanUsername,
                hash,
                cleanFullName,
                role,
                doctorId
        );
    }

    // Activate or deactivate a user - Admin only
    public void setUserActive(int userId, boolean active)
            throws SQLException {

        requireAdmin();

        if (userId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid user ID."
            );
        }

        // Prevent administrator from deactivating own account
        if (userId == Session.getCurrentUserId() && !active) {
            throw new IllegalArgumentException(
                    "You cannot deactivate your own account."
            );
        }

        boolean updated = userDAO.setActive(userId, active);

        if (!updated) {
            throw new IllegalArgumentException(
                    "User not found."
            );
        }
    }

    // Reset a user's password - Admin only
    public void resetPassword(int userId, String newPassword)
            throws SQLException {

        requireAdmin();

        if (userId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid user ID."
            );
        }

        // Use the same password validation as createUser
        validatePassword(newPassword);

        // Store only the BCrypt hash
        String hash = PasswordUtil.hashPassword(newPassword);

        boolean updated = userDAO.updatePassword(userId, hash);

        if (!updated) {
            throw new IllegalArgumentException(
                    "User not found."
            );
        }
    }
}
