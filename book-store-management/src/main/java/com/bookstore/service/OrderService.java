package com.bookstore.service;

import com.bookstore.dao.CartDAO;
import com.bookstore.dao.OrderDAO;
import com.bookstore.model.OrderItem;
import com.bookstore.model.Order;

import java.sql.SQLException;
import java.util.List;
import java.util.Set;

public class OrderService {
    private static final Set<String> PAYMENT_METHODS = Set.of("CASH_ON_DELIVERY", "UPI", "CARD");
    private static final Set<String> ORDER_STATUSES = Set.of("PLACED", "CONFIRMED", "SHIPPED", "DELIVERED", "CANCELLED");
    private final OrderDAO orderDAO;
    private final CartDAO cartDAO;

    public OrderService(OrderDAO orderDAO, CartDAO cartDAO) {
        this.orderDAO = orderDAO;
        this.cartDAO = cartDAO;
    }

    public int placeOrder(int userId, String paymentMethod) throws SQLException {
        if (!PAYMENT_METHODS.contains(paymentMethod)) throw new IllegalArgumentException("Choose a valid payment method.");
        return orderDAO.createOrder(userId, paymentMethod, cartDAO);
    }

    public List<Order> customerOrders(int userId) throws SQLException { return orderDAO.findForUser(userId); }
    public List<Order> recentOrders() throws SQLException { return orderDAO.findAll(8); }
    public List<Order> allOrders() throws SQLException { return orderDAO.findAll(500); }
    public Order find(int id, Integer ownerUserId) throws SQLException { return orderDAO.findById(id, ownerUserId); }
    public List<OrderItem> lines(int id) throws SQLException { return orderDAO.findLines(id); }
    public int countOrders() throws SQLException { return orderDAO.countOrders(); }
    public java.math.BigDecimal totalSales() throws SQLException { return orderDAO.totalSales(); }

    public void updateStatus(int orderId, String status) throws SQLException {
        if (orderId < 1 || !ORDER_STATUSES.contains(status)) {
            throw new IllegalArgumentException("Choose a valid order and status.");
        }
        orderDAO.updateStatus(orderId, status);
    }
}
