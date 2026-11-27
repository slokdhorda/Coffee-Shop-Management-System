package com.coffeeshop.ui;

import com.coffeeshop.service.AuthService;
import com.coffeeshop.util.SessionContext;
import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final AuthService authService = new AuthService();
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel statusLabel;

    public LoginFrame() {
        setTitle("Java Aroma Cafe - Operator Sign-In");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(520, 640);
        setLocationRelativeTo(null);
        setResizable(false);

        initComponents();
    }

    private void initComponents() {
        JPanel rootPanel = new JPanel(new BorderLayout());
        rootPanel.setBackground(UITheme.WARM_CREAM);

        // TOP HERO BRANDING BANNER
        JPanel heroPanel = new JPanel();
        heroPanel.setBackground(UITheme.ESPRESSO_BLACK);
        heroPanel.setLayout(new BoxLayout(heroPanel, BoxLayout.Y_AXIS));
        heroPanel.setBorder(new EmptyBorder(32, 24, 28, 24));

        JLabel iconLabel = new JLabel(IconFactory.createCoffeeCupIcon(46, UITheme.CARAMEL_GOLD));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel brandLabel = new JLabel("JAVA AROMA COFFEE ROASTERS");
        brandLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        brandLabel.setForeground(Color.WHITE);
        brandLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subLabel = new JLabel("Artisan Point-of-Sale & Back-Office Suite");
        subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subLabel.setForeground(new Color(0xD7, 0xCC, 0xC8));
        subLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        heroPanel.add(iconLabel);
        heroPanel.add(Box.createVerticalStrut(10));
        heroPanel.add(brandLabel);
        heroPanel.add(Box.createVerticalStrut(4));
        heroPanel.add(subLabel);

        rootPanel.add(heroPanel, BorderLayout.NORTH);

        // CENTER LOGIN CARD
        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setOpaque(false);
        centerWrapper.setBorder(new EmptyBorder(16, 30, 16, 30));

        JPanel cardPanel = UITheme.createCardPanel();
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setPreferredSize(new Dimension(420, 380));

        JLabel cardHeader = new JLabel("Terminal Authentication");
        cardHeader.setFont(UITheme.FONT_TITLE);
        cardHeader.setForeground(UITheme.ESPRESSO_BLACK);
        cardHeader.setAlignmentX(Component.CENTER_ALIGNMENT);
        cardPanel.add(cardHeader);

        JLabel cardSub = new JLabel("Select a 1-click demo profile or enter credentials:");
        cardSub.setFont(UITheme.FONT_SMALL);
        cardSub.setForeground(UITheme.TEXT_MUTED);
        cardSub.setAlignmentX(Component.CENTER_ALIGNMENT);
        cardPanel.add(cardSub);

        cardPanel.add(Box.createVerticalStrut(14));

        // Quick Role Buttons
        JPanel roleBar = new JPanel(new GridLayout(1, 2, 12, 0));
        roleBar.setOpaque(false);

        JButton adminPill = UITheme.createSecondaryButton("Store Manager", IconFactory.createUserIcon(14, UITheme.COFFEE_BROWN));
        adminPill.setFont(UITheme.FONT_BOLD);
        adminPill.addActionListener(e -> {
            usernameField.setText("admin");
            passwordField.setText("admin123");
            statusLabel.setText("Selected profile: Store Manager (admin)");
            statusLabel.setForeground(UITheme.COFFEE_BROWN);
        });

        JButton custPill = UITheme.createSecondaryButton("Customer / POS", IconFactory.createUserIcon(14, UITheme.COFFEE_BROWN));
        custPill.setFont(UITheme.FONT_BOLD);
        custPill.addActionListener(e -> {
            usernameField.setText("customer");
            passwordField.setText("customer123");
            statusLabel.setText("Selected profile: Customer (customer)");
            statusLabel.setForeground(UITheme.COFFEE_BROWN);
        });

        roleBar.add(adminPill);
        roleBar.add(custPill);
        cardPanel.add(roleBar);

        cardPanel.add(Box.createVerticalStrut(16));

        // Username Field
        JLabel userLbl = new JLabel("Username / ID");
        userLbl.setFont(UITheme.FONT_BOLD);
        userLbl.setForeground(UITheme.TEXT_DARK);
        userLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardPanel.add(userLbl);

        cardPanel.add(Box.createVerticalStrut(4));

        usernameField = new JTextField();
        usernameField.setFont(UITheme.FONT_REGULAR);
        usernameField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "e.g. admin or customer");
        usernameField.putClientProperty(FlatClientProperties.STYLE, "arc: 10; margin: 6,10,6,10;");
        cardPanel.add(usernameField);

        cardPanel.add(Box.createVerticalStrut(10));

        // Password Field
        JLabel passLbl = new JLabel("Password");
        passLbl.setFont(UITheme.FONT_BOLD);
        passLbl.setForeground(UITheme.TEXT_DARK);
        passLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardPanel.add(passLbl);

        cardPanel.add(Box.createVerticalStrut(4));

        passwordField = new JPasswordField();
        passwordField.setFont(UITheme.FONT_REGULAR);
        passwordField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter your password");
        passwordField.putClientProperty(FlatClientProperties.STYLE, "arc: 10; margin: 6,10,6,10;");
        cardPanel.add(passwordField);

        cardPanel.add(Box.createVerticalStrut(6));

        statusLabel = new JLabel(" ");
        statusLabel.setFont(UITheme.FONT_SMALL);
        statusLabel.setForeground(UITheme.CRIMSON_RED);
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        cardPanel.add(statusLabel);

        cardPanel.add(Box.createVerticalStrut(8));

        // Sign In Button
        JButton signInBtn = UITheme.createPrimaryButton("Sign In to Register", IconFactory.createCheckIcon(16, Color.WHITE));
        signInBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        signInBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        signInBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        signInBtn.addActionListener(e -> performLogin());
        cardPanel.add(signInBtn);

        centerWrapper.add(cardPanel);
        rootPanel.add(centerWrapper, BorderLayout.CENTER);

        // FOOTER
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footer.setOpaque(false);
        JLabel footerLabel = new JLabel("Java Aroma POS • Embedded SQLite Edition • Modern Vector Interface");
        footerLabel.setFont(UITheme.FONT_SMALL);
        footerLabel.setForeground(UITheme.TEXT_MUTED);
        footer.add(footerLabel);
        rootPanel.add(footer, BorderLayout.SOUTH);

        setContentPane(rootPanel);
        getRootPane().setDefaultButton(signInBtn);
    }

    private void performLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Please enter username and password.");
            statusLabel.setForeground(UITheme.CRIMSON_RED);
            return;
        }

        statusLabel.setText("Authenticating credentials...");
        statusLabel.setForeground(UITheme.COFFEE_BROWN);

        boolean success = authService.login(username, password);
        if (success) {
            dispose();
            if (SessionContext.getInstance().isAdmin()) {
                new AdminDashboardFrame().setVisible(true);
            } else {
                new PosTerminalFrame().setVisible(true);
            }
        } else {
            statusLabel.setText("Invalid credentials. Use Quick Profile buttons above.");
            statusLabel.setForeground(UITheme.CRIMSON_RED);
        }
    }
}
