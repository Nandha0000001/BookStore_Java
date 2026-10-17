package com.bookstore.dao;

import com.bookstore.config.DatabaseConnection;
import com.bookstore.model.AuthRecord;
import com.bookstore.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {
    public AuthRecord findByEmail(String email) throws SQLException {
        String sql = "SELECT user_id, name, email, password, phone, address, role FROM users WHERE email = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) return null;
                User user = mapUser(result);
                return new AuthRecord(user, result.getString("password"));
            }
        }
    }

    public User create(String name, String email, String passwordHash, String phone, String address) throws SQLException {
        String sql = "INSERT INTO users (name, email, password, phone, address, role) VALUES (?, ?, ?, ?, ?, 'CUSTOMER')";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, name);
            statement.setString(2, email);
            statement.setString(3, passwordHash);
            statement.setString(4, phone);
            statement.setString(5, address);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("Creating a customer did not return an id.");
                return new User(keys.getInt(1), name, email, phone, address, "CUSTOMER");
            }
        }
    }

    public List<User> findCustomers() throws SQLException {
        String sql = "SELECT user_id, name, email, phone, address, role FROM users WHERE role = 'CUSTOMER' ORDER BY created_at DESC";
        List<User> users = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) users.add(mapUser(result));
        }
        return users;
    }

    public int countCustomers() throws SQLException {
        return count("SELECT COUNT(*) FROM users WHERE role = 'CUSTOMER'");
    }

    private int count(String sql) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            result.next();
            return result.getInt(1);
        }
    }

    private User mapUser(ResultSet result) throws SQLException {
        return new User(result.getInt("user_id"), result.getString("name"), result.getString("email"),
                result.getString("phone"), result.getString("address"), result.getString("role"));
    }
}
