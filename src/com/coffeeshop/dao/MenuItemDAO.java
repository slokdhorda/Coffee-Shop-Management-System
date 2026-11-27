package com.coffeeshop.dao;

import com.coffeeshop.model.Category;
import com.coffeeshop.model.MenuItem;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class MenuItemDAO {

    public List<Category> getAllCategories() {
        List<Category> list = new ArrayList<>();
        String sql = "SELECT category_id, name, description FROM categories ORDER BY display_order ASC, name ASC";

        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new Category(
                    rs.getInt("category_id"),
                    rs.getString("name"),
                    rs.getString("description")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<MenuItem> getAllMenuItems() {
        List<MenuItem> list = new ArrayList<>();
        String sql = "SELECT item_id, category_id, name, description, price, is_available FROM menu_items ORDER BY name ASC";

        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new MenuItem(
                    rs.getInt("item_id"),
                    rs.getInt("category_id"),
                    rs.getString("name"),
                    rs.getString("description"),
                    BigDecimal.valueOf(rs.getDouble("price")),
                    rs.getInt("is_available") == 1
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<MenuItem> getMenuItemsByCategory(int categoryId) {
        List<MenuItem> list = new ArrayList<>();
        String sql = "SELECT item_id, category_id, name, description, price, is_available FROM menu_items WHERE category_id = ? ORDER BY name ASC";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, categoryId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new MenuItem(
                        rs.getInt("item_id"),
                        rs.getInt("category_id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        BigDecimal.valueOf(rs.getDouble("price")),
                        rs.getInt("is_available") == 1
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean addMenuItem(int categoryId, String name, String description, BigDecimal price, int initialStock) {
        String insertItemSql = "INSERT INTO menu_items (category_id, name, description, price, is_available) VALUES (?, ?, ?, ?, 1)";
        String insertInvSql = "INSERT INTO inventory (item_id, quantity_on_hand, min_threshold) VALUES (?, ?, 10)";

        try (Connection conn = DatabaseManager.getConnection()) {
            conn.setAutoCommit(false);
            int newId;
            try (PreparedStatement ps = conn.prepareStatement(insertItemSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, categoryId);
                ps.setString(2, name);
                ps.setString(3, description);
                ps.setDouble(4, price.doubleValue());
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        newId = rs.getInt(1);
                    } else {
                        conn.rollback();
                        return false;
                    }
                }
            }

            try (PreparedStatement invPs = conn.prepareStatement(insertInvSql)) {
                invPs.setInt(1, newId);
                invPs.setInt(2, initialStock);
                invPs.executeUpdate();
            }

            conn.commit();
            conn.setAutoCommit(true);
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
