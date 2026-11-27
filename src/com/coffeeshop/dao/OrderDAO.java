package com.coffeeshop.dao;

import com.coffeeshop.model.CartItem;
import com.coffeeshop.model.Order;
import com.coffeeshop.model.OrderItem;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class OrderDAO {

    public interface OrderListener {
        void onOrderPlaced(int orderId);
    }

    private static final List<OrderListener> LISTENERS = new CopyOnWriteArrayList<>();

    public static void addOrderListener(OrderListener listener) {
        if (listener != null && !LISTENERS.contains(listener)) {
            LISTENERS.add(listener);
        }
    }

    public static void removeOrderListener(OrderListener listener) {
        LISTENERS.remove(listener);
    }

    private static void notifyOrderPlaced(int orderId) {
        for (OrderListener listener : LISTENERS) {
            try {
                listener.onOrderPlaced(orderId);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public static class CheckoutResult {
        public final boolean success;
        public final int orderId;
        public final String message;

        public CheckoutResult(boolean success, int orderId, String message) {
            this.success = success;
            this.orderId = orderId;
            this.message = message;
        }
    }

    public static class SalesAnalytics {
        public int todayOrderCount = 0;
        public BigDecimal todayTotalSales = BigDecimal.ZERO;
        public int monthOrderCount = 0;
        public BigDecimal monthTotalSales = BigDecimal.ZERO;
        public int totalOrderCount = 0;
        public BigDecimal totalRevenue = BigDecimal.ZERO;
        public BigDecimal avgTicketSize = BigDecimal.ZERO;
    }

    public CheckoutResult checkoutOrder(int userId, List<CartItem> items, BigDecimal totalAmount, String paymentMethod) {
        return checkoutOrder(userId, items, totalAmount, BigDecimal.ZERO, totalAmount, paymentMethod);
    }

    public CheckoutResult checkoutOrder(int userId, List<CartItem> items, BigDecimal subtotal, BigDecimal taxAmount, BigDecimal totalAmount, String paymentMethod) {
        if (items == null || items.isEmpty()) {
            return new CheckoutResult(false, -1, "Cart is empty.");
        }

        Connection conn = null;
        try {
            conn = DatabaseManager.getConnection();
            conn.setAutoCommit(false); // Begin atomic transaction

            // 1. If paying with wallet, check balance and deduct
            if ("WALLET".equalsIgnoreCase(paymentMethod)) {
                String checkWalletSql = "SELECT balance FROM wallets WHERE user_id = ?";
                try (PreparedStatement checkStmt = conn.prepareStatement(checkWalletSql)) {
                    checkStmt.setInt(1, userId);
                    try (ResultSet rs = checkStmt.executeQuery()) {
                        if (!rs.next() || rs.getDouble("balance") < totalAmount.doubleValue()) {
                            conn.rollback();
                            return new CheckoutResult(false, -1, "Insufficient wallet balance.");
                        }
                    }
                }

                String deductWalletSql = "UPDATE wallets SET balance = balance - ?, last_updated = datetime('now', 'localtime') WHERE user_id = ?";
                try (PreparedStatement deductStmt = conn.prepareStatement(deductWalletSql)) {
                    deductStmt.setDouble(1, totalAmount.doubleValue());
                    deductStmt.setInt(2, userId);
                    deductStmt.executeUpdate();
                }
            }

            // 2. Insert into orders with local timestamp
            String insertOrderSql = """
                INSERT INTO orders (user_id, order_date, status, subtotal, tax_amount, total_amount)
                VALUES (?, datetime('now', 'localtime'), 'PAID', ?, ?, ?)
            """;
            int generatedOrderId;
            try (PreparedStatement orderStmt = conn.prepareStatement(insertOrderSql, Statement.RETURN_GENERATED_KEYS)) {
                orderStmt.setInt(1, userId);
                orderStmt.setDouble(2, subtotal != null ? subtotal.doubleValue() : totalAmount.doubleValue());
                orderStmt.setDouble(3, taxAmount != null ? taxAmount.doubleValue() : 0.0);
                orderStmt.setDouble(4, totalAmount.doubleValue());
                orderStmt.executeUpdate();

                try (ResultSet rs = orderStmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        generatedOrderId = rs.getInt(1);
                    } else {
                        conn.rollback();
                        return new CheckoutResult(false, -1, "Failed to create order record.");
                    }
                }
            }

            // 3. Insert order items & Deduct inventory
            String insertItemSql = """
                INSERT INTO order_items (order_id, item_id, quantity, unit_price, subtotal)
                VALUES (?, ?, ?, ?, ?)
            """;
            String deductStockSql = """
                UPDATE inventory
                SET quantity_on_hand = quantity_on_hand - ?
                WHERE item_id = ? AND quantity_on_hand >= ?
            """;

            try (PreparedStatement itemStmt = conn.prepareStatement(insertItemSql);
                 PreparedStatement stockStmt = conn.prepareStatement(deductStockSql)) {

                for (CartItem ci : items) {
                    // Line item
                    itemStmt.setInt(1, generatedOrderId);
                    itemStmt.setInt(2, ci.getMenuItem().getId());
                    itemStmt.setInt(3, ci.getQuantity());
                    itemStmt.setDouble(4, ci.getMenuItem().getPrice().doubleValue());
                    itemStmt.setDouble(5, ci.getSubtotal().doubleValue());
                    itemStmt.executeUpdate();

                    // Inventory stock deduction
                    stockStmt.setInt(1, ci.getQuantity());
                    stockStmt.setInt(2, ci.getMenuItem().getId());
                    stockStmt.setInt(3, ci.getQuantity());
                    int updated = stockStmt.executeUpdate();

                    if (updated == 0) {
                        conn.rollback();
                        return new CheckoutResult(false, -1, "Out of stock for item: " + ci.getMenuItem().getName());
                    }
                }
            }

            // 4. Insert Payment record
            String insertPaymentSql = """
                INSERT INTO payments (order_id, amount, method, status, transaction_ref, payment_date)
                VALUES (?, ?, ?, 'COMPLETED', ?, datetime('now', 'localtime'))
            """;
            try (PreparedStatement payStmt = conn.prepareStatement(insertPaymentSql)) {
                payStmt.setInt(1, generatedOrderId);
                payStmt.setDouble(2, totalAmount.doubleValue());
                payStmt.setString(3, paymentMethod.toUpperCase());
                payStmt.setString(4, "TXN-" + System.currentTimeMillis());
                payStmt.executeUpdate();
            }

            // 5. Commit atomic transaction
            conn.commit();

            // 6. Notify real-time listeners (e.g. Admin Dashboard feed)
            notifyOrderPlaced(generatedOrderId);

            return new CheckoutResult(true, generatedOrderId, "Order placed successfully!");

        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            e.printStackTrace();
            return new CheckoutResult(false, -1, "Checkout failed: " + e.getMessage());
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public List<Order> getAllOrders() {
        List<Order> list = new ArrayList<>();
        String sql = """
            SELECT o.order_id, o.user_id, o.order_date, o.status, o.subtotal, o.tax_amount, o.total_amount,
                   u.full_name, u.username,
                   p.method AS payment_method, p.transaction_ref,
                   (SELECT GROUP_CONCAT(oi.quantity || 'x ' || m.name, ', ')
                    FROM order_items oi
                    JOIN menu_items m ON oi.item_id = m.item_id
                    WHERE oi.order_id = o.order_id) AS items_summary
            FROM orders o
            LEFT JOIN users u ON o.user_id = u.user_id
            LEFT JOIN payments p ON o.order_id = p.order_id
            ORDER BY o.order_id DESC
        """;

        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                LocalDateTime orderDate = parseDateTime(rs.getString("order_date"));
                String fullName = rs.getString("full_name");
                String username = rs.getString("username");
                String paymentMethod = rs.getString("payment_method");
                String transactionRef = rs.getString("transaction_ref");
                String itemsSummary = rs.getString("items_summary");

                list.add(new Order(
                    rs.getInt("order_id"),
                    rs.getInt("user_id"),
                    orderDate,
                    rs.getString("status"),
                    BigDecimal.valueOf(rs.getDouble("subtotal")),
                    BigDecimal.valueOf(rs.getDouble("tax_amount")),
                    BigDecimal.valueOf(rs.getDouble("total_amount")),
                    fullName != null ? fullName : "User #" + rs.getInt("user_id"),
                    username,
                    paymentMethod != null ? paymentMethod : "CASH",
                    transactionRef != null ? transactionRef : "N/A",
                    itemsSummary != null ? itemsSummary : "No items recorded"
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<OrderItem> getOrderItems(int orderId) {
        List<OrderItem> list = new ArrayList<>();
        String sql = """
            SELECT oi.order_item_id, oi.order_id, oi.item_id, m.name AS item_name, oi.quantity, oi.unit_price, oi.subtotal
            FROM order_items oi
            JOIN menu_items m ON oi.item_id = m.item_id
            WHERE oi.order_id = ?
            ORDER BY oi.order_item_id ASC
        """;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new OrderItem(
                        rs.getInt("order_item_id"),
                        rs.getInt("order_id"),
                        rs.getInt("item_id"),
                        rs.getString("item_name"),
                        rs.getInt("quantity"),
                        BigDecimal.valueOf(rs.getDouble("unit_price")),
                        BigDecimal.valueOf(rs.getDouble("subtotal"))
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Order getOrderById(int orderId) {
        String sql = """
            SELECT o.order_id, o.user_id, o.order_date, o.status, o.subtotal, o.tax_amount, o.total_amount,
                   u.full_name, u.username,
                   p.method AS payment_method, p.transaction_ref
            FROM orders o
            LEFT JOIN users u ON o.user_id = u.user_id
            LEFT JOIN payments p ON o.order_id = p.order_id
            WHERE o.order_id = ?
        """;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    LocalDateTime orderDate = parseDateTime(rs.getString("order_date"));
                    Order order = new Order(
                        rs.getInt("order_id"),
                        rs.getInt("user_id"),
                        orderDate,
                        rs.getString("status"),
                        BigDecimal.valueOf(rs.getDouble("subtotal")),
                        BigDecimal.valueOf(rs.getDouble("tax_amount")),
                        BigDecimal.valueOf(rs.getDouble("total_amount")),
                        rs.getString("full_name"),
                        rs.getString("username"),
                        rs.getString("payment_method"),
                        rs.getString("transaction_ref"),
                        null
                    );
                    order.setItems(getOrderItems(orderId));
                    return order;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public SalesAnalytics computeSalesAnalytics(List<Order> orders) {
        SalesAnalytics sa = new SalesAnalytics();
        if (orders == null || orders.isEmpty()) {
            return sa;
        }

        LocalDate today = LocalDate.now();
        YearMonth thisMonth = YearMonth.now();

        sa.totalOrderCount = orders.size();

        for (Order o : orders) {
            BigDecimal total = o.getTotalAmount() != null ? o.getTotalAmount() : BigDecimal.ZERO;
            sa.totalRevenue = sa.totalRevenue.add(total);

            if (o.getOrderDate() != null) {
                LocalDate oDate = o.getOrderDate().toLocalDate();
                if (oDate.equals(today)) {
                    sa.todayOrderCount++;
                    sa.todayTotalSales = sa.todayTotalSales.add(total);
                }
                if (YearMonth.from(oDate).equals(thisMonth)) {
                    sa.monthOrderCount++;
                    sa.monthTotalSales = sa.monthTotalSales.add(total);
                }
            }
        }

        if (sa.totalOrderCount > 0) {
            sa.avgTicketSize = sa.totalRevenue.divide(BigDecimal.valueOf(sa.totalOrderCount), 2, RoundingMode.HALF_UP);
        }

        return sa;
    }

    public static LocalDateTime parseDateTime(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return LocalDateTime.now();
        }
        try {
            // e.g. "2026-10-22 19:40:12"
            String cleaned = dateStr.trim();
            if (cleaned.contains(" ")) {
                return LocalDateTime.parse(cleaned.replace(" ", "T"));
            }
            return LocalDateTime.parse(cleaned);
        } catch (Exception e1) {
            try {
                return LocalDateTime.parse(dateStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            } catch (Exception e2) {
                return LocalDateTime.now();
            }
        }
    }
}
