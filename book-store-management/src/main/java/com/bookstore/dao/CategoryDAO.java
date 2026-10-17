package com.bookstore.dao;

import com.bookstore.config.DatabaseConnection;
import com.bookstore.model.Category;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CategoryDAO {
    public List<Category> findAll() throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT category_id, category_name, description FROM categories ORDER BY category_name");
             ResultSet result = statement.executeQuery()) {
            List<Category> categories = new ArrayList<>();
            while (result.next()) categories.add(map(result));
            return categories;
        }
    }

    public Category findById(int id) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT category_id, category_name, description FROM categories WHERE category_id = ?")) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? map(result) : null;
            }
        }
    }

    public void save(Integer id, String name, String description) throws SQLException {
        if (id == null) {
            try (Connection connection = DatabaseConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement(
                         "INSERT INTO categories (category_name, description) VALUES (?, ?)")) {
                statement.setString(1, name);
                statement.setString(2, description);
                statement.executeUpdate();
            }
        } else {
            try (Connection connection = DatabaseConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement(
                         "UPDATE categories SET category_name = ?, description = ? WHERE category_id = ?")) {
                statement.setString(1, name);
                statement.setString(2, description);
                statement.setInt(3, id);
                if (statement.executeUpdate() == 0) throw new SQLException("The selected category no longer exists.");
            }
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM categories WHERE category_id = ?")) {
            statement.setInt(1, id);
            if (statement.executeUpdate() == 0) throw new SQLException("The selected category no longer exists.");
        }
    }

    private Category map(ResultSet result) throws SQLException {
        return new Category(result.getInt("category_id"), result.getString("category_name"), result.getString("description"));
    }
}
