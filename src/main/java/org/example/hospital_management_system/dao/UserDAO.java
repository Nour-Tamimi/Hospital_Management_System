
package org.example.hospital_management_system.dao;

import org.example.hospital_management_system.config.DatabaseConnection;
import org.example.hospital_management_system.model.Role;
import org.example.hospital_management_system.model.User;

import java.sql.Connection;
import java.util.List;
import java.util.ArrayList;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    public User findByUsername(String username) throws SQLException {

        String sql = "SELECT * FROM Users WHERE Username = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    User user = new User(
                            rs.getInt("UserID"),
                            rs.getString("Username"),
                            rs.getString("PasswordHash"),
                            rs.getString("FullName"),
                            Role.valueOf(
                                    rs.getString("Role").toUpperCase()
                            ),
                            rs.getBoolean("IsActive"),
                            rs.getTimestamp("CreatedAt").toLocalDateTime(),
                            rs.getObject("DoctorID", Integer.class)
                    );

                    return user;
                }
            }
        }

        return null;
    }


    public List<User> findAll() throws SQLException {

        String sql = "SELECT * FROM Users ORDER BY UserID";

        List<User> users = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                User user = new User(
                        rs.getInt("UserID"),
                        rs.getString("Username"),
                        rs.getString("PasswordHash"),
                        rs.getString("FullName"),
                        Role.valueOf(
                                rs.getString("Role").toUpperCase()
                        ),
                        rs.getBoolean("IsActive"),
                        rs.getTimestamp("CreatedAt").toLocalDateTime(),
                        rs.getObject("DoctorID", Integer.class)
                );

                users.add(user);
            }
        }

        return users;
    }

    public void createUser(
            String username,
            String passwordHash,
            String fullName,
            Role role,
            Integer doctorId
    ) throws SQLException {

        String sql = """
            INSERT INTO Users
            (Username, PasswordHash, FullName, Role, IsActive, DoctorID)
            VALUES (?, ?, ?, ?, TRUE, ?)
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, passwordHash);
            ps.setString(3, fullName);
            ps.setString(4, role.name());

            if (doctorId == null) {
                ps.setNull(5, java.sql.Types.INTEGER);
            } else {
                ps.setInt(5, doctorId);
            }

            ps.executeUpdate();
        }
    }

    public boolean setActive(int userId, boolean active) throws SQLException {
        String sql = "UPDATE Users SET IsActive = ? WHERE UserID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setBoolean(1, active);
            ps.setInt(2, userId);

            return ps.executeUpdate() == 1;
        }
    }

    public boolean updatePassword(int userId, String passwordHash)
            throws SQLException {

        String sql = "UPDATE Users SET PasswordHash = ? WHERE UserID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, passwordHash);
            ps.setInt(2, userId);

            return ps.executeUpdate() == 1;
        }
    }

}
