package com.bookstore.model;

import java.time.LocalDateTime;

public class Payment {
    private final int id;
    private final int orderId;
    private final String method;
    private final String status;
    private final LocalDateTime paymentDate;

    public Payment(int id, int orderId, String method, String status, LocalDateTime paymentDate) {
        this.id = id;
        this.orderId = orderId;
        this.method = method;
        this.status = status;
        this.paymentDate = paymentDate;
    }

    public int getId() { return id; }
    public int getOrderId() { return orderId; }
    public String getMethod() { return method; }
    public String getStatus() { return status; }
    public LocalDateTime getPaymentDate() { return paymentDate; }
}
