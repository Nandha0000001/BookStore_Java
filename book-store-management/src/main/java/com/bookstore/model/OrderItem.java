package com.bookstore.model;

import java.math.BigDecimal;

public class OrderItem {
    private final int id;
    private final int orderId;
    private final int bookId;
    private final String title;
    private final int quantity;
    private final BigDecimal price;
    private final BigDecimal subtotal;

    public OrderItem(int id, int orderId, int bookId, String title, int quantity,
                     BigDecimal price, BigDecimal subtotal) {
        this.id = id;
        this.orderId = orderId;
        this.bookId = bookId;
        this.title = title;
        this.quantity = quantity;
        this.price = price;
        this.subtotal = subtotal;
    }

    public int getId() { return id; }
    public int getOrderId() { return orderId; }
    public int getBookId() { return bookId; }
    public String getTitle() { return title; }
    public int getQuantity() { return quantity; }
    public BigDecimal getPrice() { return price; }
    public BigDecimal getSubtotal() { return subtotal; }
}
