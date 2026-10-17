package com.bookstore.model;

import java.math.BigDecimal;

public class CartItem {
    private final int cartItemId;
    private final Book book;
    private final int quantity;

    public CartItem(int cartItemId, Book book, int quantity) {
        this.cartItemId = cartItemId;
        this.book = book;
        this.quantity = quantity;
    }

    public int getCartItemId() { return cartItemId; }
    public Book getBook() { return book; }
    public int getQuantity() { return quantity; }
    public BigDecimal getSubtotal() { return book.getPrice().multiply(BigDecimal.valueOf(quantity)); }
}
