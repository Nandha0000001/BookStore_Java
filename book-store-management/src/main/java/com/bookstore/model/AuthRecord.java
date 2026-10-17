package com.bookstore.model;

public class AuthRecord {
    private final User user;
    private final String passwordHash;

    public AuthRecord(User user, String passwordHash) {
        this.user = user;
        this.passwordHash = passwordHash;
    }

    public User getUser() { return user; }
    public String getPasswordHash() { return passwordHash; }
}
