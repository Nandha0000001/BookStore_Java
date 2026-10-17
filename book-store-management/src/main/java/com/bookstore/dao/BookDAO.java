package com.bookstore.dao;

import com.bookstore.config.DatabaseConnection;
import com.bookstore.model.Book;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class BookDAO {
    private static final String BOOK_SELECT = "SELECT b.book_id, b.isbn, b.title, b.author, b.category_id, "
            + "c.category_name, b.price, b.stock_quantity, b.description, b.published_year "
            + "FROM books b JOIN categories c ON c.category_id = b.category_id ";

    public List<Book> search(String query, Integer categoryId) throws SQLException {
        StringBuilder sql = new StringBuilder(BOOK_SELECT);
        List<Object> values = new ArrayList<>();
        boolean hasWhere = false;
        if (query != null && !query.isBlank()) {
            sql.append("WHERE (b.title LIKE ? OR b.author LIKE ? OR b.isbn LIKE ?) ");
            String pattern = "%" + query.trim() + "%";
            values.add(pattern);
            values.add(pattern);
            values.add(pattern);
            hasWhere = true;
        }
        if (categoryId != null) {
            sql.append(hasWhere ? "AND " : "WHERE ").append("b.category_id = ? ");
            values.add(categoryId);
        }
        sql.append("ORDER BY b.created_at DESC, b.title ASC");
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            bind(statement, values);
            try (ResultSet result = statement.executeQuery()) {
                List<Book> books = new ArrayList<>();
                while (result.next()) books.add(mapBook(result));
                return books;
            }
        }
    }

    public List<Book> featured(int limit) throws SQLException {
        String sql = BOOK_SELECT + "WHERE b.stock_quantity > 0 ORDER BY b.created_at DESC, b.book_id DESC LIMIT ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, limit);
            try (ResultSet result = statement.executeQuery()) {
                List<Book> books = new ArrayList<>();
                while (result.next()) books.add(mapBook(result));
                return books;
            }
        }
    }

    public Book findById(int id) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(BOOK_SELECT + "WHERE b.book_id = ?")) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? mapBook(result) : null;
            }
        }
    }

    public List<Book> lowStock() throws SQLException {
        String sql = BOOK_SELECT + "WHERE b.stock_quantity < 5 ORDER BY b.stock_quantity ASC, b.title ASC";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            List<Book> books = new ArrayList<>();
            while (result.next()) books.add(mapBook(result));
            return books;
        }
    }

    public int countBooks() throws SQLException {
        return count("SELECT COUNT(*) FROM books");
    }

    private int count(String sql) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            result.next();
            return result.getInt(1);
        }
    }

    public Book create(String isbn, String title, String author, int categoryId, BigDecimal price, int stock,
                       String description, Integer publishedYear) throws SQLException {
        String sql = "INSERT INTO books (isbn, title, author, category_id, price, stock_quantity, description, published_year) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindBook(statement, isbn, title, author, categoryId, price, stock, description, publishedYear);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("Creating a book did not return an id.");
                return findById(keys.getInt(1));
            }
        }
    }

    public void update(int id, String isbn, String title, String author, int categoryId, BigDecimal price, int stock,
                       String description, Integer publishedYear) throws SQLException {
        String sql = "UPDATE books SET isbn = ?, title = ?, author = ?, category_id = ?, price = ?, "
                + "stock_quantity = ?, description = ?, published_year = ? WHERE book_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindBook(statement, isbn, title, author, categoryId, price, stock, description, publishedYear);
            statement.setInt(9, id);
            if (statement.executeUpdate() == 0) throw new SQLException("The selected book no longer exists.");
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM books WHERE book_id = ?")) {
            statement.setInt(1, id);
            if (statement.executeUpdate() == 0) throw new SQLException("The selected book no longer exists.");
        }
    }

    private void bindBook(PreparedStatement statement, String isbn, String title, String author, int categoryId,
                          BigDecimal price, int stock, String description, Integer publishedYear) throws SQLException {
        statement.setString(1, isbn);
        statement.setString(2, title);
        statement.setString(3, author);
        statement.setInt(4, categoryId);
        statement.setBigDecimal(5, price);
        statement.setInt(6, stock);
        statement.setString(7, description);
        if (publishedYear == null) statement.setNull(8, java.sql.Types.INTEGER);
        else statement.setInt(8, publishedYear);
    }

    private void bind(PreparedStatement statement, List<Object> values) throws SQLException {
        for (int i = 0; i < values.size(); i++) {
            statement.setObject(i + 1, values.get(i));
        }
    }

    private Book mapBook(ResultSet result) throws SQLException {
        int year = result.getInt("published_year");
        Integer publishedYear = result.wasNull() ? null : year;
        return new Book(result.getInt("book_id"), result.getString("isbn"), result.getString("title"),
                result.getString("author"), result.getInt("category_id"), result.getString("category_name"),
                result.getBigDecimal("price"), result.getInt("stock_quantity"), result.getString("description"), publishedYear);
    }
}
