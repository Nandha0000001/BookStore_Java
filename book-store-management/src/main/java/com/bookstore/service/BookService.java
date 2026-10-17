package com.bookstore.service;

import com.bookstore.dao.BookDAO;
import com.bookstore.dao.CategoryDAO;
import com.bookstore.model.Book;
import com.bookstore.model.Category;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class BookService {
    private final BookDAO bookDAO;
    private final CategoryDAO categoryDAO;

    public BookService(BookDAO bookDAO, CategoryDAO categoryDAO) {
        this.bookDAO = bookDAO;
        this.categoryDAO = categoryDAO;
    }

    public List<Book> search(String query, String category) throws SQLException {
        Integer categoryId = null;
        if (category != null && !category.isBlank()) {
            try {
                categoryId = Integer.parseInt(category);
                if (categoryId < 1) throw new NumberFormatException();
            } catch (NumberFormatException exception) {
                throw new IllegalArgumentException("Choose a valid category.");
            }
        }
        return bookDAO.search(query, categoryId);
    }

    public List<Book> featured() throws SQLException { return bookDAO.featured(4); }
    public List<Book> all(String query) throws SQLException { return bookDAO.search(query, null); }
    public List<Book> lowStock() throws SQLException { return bookDAO.lowStock(); }
    public Book find(int id) throws SQLException { return bookDAO.findById(id); }
    public int countBooks() throws SQLException { return bookDAO.countBooks(); }
    public List<Category> categories() throws SQLException { return categoryDAO.findAll(); }

    public void save(Integer id, Map<String, String> form) throws SQLException {
        String isbn = required(form, "isbn", "ISBN", 30);
        String title = required(form, "title", "Title", 200);
        String author = required(form, "author", "Author", 150);
        int categoryId = positiveInteger(form.get("categoryId"), "Choose a category.");
        if (categoryDAO.findById(categoryId) == null) throw new IllegalArgumentException("Choose an existing category.");
        BigDecimal price;
        try {
            price = new BigDecimal(form.getOrDefault("price", "").trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Enter a valid price.");
        }
        if (price.signum() < 0 || price.scale() > 2 || price.precision() > 10) {
            throw new IllegalArgumentException("Price must be non-negative and use at most two decimal places.");
        }
        int stock;
        try {
            stock = Integer.parseInt(form.getOrDefault("stock", "").trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Enter a valid stock quantity.");
        }
        if (stock < 0) throw new IllegalArgumentException("Stock cannot be negative.");
        String description = form.getOrDefault("description", "").trim();
        if (description.length() > 10000) throw new IllegalArgumentException("Description is too long.");
        Integer year = null;
        String yearText = form.getOrDefault("publishedYear", "").trim();
        if (!yearText.isEmpty()) {
            try {
                year = Integer.parseInt(yearText);
            } catch (NumberFormatException exception) {
                throw new IllegalArgumentException("Enter a valid publication year.");
            }
            if (year < 1000 || year > 2100) throw new IllegalArgumentException("Publication year must be between 1000 and 2100.");
        }
        if (id == null) bookDAO.create(isbn, title, author, categoryId, price, stock, description, year);
        else bookDAO.update(id, isbn, title, author, categoryId, price, stock, description, year);
    }

    public void delete(int id) throws SQLException { bookDAO.delete(id); }

    public void saveCategory(Integer id, Map<String, String> form) throws SQLException {
        String name = required(form, "name", "Category name", 100);
        String description = form.getOrDefault("description", "").trim();
        if (description.length() > 2000) throw new IllegalArgumentException("Category description is too long.");
        categoryDAO.save(id, name, description);
    }

    public void deleteCategory(int id) throws SQLException { categoryDAO.delete(id); }

    private String required(Map<String, String> form, String key, String label, int maxLength) {
        String value = form.getOrDefault(key, "").trim();
        if (value.isEmpty()) throw new IllegalArgumentException(label + " is required.");
        if (value.length() > maxLength) throw new IllegalArgumentException(label + " is too long.");
        return value;
    }

    private int positiveInteger(String value, String message) {
        try {
            int parsed = Integer.parseInt(value == null ? "" : value);
            if (parsed > 0) return parsed;
        } catch (NumberFormatException ignored) {
            // Use the same user-facing validation message for missing and malformed IDs.
        }
        throw new IllegalArgumentException(message);
    }
}
