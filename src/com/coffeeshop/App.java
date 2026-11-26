package com.coffeeshop;

import com.coffeeshop.dao.DatabaseManager;
import com.coffeeshop.ui.LoginFrame;
import com.coffeeshop.ui.UITheme;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import java.awt.*;

public class App {
    public static void main(String[] args) {
        // 1. Setup FlatLaf modern UI look-and-feel
        try {
            FlatLightLaf.setup();
            
            // Customize global FlatLaf colors to fit the Artisan Coffee Aesthetic
            UIManager.put("Button.arc", 12);
            UIManager.put("Component.arc", 12);
            UIManager.put("TextComponent.arc", 10);
            UIManager.put("ScrollBar.thumbArc", 10);
            UIManager.put("ScrollBar.width", 10);
            UIManager.put("TabbedPane.font", UITheme.FONT_HEADER);
            UIManager.put("TabbedPane.selectedBackground", UITheme.ROAST_MOCHA);
            UIManager.put("TabbedPane.selectedForeground", Color.WHITE);
            UIManager.put("TabbedPane.underlineColor", UITheme.CARAMEL_GOLD);
            UIManager.put("TabbedPane.tabInsets", new Insets(10, 20, 10, 20));
            UIManager.put("TabbedPane.tabHeight", 40);
            UIManager.put("TableHeader.font", UITheme.FONT_BOLD);
            UIManager.put("TableHeader.background", new Color(0xEF, 0xE9, 0xE2));
            UIManager.put("TableHeader.height", 36);
            UIManager.put("Table.selectionBackground", new Color(0xEB, 0xE3, 0xD8));
            UIManager.put("Table.selectionForeground", UITheme.TEXT_DARK);
            UIManager.put("Table.rowHeight", 34);
        } catch (Exception e) {
            System.err.println("Note: Using system look and feel as fallback: " + e.getMessage());
        }

        // 2. Bootstrap database schema and seed data
        System.out.println("Initializing Java Aroma Coffee Shop POS Database...");
        DatabaseManager.initializeDatabase();

        // 3. Launch UI on Swing Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}
