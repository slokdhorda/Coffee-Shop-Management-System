package com.coffeeshop.model;

import java.math.BigDecimal;

public class MenuItem {
    private int id;
    private int categoryId;
    private String name;
    private String description;
    private BigDecimal price;
    private boolean available;

    public MenuItem(int id, int categoryId, String name, String description, BigDecimal price, boolean available) {
        this.id = id;
        this.categoryId = categoryId;
        this.name = name;
        this.description = description;
        this.price = price;
        this.available = available;
    }

    public int getId() { return id; }
    public int getCategoryId() { return categoryId; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public BigDecimal getPrice() { return price; }
    public boolean isAvailable() { return available; }

    public void setPrice(BigDecimal price) { this.price = price; }
    public void setAvailable(boolean available) { this.available = available; }

    @Override
    public String toString() { return name + " (\u20B9" + price + ")"; }
}
