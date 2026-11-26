package com.coffeeshop.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Payment {
    private int id;
    private int orderId;
    private BigDecimal amount;
    private String method; // CASH, WALLET, CARD
    private String status; // COMPLETED, PENDING, FAILED
    private String transactionRef;
    private LocalDateTime paymentDate;

    public Payment(int id, int orderId, BigDecimal amount, String method, String status, String transactionRef, LocalDateTime paymentDate) {
        this.id = id;
        this.orderId = orderId;
        this.amount = amount;
        this.method = method;
        this.status = status;
        this.transactionRef = transactionRef;
        this.paymentDate = paymentDate;
    }

    public int getId() { return id; }
    public int getOrderId() { return orderId; }
    public BigDecimal getAmount() { return amount; }
    public String getMethod() { return method; }
    public String getStatus() { return status; }
    public String getTransactionRef() { return transactionRef; }
    public LocalDateTime getPaymentDate() { return paymentDate; }
}
