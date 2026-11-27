package com.coffeeshop.model;

import java.time.LocalDateTime;

public class Inventory {
    private int id;
    private int menuItemId;
    private String menuItemName;
    private int quantityOnHand;
    private int minThreshold;
    private LocalDateTime lastRestocked;

    public Inventory(int id, int menuItemId, String menuItemName, int quantityOnHand, int minThreshold, LocalDateTime lastRestocked) {
        this.id = id;
        this.menuItemId = menuItemId;
        this.menuItemName = menuItemName;
        this.quantityOnHand = quantityOnHand;
        this.minThreshold = minThreshold;
        this.lastRestocked = lastRestocked;
    }

    public int getId() { return id; }
    public int getMenuItemId() { return menuItemId; }
    public String getMenuItemName() { return menuItemName; }
    public int getQuantityOnHand() { return quantityOnHand; }
    public int getMinThreshold() { return minThreshold; }
    public LocalDateTime getLastRestocked() { return lastRestocked; }

    public boolean isLowStock() {
        return quantityOnHand <= minThreshold;
    }

    public void setQuantityOnHand(int quantityOnHand) {
        this.quantityOnHand = quantityOnHand;
    }
}
