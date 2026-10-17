package com.bookstore.service;

import com.bookstore.dao.BookDAO;
import com.bookstore.dao.CartDAO;
import com.bookstore.model.Book;
import com.bookstore.model.Cart;
import com.bookstore.model.CartItem;

import java.sql.SQLException;
import java.util.List;

public class CartService {
    private final CartDAO cartDAO;
    private final BookDAO bookDAO;

    public CartService(CartDAO cartDAO, BookDAO bookDAO) {
        this.cartDAO = cartDAO;
        this.bookDAO = bookDAO;
    }

    public List<CartItem> items(int userId) throws SQLException { return cartDAO.findItems(userId); }
    public Cart cart(int userId) throws SQLException { return new Cart(userId, cartDAO.findItems(userId)); }

    public void add(int userId, int bookId, int quantity) throws SQLException {
        if (quantity < 1 || quantity > 99) throw new IllegalArgumentException("Choose a quantity between 1 and 99.");
        Book book = bookDAO.findById(bookId);
        if (book == null) throw new IllegalArgumentException("That book could not be found.");
        if (book.getStockQuantity() < 1) throw new IllegalArgumentException("This book is currently out of stock.");
        cartDAO.add(userId, bookId, quantity);
    }

    public void update(int userId, int itemId, int quantity) throws SQLException {
        if (itemId < 1 || quantity < 1 || quantity > 99) {
            throw new IllegalArgumentException("Choose a valid cart item and a quantity between 1 and 99.");
        }
        cartDAO.update(userId, itemId, quantity);
    }

    public void remove(int userId, int itemId) throws SQLException {
        if (itemId < 1) throw new IllegalArgumentException("Choose a valid cart item.");
        cartDAO.remove(userId, itemId);
    }
}
