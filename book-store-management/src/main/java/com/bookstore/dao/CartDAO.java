package com.bookstore.dao;

import com.bookstore.config.DatabaseConnection;
import com.bookstore.model.Book;
import com.bookstore.model.CartItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CartDAO {
    public List<CartItem> findItems(int userId) throws SQLException {
        String sql = "SELECT ci.cart_item_id, b.book_id, b.isbn, b.title, b.author, b.category_id, c.category_name, b.price, "
                + "b.stock_quantity, b.description, b.published_year, ci.quantity "
                + "FROM cart ca JOIN cart_items ci ON ci.cart_id = ca.cart_id "
                + "JOIN books b ON b.book_id = ci.book_id JOIN categories c ON c.category_id = b.category_id "
                + "WHERE ca.user_id = ? ORDER BY ci.cart_item_id";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet result = statement.executeQuery()) {
                List<CartItem> items = new ArrayList<>();
                while (result.next()) {
                    int year = result.getInt("published_year");
                    Integer publishedYear = result.wasNull() ? null : year;
                    Book book = new Book(result.getInt("book_id"), result.getString("isbn"), result.getString("title"),
                            result.getString("author"), result.getInt("category_id"), result.getString("category_name"),
                            result.getBigDecimal("price"), result.getInt("stock_quantity"), result.getString("description"),
                            publishedYear);
                    items.add(new CartItem(result.getInt("cart_item_id"), book, result.getInt("quantity")));
                }
                return items;
            }
        }
    }

    public void add(int userId, int bookId, int quantity) throws SQLException {
        String cartSql = "INSERT INTO cart (user_id) VALUES (?) ON DUPLICATE KEY UPDATE cart_id = LAST_INSERT_ID(cart_id)";
        String itemSql = "INSERT INTO cart_items (cart_id, book_id, quantity) VALUES (LAST_INSERT_ID(), ?, ?) "
                + "ON DUPLICATE KEY UPDATE quantity = quantity + VALUES(quantity)";
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement cartStatement = connection.prepareStatement(cartSql, Statement.RETURN_GENERATED_KEYS)) {
                cartStatement.setInt(1, userId);
                cartStatement.executeUpdate();
                int cartId;
                try (ResultSet keys = cartStatement.getGeneratedKeys()) {
                    if (!keys.next()) throw new SQLException("Could not create or retrieve the customer cart.");
                    cartId = keys.getInt(1);
                }
                try (PreparedStatement itemStatement = connection.prepareStatement(itemSql)) {
                    itemStatement.setInt(1, bookId);
                    itemStatement.setInt(2, quantity);
                    itemStatement.executeUpdate();
                }
                try (PreparedStatement verify = connection.prepareStatement(
                        "SELECT ci.quantity, b.stock_quantity FROM cart_items ci JOIN books b ON b.book_id = ci.book_id "
                                + "WHERE ci.cart_id = ? AND ci.book_id = ? FOR UPDATE")) {
                    verify.setInt(1, cartId);
                    verify.setInt(2, bookId);
                    try (ResultSet result = verify.executeQuery()) {
                        if (!result.next() || result.getInt("quantity") > result.getInt("stock_quantity")) {
                            throw new IllegalArgumentException("Your cart quantity is greater than the available stock.");
                        }
                    }
                }
                connection.commit();
            } catch (Exception exception) {
                connection.rollback();
                if (exception instanceof SQLException sqlException) throw sqlException;
                if (exception instanceof RuntimeException runtimeException) throw runtimeException;
                throw new SQLException("Could not add this book to the cart.", exception);
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public void update(int userId, int itemId, int quantity) throws SQLException {
        String sql = "UPDATE cart_items ci JOIN cart ca ON ca.cart_id = ci.cart_id "
                + "JOIN books b ON b.book_id = ci.book_id SET ci.quantity = ? "
                + "WHERE ci.cart_item_id = ? AND ca.user_id = ? AND b.stock_quantity >= ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, quantity);
            statement.setInt(2, itemId);
            statement.setInt(3, userId);
            statement.setInt(4, quantity);
            if (statement.executeUpdate() == 0) {
                throw new IllegalArgumentException("The cart item is missing or the requested quantity exceeds stock.");
            }
        }
    }

    public void remove(int userId, int itemId) throws SQLException {
        String sql = "DELETE ci FROM cart_items ci JOIN cart ca ON ca.cart_id = ci.cart_id "
                + "WHERE ci.cart_item_id = ? AND ca.user_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, itemId);
            statement.setInt(2, userId);
            statement.executeUpdate();
        }
    }

    public void clearForUser(Connection connection, int userId) throws SQLException {
        String sql = "DELETE ci FROM cart_items ci JOIN cart ca ON ca.cart_id = ci.cart_id WHERE ca.user_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.executeUpdate();
        }
    }
}
