package com.bookstore.model;

import java.math.BigDecimal;

public class Book {
    private final int id;
    private final String isbn;
    private final String title;
    private final String author;
    private final int categoryId;
    private final String categoryName;
    private final BigDecimal price;
    private final int stockQuantity;
    private final String description;
    private final Integer publishedYear;

    public Book(int id, String isbn, String title, String author, int categoryId, String categoryName,
                BigDecimal price, int stockQuantity, String description, Integer publishedYear) {
        this.id = id;
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.description = description;
        this.publishedYear = publishedYear;
    }

    public int getId() { return id; }
    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public int getCategoryId() { return categoryId; }
    public String getCategoryName() { return categoryName; }
    public BigDecimal getPrice() { return price; }
    public int getStockQuantity() { return stockQuantity; }
    public String getDescription() { return description; }
    public Integer getPublishedYear() { return publishedYear; }
}
