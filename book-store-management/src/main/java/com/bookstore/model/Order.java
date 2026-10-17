package com.bookstore.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Order {
    private final int id;
    private final int userId;
    private final BigDecimal total;
    private final String status;
    private final LocalDateTime orderDate;
    private final String paymentMethod;
    private final String paymentStatus;
    private final String customerName;

    public Order(int id, int userId, BigDecimal total, String status, LocalDateTime orderDate,
                 String paymentMethod, String paymentStatus, String customerName) {
        this.id = id;
        this.userId = userId;
        this.total = total;
        this.status = status;
        this.orderDate = orderDate;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = paymentStatus;
        this.customerName = customerName;
    }

    public int getId() { return id; }
    public int getUserId() { return userId; }
    public BigDecimal getTotal() { return total; }
    public String getStatus() { return status; }
    public LocalDateTime getOrderDate() { return orderDate; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getPaymentStatus() { return paymentStatus; }
    public String getCustomerName() { return customerName; }
}
