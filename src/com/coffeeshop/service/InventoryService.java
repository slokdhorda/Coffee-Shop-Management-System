package com.coffeeshop.service;

import com.coffeeshop.dao.InventoryDAO;
import com.coffeeshop.model.Inventory;

import java.util.List;

public class InventoryService {
    private final InventoryDAO inventoryDAO = new InventoryDAO();

    public List<Inventory> getAllInventory() {
        return inventoryDAO.getAllInventory();
    }

    public boolean restockItem(int itemId, int quantity) {
        if (quantity <= 0) return false;
        return inventoryDAO.restockItem(itemId, quantity);
    }

    public int getAvailableStock(int itemId) {
        return inventoryDAO.getStock(itemId);
    }
}
