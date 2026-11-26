package com.coffeeshop.dao;

import com.coffeeshop.util.PasswordUtils;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
    private static final String DB_FILE = "coffeeshop.db";
    private static final String JDBC_URL = "jdbc:sqlite:" + DB_FILE;

    static {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("Warning: SQLite JDBC Driver not found on classpath: " + e.getMessage());
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(JDBC_URL);
    }

    public static void initializeDatabase() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            // Enable foreign keys in SQLite
            stmt.execute("PRAGMA foreign_keys = ON;");

            // Roles table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS roles (
                    role_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    role_name TEXT NOT NULL UNIQUE
                );
            """);

            // Users table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS users (
                    user_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    role_id INTEGER NOT NULL,
                    username TEXT NOT NULL UNIQUE,
                    password_hash TEXT NOT NULL,
                    full_name TEXT NOT NULL,
                    email TEXT UNIQUE,
                    is_active INTEGER NOT NULL DEFAULT 1,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (role_id) REFERENCES roles(role_id)
                );
            """);

            // Wallets table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS wallets (
                    wallet_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id INTEGER NOT NULL UNIQUE,
                    balance REAL NOT NULL DEFAULT 0.0 CHECK (balance >= 0.0),
                    last_updated TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
                );
            """);

            // Categories table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS categories (
                    category_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL UNIQUE,
                    description TEXT,
                    display_order INTEGER DEFAULT 0
                );
            """);

            // Menu items table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS menu_items (
                    item_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    category_id INTEGER NOT NULL,
                    name TEXT NOT NULL,
                    description TEXT,
                    price REAL NOT NULL CHECK (price >= 0.0),
                    is_available INTEGER NOT NULL DEFAULT 1,
                    FOREIGN KEY (category_id) REFERENCES categories(category_id)
                );
            """);

            // Inventory table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS inventory (
                    inventory_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    item_id INTEGER NOT NULL UNIQUE,
                    quantity_on_hand INTEGER NOT NULL DEFAULT 0 CHECK (quantity_on_hand >= 0),
                    min_threshold INTEGER NOT NULL DEFAULT 10,
                    last_restocked TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (item_id) REFERENCES menu_items(item_id) ON DELETE CASCADE
                );
            """);

            // Orders table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS orders (
                    order_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id INTEGER NOT NULL,
                    order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    status TEXT NOT NULL DEFAULT 'PENDING',
                    subtotal REAL NOT NULL,
                    tax_amount REAL NOT NULL,
                    total_amount REAL NOT NULL,
                    FOREIGN KEY (user_id) REFERENCES users(user_id)
                );
            """);

            // Order items table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS order_items (
                    order_item_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    order_id INTEGER NOT NULL,
                    item_id INTEGER NOT NULL,
                    quantity INTEGER NOT NULL CHECK (quantity > 0),
                    unit_price REAL NOT NULL,
                    subtotal REAL NOT NULL,
                    FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE,
                    FOREIGN KEY (item_id) REFERENCES menu_items(item_id)
                );
            """);

            // Payments table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS payments (
                    payment_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    order_id INTEGER NOT NULL UNIQUE,
                    amount REAL NOT NULL,
                    method TEXT NOT NULL,
                    status TEXT NOT NULL,
                    transaction_ref TEXT,
                    payment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (order_id) REFERENCES orders(order_id)
                );
            """);

            // Seed initial data if empty
            seedInitialData(conn);

        } catch (SQLException e) {
            System.err.println("Error initializing database schema: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void seedInitialData(Connection conn) throws SQLException {
        // Seed Roles
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM roles")) {
            if (rs.next() && rs.getInt(1) == 0) {
                stmt.execute("INSERT INTO roles (role_name) VALUES ('ADMIN'), ('CUSTOMER');");
            }
        }

        // Seed Users (Admin & Customer)
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users")) {
            if (rs.next() && rs.getInt(1) == 0) {
                // Admin: admin / admin123
                String adminHash = PasswordUtils.hashPassword("admin123");
                String insertAdmin = """
                    INSERT INTO users (role_id, username, password_hash, full_name, email)
                    VALUES (1, 'admin', ?, 'Store Manager', 'admin@coffeeshop.com');
                """;
                try (PreparedStatement ps = conn.prepareStatement(insertAdmin)) {
                    ps.setString(1, adminHash);
                    ps.executeUpdate();
                }

                // Customer: customer / customer123
                String customerHash = PasswordUtils.hashPassword("customer123");
                String insertCust = """
                    INSERT INTO users (role_id, username, password_hash, full_name, email)
                    VALUES (2, 'customer', ?, 'John Doe', 'john.doe@example.com');
                """;
                try (PreparedStatement ps = conn.prepareStatement(insertCust)) {
                    ps.setString(1, customerHash);
                    ps.executeUpdate();
                }

                // Seed Wallets (Customer gets ₹500.00 pre-loaded)
                stmt.execute("""
                    INSERT INTO wallets (user_id, balance) VALUES (1, 0.0), (2, 500.0);
                """);
            }
        }

        // Seed Categories & Menu Items
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM categories")) {
            if (rs.next() && rs.getInt(1) == 0) {
                stmt.execute("""
                    INSERT INTO categories (name, description, display_order) VALUES
                    ('Hot Coffee', 'Freshly brewed artisan hot beverages', 1),
                    ('Cold Brew', 'Refreshing cold-extracted coffees', 2),
                    ('Tea & Specialty', 'Organic teas and matcha beverages', 3),
                    ('Bakery & Pastries', 'Fresh oven-baked pastries and treats', 4);
                """);

                stmt.execute("""
                    INSERT INTO menu_items (category_id, name, description, price, is_available) VALUES
                    (1, 'Espresso Single', 'Bold concentrated single shot espresso', 90.00, 1),
                    (1, 'Cappuccino', 'Rich espresso topped with velvety steamed milk foam', 140.00, 1),
                    (1, 'Caramel Macchiato', 'Espresso poured over vanilla milk with caramel drizzle', 180.00, 1),
                    (1, 'Caffè Americano', 'Smooth espresso diluted with hot filtered water', 110.00, 1),
                    (2, 'Nitro Cold Brew', 'Slow steeped for 18h and infused with nitrogen foam', 190.00, 1),
                    (2, 'Iced Vanilla Latte', 'Chilled espresso, whole milk, and Madagascar vanilla', 170.00, 1),
                    (3, 'Japanese Matcha Latte', 'Ceremonial grade Uji green tea with steamed oat milk', 195.00, 1),
                    (3, 'Earl Grey Supreme', 'Classic black tea flavored with natural Italian bergamot', 120.00, 1),
                    (4, 'Butter Croissant', 'Flaky, golden French laminated pastry', 130.00, 1),
                    (4, 'Blueberry Scone', 'Traditional British scone packed with wild blueberries', 145.00, 1);
                """);

                // Seed Inventory for each menu item
                stmt.execute("""
                    INSERT INTO inventory (item_id, quantity_on_hand, min_threshold) VALUES
                    (1, 45, 15),
                    (2, 38, 10),
                    (3, 25, 10),
                    (4, 50, 15),
                    (5, 18, 8),
                    (6, 30, 10),
                    (7, 12, 5),
                    (8, 40, 10),
                    (9, 6, 8),   -- Low stock trigger demo!
                    (10, 14, 8);
                """);
            }
        }

        // Migrate existing database data from dollars to rupees if needed
        migratePricesAndWalletsToRupees(conn);
    }

    private static void migratePricesAndWalletsToRupees(Connection conn) {
        try (Statement stmt = conn.createStatement()) {
            // Update items with old dollar scale prices (< 20.0) to standard Rupee prices
            stmt.executeUpdate("UPDATE menu_items SET price = 90.00 WHERE item_id = 1 AND price < 20.0");
            stmt.executeUpdate("UPDATE menu_items SET price = 140.00 WHERE item_id = 2 AND price < 20.0");
            stmt.executeUpdate("UPDATE menu_items SET price = 180.00 WHERE item_id = 3 AND price < 20.0");
            stmt.executeUpdate("UPDATE menu_items SET price = 110.00 WHERE item_id = 4 AND price < 20.0");
            stmt.executeUpdate("UPDATE menu_items SET price = 190.00 WHERE item_id = 5 AND price < 20.0");
            stmt.executeUpdate("UPDATE menu_items SET price = 170.00 WHERE item_id = 6 AND price < 20.0");
            stmt.executeUpdate("UPDATE menu_items SET price = 195.00 WHERE item_id = 7 AND price < 20.0");
            stmt.executeUpdate("UPDATE menu_items SET price = 120.00 WHERE item_id = 8 AND price < 20.0");
            stmt.executeUpdate("UPDATE menu_items SET price = 130.00 WHERE item_id = 9 AND price < 20.0");
            stmt.executeUpdate("UPDATE menu_items SET price = 145.00 WHERE item_id = 10 AND price < 20.0");
            stmt.executeUpdate("UPDATE menu_items SET price = price * 25.0 WHERE price < 20.0");

            // Ensure customer wallet has sufficient rupee balance
            stmt.executeUpdate("UPDATE wallets SET balance = balance + 500.0 WHERE user_id = 2 AND balance < 100.0");
        } catch (SQLException e) {
            // Non-critical migration fallback
            System.err.println("Notice: Rupee migration check completed: " + e.getMessage());
        }
    }
}
