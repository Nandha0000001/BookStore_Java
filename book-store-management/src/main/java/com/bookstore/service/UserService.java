package com.bookstore.service;

import com.bookstore.dao.UserDAO;
import com.bookstore.model.AuthRecord;
import com.bookstore.model.User;
import com.bookstore.util.PasswordUtil;

import java.sql.SQLException;
import java.util.List;
import java.util.regex.Pattern;

public class UserService {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}$",
            Pattern.CASE_INSENSITIVE);
    private final UserDAO userDAO;

    public UserService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    public User register(String name, String email, String password, String phone, String address) throws SQLException {
        String cleanName = name == null ? "" : name.trim();
        String cleanEmail = email == null ? "" : email.trim().toLowerCase();
        if (cleanName.isEmpty()) throw new IllegalArgumentException("Please enter your name.");
        if (cleanName.length() > 100) throw new IllegalArgumentException("Name must be 100 characters or fewer.");
        if (!EMAIL_PATTERN.matcher(cleanEmail).matches() || cleanEmail.length() > 150) {
            throw new IllegalArgumentException("Enter a valid email address.");
        }
        if (password == null || password.length() < 8 || password.length() > 128) {
            throw new IllegalArgumentException("Password must be between 8 and 128 characters.");
        }
        if (userDAO.findByEmail(cleanEmail) != null) {
            throw new IllegalArgumentException("An account with that email already exists. Sign in instead.");
        }
        return userDAO.create(cleanName, cleanEmail, PasswordUtil.hash(password),
                limited(phone, 20), limited(address, 1000));
    }

    public User authenticate(String email, String password) throws SQLException {
        String cleanEmail = email == null ? "" : email.trim().toLowerCase();
        AuthRecord record = userDAO.findByEmail(cleanEmail);
        if (record == null || !PasswordUtil.verify(password, record.getPasswordHash())) {
            throw new IllegalArgumentException("Email or password is incorrect.");
        }
        return record.getUser();
    }

    public List<User> customers() throws SQLException { return userDAO.findCustomers(); }
    public int customerCount() throws SQLException { return userDAO.countCustomers(); }

    private String limited(String value, int maximum) {
        String result = value == null ? "" : value.trim();
        if (result.length() > maximum) throw new IllegalArgumentException("One of the profile fields is too long.");
        return result;
    }
}
