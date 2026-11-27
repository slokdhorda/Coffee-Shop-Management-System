package com.coffeeshop.dao;

import com.coffeeshop.model.Inventory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class InventoryDAO {

    public List<Inventory> getAllInventory() {
        List<Inventory> list = new ArrayList<>();
        String sql = """
            SELECT inv.inventory_id, inv.item_id, m.name as item_name,
                   inv.quantity_on_hand, inv.min_threshold, inv.last_restocked
            FROM inventory inv
            JOIN menu_items m ON inv.item_id = m.item_id
            ORDER BY inv.quantity_on_hand ASC
        """;

        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new Inventory(
                    rs.getInt("inventory_id"),
                    rs.getInt("item_id"),
                    rs.getString("item_name"),
                    rs.getInt("quantity_on_hand"),
                    rs.getInt("min_threshold"),
                    LocalDateTime.now()
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean restockItem(int itemId, int additionalQty) {
        String sql = """
            UPDATE inventory
            SET quantity_on_hand = quantity_on_hand + ?,
                last_restocked = CURRENT_TIMESTAMP
            WHERE item_id = ?
        """;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, additionalQty);
            stmt.setInt(2, itemId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public int getStock(int itemId) {
        String sql = "SELECT quantity_on_hand FROM inventory WHERE item_id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, itemId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("quantity_on_hand");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}
