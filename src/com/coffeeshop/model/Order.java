package com.coffeeshop.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Order {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private int id;
    private int userId;
    private LocalDateTime orderDate;
    private String status; // PENDING, PAID, PREPARING, COMPLETED, CANCELLED
    private BigDecimal subtotal;
    private BigDecimal taxAmount;
    private BigDecimal totalAmount;
    private List<OrderItem> items = new ArrayList<>();

    // Enhanced detail fields for Back-Office Admin inspection
    private String customerName;
    private String customerUsername;
    private String paymentMethod;
    private String transactionRef;
    private String itemsSummary;

    public Order(int id, int userId, LocalDateTime orderDate, String status, BigDecimal subtotal, BigDecimal taxAmount, BigDecimal totalAmount) {
        this.id = id;
        this.userId = userId;
        this.orderDate = orderDate;
        this.status = status;
        this.subtotal = subtotal;
        this.taxAmount = taxAmount;
        this.totalAmount = totalAmount;
    }

    public Order(int id, int userId, LocalDateTime orderDate, String status, BigDecimal subtotal, BigDecimal taxAmount, BigDecimal totalAmount,
                 String customerName, String customerUsername, String paymentMethod, String transactionRef, String itemsSummary) {
        this(id, userId, orderDate, status, subtotal, taxAmount, totalAmount);
        this.customerName = customerName;
        this.customerUsername = customerUsername;
        this.paymentMethod = paymentMethod;
        this.transactionRef = transactionRef;
        this.itemsSummary = itemsSummary;
    }

    public int getId() { return id; }
    public int getUserId() { return userId; }
    public LocalDateTime getOrderDate() { return orderDate; }
    public String getStatus() { return status; }
    public BigDecimal getSubtotal() { return subtotal; }
    public BigDecimal getTaxAmount() { return taxAmount; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public List<OrderItem> getItems() { return items; }

    public String getCustomerName() {
        return (customerName != null && !customerName.isEmpty()) ? customerName : "User #" + userId;
    }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getCustomerUsername() { return customerUsername; }
    public void setCustomerUsername(String customerUsername) { this.customerUsername = customerUsername; }

    public String getPaymentMethod() { return (paymentMethod != null) ? paymentMethod : "N/A"; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getTransactionRef() { return transactionRef; }
    public void setTransactionRef(String transactionRef) { this.transactionRef = transactionRef; }

    public String getItemsSummary() {
        if (itemsSummary != null && !itemsSummary.isEmpty()) {
            return itemsSummary;
        }
        if (!items.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < items.size(); i++) {
                OrderItem oi = items.get(i);
                if (i > 0) sb.append(", ");
                sb.append(oi.getQuantity()).append("x ").append(oi.getItemName());
            }
            return sb.toString();
        }
        return "No items";
    }
    public void setItemsSummary(String itemsSummary) { this.itemsSummary = itemsSummary; }

    public String getFormattedDate() {
        if (orderDate == null) return "N/A";
        return orderDate.format(DATE_FORMATTER);
    }

    public void addItem(OrderItem item) { this.items.add(item); }
    public void setItems(List<OrderItem> items) { this.items = items; }
    public void setStatus(String status) { this.status = status; }
}
