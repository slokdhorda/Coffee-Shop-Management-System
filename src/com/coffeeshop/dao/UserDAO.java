package com.coffeeshop.dao;

import com.coffeeshop.model.Role;
import com.coffeeshop.model.User;
import com.coffeeshop.util.PasswordUtils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class UserDAO {

    public Optional<User> authenticate(String username, String plainPassword) {
        String sql = """
            SELECT u.user_id, u.username, u.password_hash, u.full_name, u.email,
                   r.role_id, r.role_name
            FROM users u
            JOIN roles r ON u.role_id = r.role_id
            WHERE u.username = ? AND u.is_active = 1
        """;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password_hash");
                    if (PasswordUtils.verifyPassword(plainPassword, storedHash)) {
                        Role role = new Role(rs.getInt("role_id"), rs.getString("role_name"));
                        User user = new User(
                            rs.getInt("user_id"),
                            rs.getString("username"),
                            rs.getString("full_name"),
                            rs.getString("email"),
                            role
                        );
                        return Optional.of(user);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Database error during authentication: " + e.getMessage());
        }
        return Optional.empty();
    }
}
