package com.coffeeshop.ui;

import com.formdev.flatlaf.FlatClientProperties;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class UITheme {
    // Premium Artisan Coffee Palette
    public static final Color ESPRESSO_BLACK = new Color(0x1B, 0x12, 0x0C); // Header, Deep text
    public static final Color ROAST_MOCHA    = new Color(0x3E, 0x27, 0x23); // Primary brand
    public static final Color COFFEE_BROWN   = new Color(0x5D, 0x40, 0x37); // Buttons, accents
    public static final Color CARAMEL_GOLD   = new Color(0xD7, 0x99, 0x42); // Highlights, active badges
    public static final Color WARM_CREAM     = new Color(0xF8, 0xF5, 0xF0); // Main window canvas
    public static final Color CARD_WHITE     = Color.WHITE;
    public static final Color BORDER_LIGHT   = new Color(0xE6, 0xDF, 0xD5); // Soft border
    public static final Color EMERALD_GREEN  = new Color(0x2E, 0x7D, 0x32); // Success, paid
    public static final Color AMBER_WARNING  = new Color(0xEF, 0x6C, 0x00); // Low stock alert
    public static final Color CRIMSON_RED    = new Color(0xC6, 0x28, 0x28); // Error, remove
    public static final Color TEXT_DARK      = new Color(0x26, 0x1C, 0x14); // High contrast body
    public static final Color TEXT_MUTED     = new Color(0x7A, 0x6E, 0x65); // Secondary notes
    public static final Color SOFT_GOLD_BG   = new Color(0xFF, 0xF8, 0xEE); // Subtle highlight
    public static final Color SOFT_GREEN_BG  = new Color(0xED, 0xF7, 0xED); // Soft green pill
    public static final Color SOFT_AMBER_BG  = new Color(0xFF, 0xF3, 0xE0); // Soft amber pill
    public static final Color SOFT_RED_BG    = new Color(0xFF, 0xEB, 0xEE); // Soft red pill

    // Typography
    public static final Font FONT_BRAND  = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_TITLE  = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BOLD   = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_REGULAR= new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL  = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_PRICE  = new Font("Segoe UI", Font.BOLD, 16);

    // Currency representation: Indian Rupee (₹)
    public static final String CURRENCY = "\u20B9";
    public static final java.text.DecimalFormat MONEY_FORMAT = new java.text.DecimalFormat("\u20B9#,##0.00");

    public static String formatMoney(java.math.BigDecimal amount) {
        if (amount == null) return CURRENCY + "0.00";
        return MONEY_FORMAT.format(amount);
    }

    public static String formatMoney(double amount) {
        return MONEY_FORMAT.format(amount);
    }

    public static JButton createPrimaryButton(String text) {
        return createPrimaryButton(text, null);
    }

    public static JButton createPrimaryButton(String text, Icon icon) {
        JButton btn = new JButton(text, icon);
        btn.setFont(FONT_BOLD);
        btn.setBackground(COFFEE_BROWN);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setIconTextGap(8);
        btn.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_ROUND_RECT);
        btn.putClientProperty(FlatClientProperties.STYLE, "arc: 12; margin: 8,16,8,16;");
        return btn;
    }

    public static JButton createSuccessButton(String text) {
        return createSuccessButton(text, null);
    }

    public static JButton createSuccessButton(String text, Icon icon) {
        JButton btn = new JButton(text, icon);
        btn.setFont(FONT_BOLD);
        btn.setBackground(EMERALD_GREEN);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setIconTextGap(8);
        btn.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_ROUND_RECT);
        btn.putClientProperty(FlatClientProperties.STYLE, "arc: 14; margin: 10,20,10,20;");
        return btn;
    }

    public static JButton createSecondaryButton(String text) {
        return createSecondaryButton(text, null);
    }

    public static JButton createSecondaryButton(String text, Icon icon) {
        JButton btn = new JButton(text, icon);
        btn.setFont(FONT_REGULAR);
        btn.setBackground(Color.WHITE);
        btn.setForeground(TEXT_DARK);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setIconTextGap(8);
        btn.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_ROUND_RECT);
        btn.putClientProperty(FlatClientProperties.STYLE, "arc: 12; margin: 6,14,6,14; borderColor: #D7CCC8;");
        return btn;
    }

    public static JButton createPillButton(String text, boolean active) {
        return createPillButton(text, null, active);
    }

    public static JButton createPillButton(String text, Icon icon, boolean active) {
        JButton btn = new JButton(text, icon);
        btn.setFont(FONT_BOLD);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setIconTextGap(8);
        btn.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_ROUND_RECT);
        if (active) {
            btn.setBackground(ROAST_MOCHA);
            btn.setForeground(Color.WHITE);
            btn.putClientProperty(FlatClientProperties.STYLE, "arc: 20; margin: 6,16,6,16;");
        } else {
            btn.setBackground(CARD_WHITE);
            btn.setForeground(TEXT_DARK);
            btn.putClientProperty(FlatClientProperties.STYLE, "arc: 20; margin: 6,16,6,16; borderColor: #E0D7D0;");
        }
        return btn;
    }

    public static JPanel createCardPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(CARD_WHITE);
        panel.putClientProperty(FlatClientProperties.STYLE, "arc: 16;");
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_LIGHT, 1, true),
            new EmptyBorder(14, 14, 14, 14)
        ));
        return panel;
    }

    /**
     * Crisp, custom-painted pill badge with smooth rounded corners and clean borders.
     */
    public static class PillBadge extends JLabel {
        private Color bgColor;
        private Color borderColor;
        private int cornerRadius = 14;

        public PillBadge(String text, Icon icon, Color fg, Color bg, Color border) {
            super(text, icon, SwingConstants.CENTER);
            this.bgColor = bg;
            this.borderColor = border;
            setForeground(fg);
            setFont(FONT_SMALL);
            setOpaque(false);
            setBorder(new EmptyBorder(4, 10, 4, 10));
            setIconTextGap(6);
        }

        public void updateBadge(String text, Icon icon, Color fg, Color bg, Color border) {
            setText(text);
            setIcon(icon);
            setForeground(fg);
            this.bgColor = bg;
            this.borderColor = border;
            repaint();
        }

        public void setCornerRadius(int r) {
            this.cornerRadius = r;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (bgColor != null) {
                g2.setColor(bgColor);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, cornerRadius, cornerRadius);
            }
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, cornerRadius, cornerRadius);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
