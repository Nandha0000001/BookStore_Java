package com.bookstore.dao;

import com.bookstore.config.DatabaseConnection;
import com.bookstore.model.Payment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

public class PaymentDAO {
    public void createWithinTransaction(Connection connection, int orderId, String method) throws SQLException {
        String status = "CASH_ON_DELIVERY".equals(method) ? "PENDING" : "PAID";
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO payments (order_id, payment_method, payment_status) VALUES (?, ?, ?)")) {
            statement.setInt(1, orderId);
            statement.setString(2, method);
            statement.setString(3, status);
            statement.executeUpdate();
        }
    }

    public Payment findByOrderId(int orderId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT payment_id, order_id, payment_method, payment_status, payment_date FROM payments WHERE order_id = ?")) {
            statement.setInt(1, orderId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) return null;
                Timestamp timestamp = result.getTimestamp("payment_date");
                return new Payment(result.getInt("payment_id"), result.getInt("order_id"),
                        result.getString("payment_method"), result.getString("payment_status"),
                        timestamp == null ? null : timestamp.toLocalDateTime());
            }
        }
    }
}
