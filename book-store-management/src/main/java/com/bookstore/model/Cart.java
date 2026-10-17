package com.bookstore.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Cart {
    private final int userId;
    private final List<CartItem> items;

    public Cart(int userId, List<CartItem> items) {
        this.userId = userId;
        this.items = new ArrayList<>(items);
    }

    public int getUserId() { return userId; }
    public List<CartItem> getItems() { return Collections.unmodifiableList(items); }

    public BigDecimal getTotal() {
        return items.stream().map(CartItem::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public int getItemCount() {
        return items.stream().mapToInt(CartItem::getQuantity).sum();
    }
}
