package com.coffeeshop.ui;

import com.coffeeshop.dao.MenuItemDAO;
import com.coffeeshop.dao.OrderDAO;
import com.coffeeshop.model.CartItem;
import com.coffeeshop.model.Category;
import com.coffeeshop.model.MenuItem;
import com.coffeeshop.model.User;
import com.coffeeshop.model.Wallet;
import com.coffeeshop.service.InventoryService;
import com.coffeeshop.service.OrderService;
import com.coffeeshop.service.WalletService;
import com.coffeeshop.util.SessionContext;
import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PosTerminalFrame extends JFrame {
    private final MenuItemDAO menuItemDAO = new MenuItemDAO();
    private final InventoryService inventoryService = new InventoryService();
    private final OrderService orderService = new OrderService();
    private final WalletService walletService = new WalletService();

    private final List<CartItem> cartItems = new ArrayList<>();
    private final DecimalFormat moneyFormat = UITheme.MONEY_FORMAT;

    // UI Components
    private JPanel menuGridPanel;
    private JPanel categoryPillsContainer;
    private JTextField searchField;
    private DefaultTableModel cartTableModel;
    private JLabel subtotalLabel;
    private JLabel taxLabel;
    private JLabel totalLabel;
    private JLabel walletBalanceLabel;
    private JComboBox<String> paymentMethodCombo;
    private int currentCategoryId = -1; // -1 means All Categories

    public PosTerminalFrame() {
        setTitle("Java Aroma Coffee Roasters - Point of Sale Terminal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1240, 800);
        setMinimumSize(new Dimension(1024, 680));
        setLocationRelativeTo(null);

        initComponents();
        loadMenuItems();
        refreshWalletDisplay();
    }

    private void initComponents() {
        JPanel rootPanel = new JPanel(new BorderLayout());
        rootPanel.setBackground(UITheme.WARM_CREAM);

        // 1. TOP APP BAR
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(UITheme.ESPRESSO_BLACK);
        headerPanel.setBorder(new EmptyBorder(12, 22, 12, 22));

        // Brand logo & title
        JPanel brandSection = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        brandSection.setOpaque(false);

        JLabel logoIcon = new JLabel(IconFactory.createCoffeeCupIcon(26, UITheme.CARAMEL_GOLD));

        JPanel brandTitleBlock = new JPanel(new GridLayout(2, 1, 0, 1));
        brandTitleBlock.setOpaque(false);

        JLabel brandTitle = new JLabel("JAVA AROMA POS");
        brandTitle.setFont(UITheme.FONT_BRAND);
        brandTitle.setForeground(Color.WHITE);

        JLabel brandSubtitle = new JLabel("Artisan Coffee & Bakery Register");
        brandSubtitle.setFont(UITheme.FONT_SMALL);
        brandSubtitle.setForeground(new Color(0xD7, 0xCC, 0xC8));

        brandTitleBlock.add(brandTitle);
        brandTitleBlock.add(brandSubtitle);

        UITheme.PillBadge statusBadge = new UITheme.PillBadge(
            "Terminal #01 Online",
            IconFactory.createCheckIcon(12, new Color(0x81, 0xC7, 0x84)),
            new Color(0xA5, 0xD6, 0xA7),
            new Color(0x27, 0x38, 0x25),
            new Color(0x3B, 0x54, 0x38)
        );

        brandSection.add(logoIcon);
        brandSection.add(brandTitleBlock);
        brandSection.add(statusBadge);
        headerPanel.add(brandSection, BorderLayout.WEST);

        // User & Wallet Section
        JPanel userSection = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        userSection.setOpaque(false);

        User currentUser = SessionContext.getInstance().getCurrentUser();
        String name = (currentUser != null) ? currentUser.getFullName() : "Guest";
        String role = (currentUser != null) ? currentUser.getRole().getName() : "Staff";

        UITheme.PillBadge userBadge = new UITheme.PillBadge(
            name + " (" + role + ")",
            IconFactory.createUserIcon(14, Color.WHITE),
            Color.WHITE,
            new Color(0x3E, 0x27, 0x23),
            new Color(0x6D, 0x4C, 0x41)
        );
        userSection.add(userBadge);

        // Wallet Chip
        JPanel walletChip = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        walletChip.setBackground(new Color(0x33, 0x24, 0x1A));
        walletChip.putClientProperty(FlatClientProperties.STYLE, "arc: 14;");
        walletChip.setBorder(new EmptyBorder(2, 10, 2, 8));

        walletBalanceLabel = new JLabel("Wallet: " + UITheme.CURRENCY + "0.00", IconFactory.createWalletIcon(16, UITheme.CARAMEL_GOLD), SwingConstants.LEFT);
        walletBalanceLabel.setFont(UITheme.FONT_BOLD);
        walletBalanceLabel.setForeground(UITheme.CARAMEL_GOLD);
        walletBalanceLabel.setIconTextGap(6);

        JButton topUpBtn = new JButton("+ " + UITheme.CURRENCY + "500");
        topUpBtn.setFont(UITheme.FONT_SMALL);
        topUpBtn.setBackground(UITheme.CARAMEL_GOLD);
        topUpBtn.setForeground(UITheme.ESPRESSO_BLACK);
        topUpBtn.setFocusPainted(false);
        topUpBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        topUpBtn.putClientProperty(FlatClientProperties.STYLE, "arc: 10; margin: 2,8,2,8;");
        topUpBtn.addActionListener(e -> handleWalletTopUp());

        walletChip.add(walletBalanceLabel);
        walletChip.add(topUpBtn);
        userSection.add(walletChip);

        if (SessionContext.getInstance().isAdmin()) {
            JButton adminBtn = UITheme.createPrimaryButton("Back-Office Admin", IconFactory.createFinanceIcon(15, Color.WHITE));
            adminBtn.addActionListener(e -> {
                dispose();
                new AdminDashboardFrame().setVisible(true);
            });
            userSection.add(adminBtn);
        }

        JButton logoutBtn = UITheme.createSecondaryButton("Sign Out", IconFactory.createSignOutIcon(14, UITheme.TEXT_DARK));
        logoutBtn.addActionListener(e -> {
            SessionContext.getInstance().clearSession();
            dispose();
            new LoginFrame().setVisible(true);
        });
        userSection.add(logoutBtn);

        headerPanel.add(userSection, BorderLayout.EAST);
        rootPanel.add(headerPanel, BorderLayout.NORTH);

        // 2. MAIN SPLIT PANE (Catalog Left / Cart Right)
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setResizeWeight(0.68);
        splitPane.setDividerSize(6);
        splitPane.setBorder(null);

        // LEFT CATALOG PANE
        JPanel catalogPanel = new JPanel(new BorderLayout());
        catalogPanel.setBackground(UITheme.WARM_CREAM);

        // Filter and Search Toolbar
        JPanel toolbar = new JPanel(new BorderLayout(12, 10));
        toolbar.setBackground(UITheme.WARM_CREAM);
        toolbar.setBorder(new EmptyBorder(14, 20, 10, 20));

        // Category Pills
        categoryPillsContainer = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        categoryPillsContainer.setOpaque(false);
        buildCategoryPills();
        toolbar.add(categoryPillsContainer, BorderLayout.CENTER);

        // Search Box
        JPanel searchBoxPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        searchBoxPanel.setOpaque(false);

        searchField = new JTextField(15);
        searchField.setFont(UITheme.FONT_REGULAR);
        searchField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Search menu items...");
        searchField.putClientProperty(FlatClientProperties.STYLE, "arc: 14; margin: 4,8,4,8;");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { loadMenuItems(); }
            @Override public void removeUpdate(DocumentEvent e) { loadMenuItems(); }
            @Override public void changedUpdate(DocumentEvent e) { loadMenuItems(); }
        });
        searchBoxPanel.add(new JLabel(IconFactory.createSearchIcon(16, UITheme.TEXT_MUTED)));
        searchBoxPanel.add(searchField);
        toolbar.add(searchBoxPanel, BorderLayout.EAST);

        catalogPanel.add(toolbar, BorderLayout.NORTH);

        // Menu Cards Grid (Scrollable)
        menuGridPanel = new JPanel(new GridLayout(0, 3, 14, 14));
        menuGridPanel.setBackground(UITheme.WARM_CREAM);
        menuGridPanel.setBorder(new EmptyBorder(10, 20, 20, 20));

        JScrollPane menuScroll = new JScrollPane(menuGridPanel);
        menuScroll.setBorder(BorderFactory.createEmptyBorder());
        menuScroll.getVerticalScrollBar().setUnitIncrement(16);
        catalogPanel.add(menuScroll, BorderLayout.CENTER);

        splitPane.setLeftComponent(catalogPanel);

        // RIGHT CART TRAY
        JPanel cartTray = new JPanel(new BorderLayout());
        cartTray.setBackground(UITheme.CARD_WHITE);
        cartTray.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 1, 0, 0, UITheme.BORDER_LIGHT),
            new EmptyBorder(18, 18, 18, 18)
        ));

        // Cart Header
        JPanel cartHeadPanel = new JPanel(new BorderLayout());
        cartHeadPanel.setOpaque(false);

        JPanel cartTitleGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        cartTitleGroup.setOpaque(false);
        cartTitleGroup.add(new JLabel(IconFactory.createCartIcon(18, UITheme.ESPRESSO_BLACK)));
        JLabel cartTitle = new JLabel("ACTIVE ORDER TRAY");
        cartTitle.setFont(UITheme.FONT_TITLE);
        cartTitle.setForeground(UITheme.ESPRESSO_BLACK);
        cartTitleGroup.add(cartTitle);
        cartHeadPanel.add(cartTitleGroup, BorderLayout.WEST);

        JButton clearAllBtn = new JButton("Clear Order");
        clearAllBtn.setFont(UITheme.FONT_SMALL);
        clearAllBtn.setForeground(UITheme.CRIMSON_RED);
        clearAllBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        clearAllBtn.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_BORDERLESS);
        clearAllBtn.addActionListener(e -> clearCart());
        cartHeadPanel.add(clearAllBtn, BorderLayout.EAST);

        cartTray.add(cartHeadPanel, BorderLayout.NORTH);

        // Cart Table
        String[] columns = {"Item", "Price", "Qty", "Subtotal"};
        cartTableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable cartTable = new JTable(cartTableModel);
        cartTable.setFont(UITheme.FONT_REGULAR);
        cartTable.setRowHeight(32);
        cartTable.setShowGrid(false);
        cartTable.setIntercellSpacing(new Dimension(0, 2));
        cartTable.getTableHeader().setFont(UITheme.FONT_BOLD);
        cartTable.setSelectionBackground(new Color(0xEF, 0xE9, 0xE2));
        cartTable.setSelectionForeground(UITheme.TEXT_DARK);

        // Right align Price and Subtotal columns
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        cartTable.getColumnModel().getColumn(1).setCellRenderer(rightRenderer);
        cartTable.getColumnModel().getColumn(3).setCellRenderer(rightRenderer);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        cartTable.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);

        JScrollPane cartScroll = new JScrollPane(cartTable);
        cartScroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_LIGHT, 1, true));

        // Stepper Controls (+1, -1, Remove)
        JPanel cartControlBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 6));
        cartControlBar.setOpaque(false);

        JButton minusBtn = UITheme.createSecondaryButton("− 1");
        minusBtn.addActionListener(e -> modifySelectedItemQty(cartTable, -1));

        JButton plusBtn = UITheme.createSecondaryButton("+ 1");
        plusBtn.addActionListener(e -> modifySelectedItemQty(cartTable, 1));

        JButton removeBtn = UITheme.createSecondaryButton("Remove", IconFactory.createTrashIcon(14, UITheme.CRIMSON_RED));
        removeBtn.setForeground(UITheme.CRIMSON_RED);
        removeBtn.addActionListener(e -> removeSelectedItem(cartTable));

        cartControlBar.add(minusBtn);
        cartControlBar.add(plusBtn);
        cartControlBar.add(removeBtn);

        JPanel cartCenter = new JPanel(new BorderLayout());
        cartCenter.setOpaque(false);
        cartCenter.setBorder(new EmptyBorder(12, 0, 12, 0));
        cartCenter.add(cartScroll, BorderLayout.CENTER);
        cartCenter.add(cartControlBar, BorderLayout.SOUTH);
        cartTray.add(cartCenter, BorderLayout.CENTER);

        // Billing & Checkout Area
        JPanel checkoutContainer = new JPanel();
        checkoutContainer.setLayout(new BoxLayout(checkoutContainer, BoxLayout.Y_AXIS));
        checkoutContainer.setBackground(new Color(0xFA, 0xF8, 0xF5));
        checkoutContainer.putClientProperty(FlatClientProperties.STYLE, "arc: 14;");
        checkoutContainer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_LIGHT, 1, true),
            new EmptyBorder(14, 14, 14, 14)
        ));

        subtotalLabel = new JLabel("Subtotal: " + UITheme.CURRENCY + "0.00");
        subtotalLabel.setFont(UITheme.FONT_REGULAR);
        subtotalLabel.setForeground(UITheme.TEXT_DARK);

        taxLabel = new JLabel("Tax / GST (5%): " + UITheme.CURRENCY + "0.00");
        taxLabel.setFont(UITheme.FONT_SMALL);
        taxLabel.setForeground(UITheme.TEXT_MUTED);

        totalLabel = new JLabel("TOTAL DUE: " + UITheme.CURRENCY + "0.00");
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        totalLabel.setForeground(UITheme.ESPRESSO_BLACK);

        JPanel payMethodRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        payMethodRow.setOpaque(false);
        JLabel payLabel = new JLabel("Tender Method:");
        payLabel.setFont(UITheme.FONT_BOLD);
        paymentMethodCombo = new JComboBox<>(new String[]{"WALLET", "CASH", "CARD"});
        paymentMethodCombo.setFont(UITheme.FONT_REGULAR);
        paymentMethodCombo.putClientProperty(FlatClientProperties.STYLE, "arc: 10;");
        payMethodRow.add(payLabel);
        payMethodRow.add(paymentMethodCombo);

        JButton checkoutBtn = UITheme.createSuccessButton("COMPLETE ORDER & PAY", IconFactory.createCheckIcon(18, Color.WHITE));
        checkoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        checkoutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        checkoutBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        checkoutBtn.addActionListener(e -> processCheckout());

        checkoutContainer.add(subtotalLabel);
        checkoutContainer.add(Box.createVerticalStrut(4));
        checkoutContainer.add(taxLabel);
        checkoutContainer.add(Box.createVerticalStrut(8));
        checkoutContainer.add(new JSeparator());
        checkoutContainer.add(Box.createVerticalStrut(8));
        checkoutContainer.add(totalLabel);
        checkoutContainer.add(Box.createVerticalStrut(10));
        checkoutContainer.add(payMethodRow);
        checkoutContainer.add(Box.createVerticalStrut(12));
        checkoutContainer.add(checkoutBtn);

        cartTray.add(checkoutContainer, BorderLayout.SOUTH);

        splitPane.setRightComponent(cartTray);
        rootPanel.add(splitPane, BorderLayout.CENTER);

        setContentPane(rootPanel);
    }

    private void buildCategoryPills() {
        categoryPillsContainer.removeAll();

        Color allColor = (currentCategoryId == -1) ? Color.WHITE : UITheme.TEXT_DARK;
        JButton allBtn = UITheme.createPillButton("All Items", IconFactory.createGridIcon(14, allColor), currentCategoryId == -1);
        allBtn.addActionListener(e -> { currentCategoryId = -1; buildCategoryPills(); loadMenuItems(); });
        categoryPillsContainer.add(allBtn);

        List<Category> categories = menuItemDAO.getAllCategories();
        for (Category cat : categories) {
            boolean active = (currentCategoryId == cat.getId());
            Color iconColor = active ? Color.WHITE : UITheme.TEXT_DARK;

            Icon catIcon = switch (cat.getName()) {
                case "Hot Coffee" -> IconFactory.createCoffeeCupIcon(14, iconColor);
                case "Cold Brew" -> IconFactory.createColdDrinkIcon(14, iconColor);
                case "Tea & Specialty" -> IconFactory.createTeaIcon(14, iconColor);
                case "Bakery & Pastries" -> IconFactory.createBakeryIcon(14, iconColor);
                default -> IconFactory.createCoffeeCupIcon(14, iconColor);
            };

            JButton catBtn = UITheme.createPillButton(cat.getName(), catIcon, active);
            catBtn.addActionListener(e -> { currentCategoryId = cat.getId(); buildCategoryPills(); loadMenuItems(); });
            categoryPillsContainer.add(catBtn);
        }

        categoryPillsContainer.revalidate();
        categoryPillsContainer.repaint();
    }

    private void loadMenuItems() {
        menuGridPanel.removeAll();
        String query = (searchField != null) ? searchField.getText().trim().toLowerCase() : "";

        List<MenuItem> allItems;
        if (currentCategoryId == -1) {
            allItems = menuItemDAO.getAllMenuItems();
        } else {
            allItems = menuItemDAO.getMenuItemsByCategory(currentCategoryId);
        }

        for (MenuItem item : allItems) {
            if (!query.isEmpty() && !item.getName().toLowerCase().contains(query) && !item.getDescription().toLowerCase().contains(query)) {
                continue;
            }

            int stock = inventoryService.getAvailableStock(item.getId());
            JPanel card = createMenuItemCard(item, stock);
            menuGridPanel.add(card);
        }

        menuGridPanel.revalidate();
        menuGridPanel.repaint();
    }

    private JPanel createMenuItemCard(MenuItem item, int stock) {
        JPanel card = UITheme.createCardPanel();
        card.setLayout(new BorderLayout(8, 8));

        // Category Icon & Color
        Icon catIcon = switch (item.getCategoryId()) {
            case 1 -> IconFactory.createCoffeeCupIcon(16, UITheme.ROAST_MOCHA);
            case 2 -> IconFactory.createColdDrinkIcon(16, new Color(0x02, 0x77, 0xBD));
            case 3 -> IconFactory.createTeaIcon(16, new Color(0x38, 0x8E, 0x3C));
            case 4 -> IconFactory.createBakeryIcon(16, new Color(0xE6, 0x51, 0x00));
            default -> IconFactory.createCoffeeCupIcon(16, UITheme.ROAST_MOCHA);
        };

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);

        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        titlePanel.setOpaque(false);
        titlePanel.add(new JLabel(catIcon));
        JLabel nameLabel = new JLabel(item.getName());
        nameLabel.setFont(UITheme.FONT_TITLE);
        nameLabel.setForeground(UITheme.ESPRESSO_BLACK);
        titlePanel.add(nameLabel);
        topRow.add(titlePanel, BorderLayout.WEST);

        JLabel priceTag = new JLabel(moneyFormat.format(item.getPrice()));
        priceTag.setFont(UITheme.FONT_PRICE);
        priceTag.setForeground(UITheme.CARAMEL_GOLD);
        topRow.add(priceTag, BorderLayout.EAST);

        card.add(topRow, BorderLayout.NORTH);

        // Body Description & Stock Badge
        JPanel bodyPanel = new JPanel();
        bodyPanel.setLayout(new BoxLayout(bodyPanel, BoxLayout.Y_AXIS));
        bodyPanel.setOpaque(false);

        JLabel descLabel = new JLabel("<html><body style='width: 175px; color: #6D4C41; font-size: 11px;'>" + item.getDescription() + "</body></html>");

        UITheme.PillBadge stockBadge;
        if (stock <= 0) {
            stockBadge = new UITheme.PillBadge("OUT OF STOCK", IconFactory.createAlertIcon(11, UITheme.CRIMSON_RED), UITheme.CRIMSON_RED, UITheme.SOFT_RED_BG, new Color(0xEF, 0x9A, 0x9A));
        } else if (stock <= 8) {
            stockBadge = new UITheme.PillBadge("LOW STOCK (" + stock + " left)", IconFactory.createAlertIcon(11, UITheme.AMBER_WARNING), UITheme.AMBER_WARNING, UITheme.SOFT_AMBER_BG, new Color(0xFF, 0xCC, 0x80));
        } else {
            stockBadge = new UITheme.PillBadge("In Stock (" + stock + ")", IconFactory.createCheckIcon(11, UITheme.EMERALD_GREEN), UITheme.EMERALD_GREEN, UITheme.SOFT_GREEN_BG, new Color(0xA5, 0xD6, 0xA7));
        }

        bodyPanel.add(Box.createVerticalStrut(4));
        bodyPanel.add(descLabel);
        bodyPanel.add(Box.createVerticalStrut(8));
        bodyPanel.add(stockBadge);

        card.add(bodyPanel, BorderLayout.CENTER);

        // Action Button
        JButton addBtn = UITheme.createPrimaryButton("Add to Order", IconFactory.createPlusIcon(14, Color.WHITE));
        addBtn.setEnabled(stock > 0);
        addBtn.addActionListener(e -> addItemToCart(item, stock));
        card.add(addBtn, BorderLayout.SOUTH);

        return card;
    }

    private void addItemToCart(MenuItem item, int maxStock) {
        for (CartItem ci : cartItems) {
            if (ci.getMenuItem().getId() == item.getId()) {
                if (ci.getQuantity() + 1 > maxStock) {
                    JOptionPane.showMessageDialog(this, "Stock threshold reached. Only " + maxStock + " units available in inventory.", "Stock Notice", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                ci.increment(1);
                refreshCartTable();
                return;
            }
        }
        cartItems.add(new CartItem(item, 1));
        refreshCartTable();
    }

    private void modifySelectedItemQty(JTable table, int delta) {
        int row = table.getSelectedRow();
        if (row < 0 || row >= cartItems.size()) return;

        CartItem item = cartItems.get(row);
        int newQty = item.getQuantity() + delta;
        int stock = inventoryService.getAvailableStock(item.getMenuItem().getId());

        if (newQty <= 0) {
            cartItems.remove(row);
        } else if (newQty > stock) {
            JOptionPane.showMessageDialog(this, "Cannot exceed available stock of " + stock + " units.", "Inventory Limit", JOptionPane.WARNING_MESSAGE);
            return;
        } else {
            item.setQuantity(newQty);
        }
        refreshCartTable();
    }

    private void removeSelectedItem(JTable table) {
        int row = table.getSelectedRow();
        if (row >= 0 && row < cartItems.size()) {
            cartItems.remove(row);
            refreshCartTable();
        }
    }

    private void clearCart() {
        cartItems.clear();
        refreshCartTable();
    }

    private void refreshCartTable() {
        cartTableModel.setRowCount(0);
        BigDecimal subtotal = BigDecimal.ZERO;

        for (CartItem ci : cartItems) {
            subtotal = subtotal.add(ci.getSubtotal());
            cartTableModel.addRow(new Object[]{
                ci.getMenuItem().getName(),
                moneyFormat.format(ci.getMenuItem().getPrice()),
                ci.getQuantity(),
                moneyFormat.format(ci.getSubtotal())
            });
        }

        BigDecimal tax = subtotal.multiply(BigDecimal.valueOf(0.05)).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = subtotal.add(tax);

        subtotalLabel.setText("Subtotal: " + moneyFormat.format(subtotal));
        taxLabel.setText("Tax / GST (5%): " + moneyFormat.format(tax));
        totalLabel.setText("TOTAL DUE: " + moneyFormat.format(total));
    }

    private void processCheckout() {
        if (cartItems.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Your cart is currently empty. Please select menu items.", "Cart Empty", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        BigDecimal subtotal = BigDecimal.ZERO;
        for (CartItem ci : cartItems) {
            subtotal = subtotal.add(ci.getSubtotal());
        }
        BigDecimal tax = subtotal.multiply(BigDecimal.valueOf(0.05)).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = subtotal.add(tax);

        String paymentMethod = (String) paymentMethodCombo.getSelectedItem();
        User currentUser = SessionContext.getInstance().getCurrentUser();
        int userId = (currentUser != null) ? currentUser.getId() : 1;

        OrderDAO.CheckoutResult result = orderService.checkout(userId, cartItems, subtotal, tax, total, paymentMethod);

        if (result.success) {
            showReceiptModal(result.orderId, total, paymentMethod);
            cartItems.clear();
            refreshCartTable();
            loadMenuItems();
            refreshWalletDisplay();
        } else {
            JOptionPane.showMessageDialog(this, result.message, "Transaction Declined", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showReceiptModal(int orderId, BigDecimal total, String paymentMethod) {
        User currentUser = SessionContext.getInstance().getCurrentUser();
        String operatorName = (currentUser != null) ? currentUser.getFullName() : "Store Associate";

        StringBuilder receipt = new StringBuilder();
        receipt.append("=========================================\n");
        receipt.append("       JAVA AROMA ARTISAN CAFE           \n");
        receipt.append("          104 Roast Boulevard            \n");
        receipt.append("=========================================\n");
        receipt.append("ORDER RECEIPT #: ").append(orderId).append("\n");
        receipt.append("DATE / TIME:    ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("\n");
        receipt.append("OPERATOR:       ").append(operatorName).append("\n");
        receipt.append("-----------------------------------------\n");
        receipt.append(String.format("%-22s %3s %12s\n", "Item", "Qty", "Subtotal"));
        receipt.append("-----------------------------------------\n");

        for (CartItem ci : cartItems) {
            receipt.append(String.format("%-22s %3d %12s\n",
                ci.getMenuItem().getName(),
                ci.getQuantity(),
                moneyFormat.format(ci.getSubtotal())
            ));
        }

        receipt.append("-----------------------------------------\n");
        receipt.append(String.format("%-26s %12s\n", "Total Settled:", moneyFormat.format(total)));
        receipt.append(String.format("%-26s %12s\n", "Tender Method:", paymentMethod));
        receipt.append("STATUS: PAID & COMPLETED\n");
        receipt.append("=========================================\n");
        receipt.append("          THANK YOU FOR YOUR VISIT!      \n");
        receipt.append("=========================================\n");

        JTextArea textArea = new JTextArea(receipt.toString());
        textArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        textArea.setEditable(false);
        textArea.setBackground(new Color(0xFF, 0xFD, 0xF9));
        textArea.setBorder(new EmptyBorder(12, 12, 12, 12));

        JScrollPane scroll = new JScrollPane(textArea);
        scroll.setPreferredSize(new Dimension(400, 440));

        JOptionPane.showMessageDialog(this, scroll, "Official Digital Receipt - Order #" + orderId, JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleWalletTopUp() {
        User user = SessionContext.getInstance().getCurrentUser();
        if (user == null) return;

        boolean ok = walletService.topUp(user.getId(), BigDecimal.valueOf(500.00));
        if (ok) {
            JOptionPane.showMessageDialog(this, "Successfully added " + UITheme.CURRENCY + "500.00 to your digital wallet balance!", "Wallet Recharged", JOptionPane.INFORMATION_MESSAGE);
            refreshWalletDisplay();
        }
    }

    private void refreshWalletDisplay() {
        User user = SessionContext.getInstance().getCurrentUser();
        if (user == null) return;

        Optional<Wallet> w = walletService.getWallet(user.getId());
        if (w.isPresent()) {
            walletBalanceLabel.setText("Wallet: " + moneyFormat.format(w.get().getBalance()));
        }
    }
}
