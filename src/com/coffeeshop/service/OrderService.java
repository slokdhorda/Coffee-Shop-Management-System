package com.coffeeshop.service;

import com.coffeeshop.dao.OrderDAO;
import com.coffeeshop.model.CartItem;
import com.coffeeshop.model.Order;
import com.coffeeshop.model.OrderItem;

import java.math.BigDecimal;
import java.util.List;

public class OrderService {
    private final OrderDAO orderDAO = new OrderDAO();

    public OrderDAO.CheckoutResult checkout(int userId, List<CartItem> items, BigDecimal totalAmount, String paymentMethod) {
        return orderDAO.checkoutOrder(userId, items, totalAmount, paymentMethod);
    }

    public OrderDAO.CheckoutResult checkout(int userId, List<CartItem> items, BigDecimal subtotal, BigDecimal taxAmount, BigDecimal totalAmount, String paymentMethod) {
        return orderDAO.checkoutOrder(userId, items, subtotal, taxAmount, totalAmount, paymentMethod);
    }

    public List<Order> getAllOrders() {
        return orderDAO.getAllOrders();
    }

    public List<OrderItem> getOrderItems(int orderId) {
        return orderDAO.getOrderItems(orderId);
    }

    public Order getOrderById(int orderId) {
        return orderDAO.getOrderById(orderId);
    }

    public OrderDAO.SalesAnalytics computeSalesAnalytics(List<Order> orders) {
        return orderDAO.computeSalesAnalytics(orders);
    }

    public static void addOrderListener(OrderDAO.OrderListener listener) {
        OrderDAO.addOrderListener(listener);
    }

    public static void removeOrderListener(OrderDAO.OrderListener listener) {
        OrderDAO.removeOrderListener(listener);
    }
}
