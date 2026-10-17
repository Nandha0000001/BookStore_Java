package com.bookstore.dao;

import com.bookstore.config.DatabaseConnection;
import com.bookstore.model.OrderItem;
import com.bookstore.model.Order;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {
    private record CheckoutLine(int bookId, String title, BigDecimal price, int quantity, int stock) {}
    private final PaymentDAO paymentDAO;

    public OrderDAO(PaymentDAO paymentDAO) {
        this.paymentDAO = paymentDAO;
    }

    public int createOrder(int userId, String paymentMethod, CartDAO cartDAO) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                List<CheckoutLine> lines = lockCart(connection, userId);
                if (lines.isEmpty()) throw new IllegalArgumentException("Your cart is empty.");

                BigDecimal total = BigDecimal.ZERO;
                for (CheckoutLine line : lines) {
                    if (line.quantity() < 1 || line.quantity() > line.stock()) {
                        throw new IllegalArgumentException("Stock changed for “" + line.title() + "”. Update your cart and try again.");
                    }
                    total = total.add(line.price().multiply(BigDecimal.valueOf(line.quantity())));
                }

                int orderId = insertOrder(connection, userId, total);
                insertOrderItems(connection, orderId, lines);
                reduceStock(connection, lines);
                paymentDAO.createWithinTransaction(connection, orderId, paymentMethod);
                cartDAO.clearForUser(connection, userId);
                connection.commit();
                return orderId;
            } catch (Exception exception) {
                connection.rollback();
                if (exception instanceof SQLException sqlException) throw sqlException;
                if (exception instanceof RuntimeException runtimeException) throw runtimeException;
                throw new SQLException("Could not complete the order transaction.", exception);
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    private List<CheckoutLine> lockCart(Connection connection, int userId) throws SQLException {
        String sql = "SELECT b.book_id, b.title, b.price, b.stock_quantity, ci.quantity "
                + "FROM cart ca JOIN cart_items ci ON ci.cart_id = ca.cart_id "
                + "JOIN books b ON b.book_id = ci.book_id WHERE ca.user_id = ? FOR UPDATE";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet result = statement.executeQuery()) {
                List<CheckoutLine> lines = new ArrayList<>();
                while (result.next()) {
                    lines.add(new CheckoutLine(result.getInt("book_id"), result.getString("title"),
                            result.getBigDecimal("price"), result.getInt("quantity"), result.getInt("stock_quantity")));
                }
                return lines;
            }
        }
    }

    private int insertOrder(Connection connection, int userId, BigDecimal total) throws SQLException {
        String sql = "INSERT INTO `orders` (user_id, total_amount, order_status) VALUES (?, ?, 'PLACED')";
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, userId);
            statement.setBigDecimal(2, total);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("The database did not return the new order id.");
                return keys.getInt(1);
            }
        }
    }

    private void insertOrderItems(Connection connection, int orderId, List<CheckoutLine> lines) throws SQLException {
        String sql = "INSERT INTO order_items (order_id, book_id, quantity, price, subtotal) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (CheckoutLine line : lines) {
                statement.setInt(1, orderId);
                statement.setInt(2, line.bookId());
                statement.setInt(3, line.quantity());
                statement.setBigDecimal(4, line.price());
                statement.setBigDecimal(5, line.price().multiply(BigDecimal.valueOf(line.quantity())));
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private void reduceStock(Connection connection, List<CheckoutLine> lines) throws SQLException {
        String sql = "UPDATE books SET stock_quantity = stock_quantity - ? WHERE book_id = ? AND stock_quantity >= ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (CheckoutLine line : lines) {
                statement.setInt(1, line.quantity());
                statement.setInt(2, line.bookId());
                statement.setInt(3, line.quantity());
                if (statement.executeUpdate() != 1) {
                    throw new IllegalArgumentException("Stock changed during checkout. Please review your cart.");
                }
            }
        }
    }

    public List<Order> findForUser(int userId) throws SQLException {
        return findOrders("WHERE o.user_id = ? ORDER BY o.order_date DESC", userId, null);
    }

    public List<Order> findAll(int limit) throws SQLException {
        return findOrders("ORDER BY o.order_date DESC LIMIT ?", null, limit);
    }

    private List<Order> findOrders(String suffix, Integer userId, Integer limit) throws SQLException {
        String sql = "SELECT o.order_id, o.user_id, o.total_amount, o.order_status, o.order_date, u.name, "
                + "p.payment_method, p.payment_status FROM `orders` o JOIN users u ON u.user_id = o.user_id "
                + "LEFT JOIN payments p ON p.order_id = o.order_id " + suffix;
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            int index = 1;
            if (userId != null) statement.setInt(index++, userId);
            if (limit != null) statement.setInt(index, limit);
            try (ResultSet result = statement.executeQuery()) {
                List<Order> orders = new ArrayList<>();
                while (result.next()) orders.add(mapOrder(result));
                return orders;
            }
        }
    }

    public Order findById(int orderId, Integer ownerUserId) throws SQLException {
        String sql = "SELECT o.order_id, o.user_id, o.total_amount, o.order_status, o.order_date, u.name, "
                + "p.payment_method, p.payment_status FROM `orders` o JOIN users u ON u.user_id = o.user_id "
                + "LEFT JOIN payments p ON p.order_id = o.order_id WHERE o.order_id = ?"
                + (ownerUserId == null ? "" : " AND o.user_id = ?");
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, orderId);
            if (ownerUserId != null) statement.setInt(2, ownerUserId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? mapOrder(result) : null;
            }
        }
    }

    public List<OrderItem> findLines(int orderId) throws SQLException {
        String sql = "SELECT oi.order_item_id, oi.order_id, oi.book_id, b.title, oi.quantity, oi.price, oi.subtotal FROM order_items oi "
                + "JOIN books b ON b.book_id = oi.book_id WHERE oi.order_id = ? ORDER BY oi.order_item_id";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, orderId);
            try (ResultSet result = statement.executeQuery()) {
                List<OrderItem> lines = new ArrayList<>();
                while (result.next()) lines.add(new OrderItem(result.getInt("order_item_id"), result.getInt("order_id"),
                        result.getInt("book_id"), result.getString("title"), result.getInt("quantity"),
                        result.getBigDecimal("price"), result.getBigDecimal("subtotal")));
                return lines;
            }
        }
    }

    public void updateStatus(int orderId, String status) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "UPDATE `orders` SET order_status = ? WHERE order_id = ?")) {
            statement.setString(1, status);
            statement.setInt(2, orderId);
            if (statement.executeUpdate() == 0) throw new IllegalArgumentException("The selected order does not exist.");
        }
    }

    public int countOrders() throws SQLException {
        return scalarInt("SELECT COUNT(*) FROM `orders`");
    }

    public BigDecimal totalSales() throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT COALESCE(SUM(total_amount), 0) FROM `orders` WHERE order_status <> 'CANCELLED'");
             ResultSet result = statement.executeQuery()) {
            result.next();
            return result.getBigDecimal(1);
        }
    }

    private int scalarInt(String sql) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            result.next();
            return result.getInt(1);
        }
    }

    private Order mapOrder(ResultSet result) throws SQLException {
        Timestamp timestamp = result.getTimestamp("order_date");
        LocalDateTime orderDate = timestamp == null ? null : timestamp.toLocalDateTime();
        return new Order(result.getInt("order_id"), result.getInt("user_id"), result.getBigDecimal("total_amount"),
                result.getString("order_status"), orderDate, result.getString("payment_method"),
                result.getString("payment_status"), result.getString("name"));
    }
}
