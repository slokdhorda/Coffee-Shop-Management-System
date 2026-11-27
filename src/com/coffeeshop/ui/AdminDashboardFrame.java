package com.coffeeshop.ui;

import com.coffeeshop.dao.MenuItemDAO;
import com.coffeeshop.dao.OrderDAO;
import com.coffeeshop.model.Category;
import com.coffeeshop.model.Inventory;
import com.coffeeshop.model.MenuItem;
import com.coffeeshop.model.Order;
import com.coffeeshop.model.User;
import com.coffeeshop.service.InventoryService;
import com.coffeeshop.service.OrderService;
import com.coffeeshop.util.SessionContext;
import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public class AdminDashboardFrame extends JFrame {
    private final InventoryService inventoryService = new InventoryService();
    private final MenuItemDAO menuItemDAO = new MenuItemDAO();
    private final OrderService orderService = new OrderService();
    private final DecimalFormat moneyFormat = UITheme.MONEY_FORMAT;

    private DefaultTableModel inventoryTableModel;
    private DefaultTableModel menuTableModel;
    private DefaultTableModel ordersTableModel;
    private JTable ordersTable;

    // Filter caches for Inventory
    private List<Inventory> cachedInventory = new ArrayList<>();
    private JTextField inventorySearchField;
    private boolean filterLowStockOnly = false;
    private JButton filterAllBtn;
    private JButton filterLowBtn;

    // Orders Feed & Real-Time Sync
    private List<Order> cachedOrders = new ArrayList<>();
    private List<Order> displayedOrders = new ArrayList<>();
    private String orderPeriodFilter = "ALL"; // "ALL", "TODAY", "MONTH"
    private JTextField ordersSearchField;
    private JButton filterAllOrdersBtn;
    private JButton filterTodayOrdersBtn;
    private JButton filterMonthOrdersBtn;
    private UITheme.PillBadge ordersSummaryBadge;
    private Timer autoRefreshTimer;
    private OrderDAO.OrderListener orderListener;

    // Inventory KPI Labels
    private JLabel kpiTotalItemsLabel;
    private JLabel kpiLowStockLabel;
    private JLabel kpiTotalUnitsLabel;
    private JLabel kpiLowStockSubtext;

    // Sales & Orders KPI Labels (Today, Month, All-Time, Avg)
    private JLabel kpiTodaySalesLabel;
    private JLabel kpiTodayOrdersLabel;
    private JLabel kpiMonthSalesLabel;
    private JLabel kpiMonthOrdersLabel;
    private JLabel kpiRevenueLabel;
    private JLabel kpiOrderCountLabel;
    private JLabel kpiAvgTicketLabel;
    private JLabel kpiAvgTicketSubtext;

    public AdminDashboardFrame() {
        setTitle("Java Aroma - Back-Office Administration & Inventory Management");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1260, 840);
        setMinimumSize(new Dimension(1080, 700));
        setLocationRelativeTo(null);

        initComponents();
        loadAllData();
        setupRealTimeSync();
    }

    private void setupRealTimeSync() {
        // Instant event listener callback when checkout completes
        orderListener = orderId -> SwingUtilities.invokeLater(() -> {
            loadOrdersDataSilently();
            loadInventoryData();
        });
        OrderService.addOrderListener(orderListener);

        // 4-second background poller for seamless background synchronization
        autoRefreshTimer = new Timer(4000, e -> loadOrdersDataSilently());
        autoRefreshTimer.start();
    }

    @Override
    public void dispose() {
        if (autoRefreshTimer != null) {
            autoRefreshTimer.stop();
        }
        if (orderListener != null) {
            OrderService.removeOrderListener(orderListener);
        }
        super.dispose();
    }

    private void initComponents() {
        JPanel rootPanel = new JPanel(new BorderLayout());
        rootPanel.setBackground(UITheme.WARM_CREAM);

        // TOP APP BAR (Espresso header)
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(UITheme.ESPRESSO_BLACK);
        headerPanel.setBorder(new EmptyBorder(14, 24, 14, 24));

        // Brand on left
        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        brandPanel.setOpaque(false);

        JLabel logoLabel = new JLabel(IconFactory.createCoffeeCupIcon(26, UITheme.CARAMEL_GOLD));
        
        JPanel titleGroup = new JPanel(new GridLayout(2, 1, 0, 2));
        titleGroup.setOpaque(false);
        JLabel titleLabel = new JLabel("JAVA AROMA BACK-OFFICE SUITE");
        titleLabel.setFont(UITheme.FONT_BRAND);
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("Enterprise Inventory, Live POS Orders & Analytics (" + UITheme.CURRENCY + ")");
        subtitleLabel.setFont(UITheme.FONT_SMALL);
        subtitleLabel.setForeground(new Color(0xD7, 0xCC, 0xC8));

        titleGroup.add(titleLabel);
        titleGroup.add(subtitleLabel);

        brandPanel.add(logoLabel);
        brandPanel.add(titleGroup);
        headerPanel.add(brandPanel, BorderLayout.WEST);

        // Right Navigation Actions
        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        navPanel.setOpaque(false);

        User currentUser = SessionContext.getInstance().getCurrentUser();
        String userName = (currentUser != null) ? currentUser.getFullName() : "Store Manager";

        UITheme.PillBadge managerBadge = new UITheme.PillBadge(
            userName + " (Admin)",
            IconFactory.createUserIcon(14, Color.WHITE),
            Color.WHITE,
            new Color(0x3E, 0x27, 0x23),
            new Color(0x6D, 0x4C, 0x41)
        );
        navPanel.add(managerBadge);

        JButton posViewBtn = UITheme.createPrimaryButton("Open POS Terminal", IconFactory.createPosTerminalIcon(16, Color.WHITE));
        posViewBtn.addActionListener(e -> {
            dispose();
            new PosTerminalFrame().setVisible(true);
        });
        navPanel.add(posViewBtn);

        JButton logoutBtn = UITheme.createSecondaryButton("Sign Out", IconFactory.createSignOutIcon(15, UITheme.TEXT_DARK));
        logoutBtn.addActionListener(e -> {
            SessionContext.getInstance().clearSession();
            dispose();
            new LoginFrame().setVisible(true);
        });
        navPanel.add(logoutBtn);

        headerPanel.add(navPanel, BorderLayout.EAST);
        rootPanel.add(headerPanel, BorderLayout.NORTH);

        // TABBED PANE
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(UITheme.FONT_HEADER);
        tabbedPane.putClientProperty(FlatClientProperties.STYLE, "tabInsets: 10,22,10,22;");

        tabbedPane.addTab("Inventory & Stock Audit", IconFactory.createBoxIcon(18, UITheme.CARAMEL_GOLD), createInventoryTab());
        tabbedPane.addTab("Menu Catalog & Pricing", IconFactory.createMenuIcon(18, UITheme.CARAMEL_GOLD), createMenuCatalogTab());
        tabbedPane.addTab("Financial Sales & Live Order Feed", IconFactory.createFinanceIcon(18, UITheme.CARAMEL_GOLD), createOrdersTab());

        rootPanel.add(tabbedPane, BorderLayout.CENTER);
        setContentPane(rootPanel);
    }

    private JPanel createInventoryTab() {
        JPanel panel = new JPanel(new BorderLayout(14, 14));
        panel.setBackground(UITheme.WARM_CREAM);
        panel.setBorder(new EmptyBorder(18, 22, 18, 22));

        // 1. TOP HEADER & KPI CARDS SECTION
        JPanel headerSection = new JPanel(new BorderLayout(0, 14));
        headerSection.setOpaque(false);

        // Section Title & Status Strip
        JPanel titleStrip = new JPanel(new BorderLayout());
        titleStrip.setOpaque(false);

        JPanel titleBlock = new JPanel(new GridLayout(2, 1, 0, 2));
        titleBlock.setOpaque(false);
        JLabel tabTitle = new JLabel("Inventory & Live Warehouse Audit");
        tabTitle.setFont(UITheme.FONT_TITLE);
        tabTitle.setForeground(UITheme.ESPRESSO_BLACK);

        JLabel tabDesc = new JLabel("Track stock levels, monitor reorder thresholds, and perform instant restocking.");
        tabDesc.setFont(UITheme.FONT_REGULAR);
        tabDesc.setForeground(UITheme.TEXT_MUTED);

        titleBlock.add(tabTitle);
        titleBlock.add(tabDesc);
        titleStrip.add(titleBlock, BorderLayout.CENTER);

        UITheme.PillBadge auditBadge = new UITheme.PillBadge(
            "Audit Engine Synchronized",
            IconFactory.createCheckIcon(14, UITheme.EMERALD_GREEN),
            UITheme.EMERALD_GREEN,
            UITheme.SOFT_GREEN_BG,
            new Color(0xC8, 0xE6, 0xC9)
        );
        titleStrip.add(auditBadge, BorderLayout.EAST);
        headerSection.add(titleStrip, BorderLayout.NORTH);

        // 3 Modern KPI Cards
        JPanel kpiRow = new JPanel(new GridLayout(1, 3, 16, 0));
        kpiRow.setOpaque(false);

        kpiTotalItemsLabel = new JLabel("10 Products");
        kpiLowStockLabel = new JLabel("0 Alerts");
        kpiTotalUnitsLabel = new JLabel("0 Units");
        kpiLowStockSubtext = new JLabel("Stock levels healthy");

        kpiRow.add(createModernKpiCard(
            "Tracked Offerings",
            kpiTotalItemsLabel,
            "Active catalog items",
            IconFactory.createMenuIcon(24, UITheme.COFFEE_BROWN),
            UITheme.COFFEE_BROWN,
            new Color(0xF3, 0xEE, 0xE9)
        ));

        kpiRow.add(createModernKpiCard(
            "Low-Stock Alerts",
            kpiLowStockLabel,
            "Reorder threshold active",
            IconFactory.createAlertIcon(24, UITheme.AMBER_WARNING),
            UITheme.AMBER_WARNING,
            UITheme.SOFT_AMBER_BG
        ));

        kpiRow.add(createModernKpiCard(
            "Total Units in Stock",
            kpiTotalUnitsLabel,
            "Available on retail floor",
            IconFactory.createBoxIcon(24, UITheme.EMERALD_GREEN),
            UITheme.EMERALD_GREEN,
            UITheme.SOFT_GREEN_BG
        ));

        headerSection.add(kpiRow, BorderLayout.CENTER);

        // 2. ACTION & FILTER TOOLBAR (Search, Filters, Quick Restock)
        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);

        // Left: Filter segmented buttons
        JPanel filterPillBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filterPillBar.setOpaque(false);

        filterAllBtn = UITheme.createPillButton("All Stock Items", true);
        filterAllBtn.addActionListener(e -> {
            filterLowStockOnly = false;
            updateFilterButtons();
            applyInventoryFilters();
        });

        filterLowBtn = UITheme.createPillButton("Low Stock Only", false);
        filterLowBtn.addActionListener(e -> {
            filterLowStockOnly = true;
            updateFilterButtons();
            applyInventoryFilters();
        });

        filterPillBar.add(filterAllBtn);
        filterPillBar.add(filterLowBtn);

        // Search Field
        JPanel searchBoxPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        searchBoxPanel.setOpaque(false);
        inventorySearchField = new JTextField(16);
        inventorySearchField.setFont(UITheme.FONT_REGULAR);
        inventorySearchField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Search products by name...");
        inventorySearchField.putClientProperty(FlatClientProperties.STYLE, "arc: 12; margin: 4,8,4,8;");
        inventorySearchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { applyInventoryFilters(); }
            @Override public void removeUpdate(DocumentEvent e) { applyInventoryFilters(); }
            @Override public void changedUpdate(DocumentEvent e) { applyInventoryFilters(); }
        });
        searchBoxPanel.add(new JLabel(IconFactory.createSearchIcon(15, UITheme.TEXT_MUTED)));
        searchBoxPanel.add(inventorySearchField);

        JPanel leftControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftControls.setOpaque(false);
        leftControls.add(filterPillBar);
        leftControls.add(searchBoxPanel);
        toolbar.add(leftControls, BorderLayout.WEST);

        // Right Action: Quick Restock Button
        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightActions.setOpaque(false);

        JButton restockBtn = UITheme.createPrimaryButton("Quick Restock Selected", IconFactory.createPlusIcon(15, Color.WHITE));
        JButton refreshBtn = UITheme.createSecondaryButton("Refresh Stock", IconFactory.createBoxIcon(15, UITheme.TEXT_DARK));

        rightActions.add(restockBtn);
        rightActions.add(refreshBtn);
        toolbar.add(rightActions, BorderLayout.EAST);

        headerSection.add(toolbar, BorderLayout.SOUTH);
        panel.add(headerSection, BorderLayout.NORTH);

        // 3. INVENTORY TABLE
        String[] cols = {"Item ID", "Product Offering", "Units On Hand", "Min Threshold", "Status"};
        inventoryTableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = new JTable(inventoryTableModel);
        table.setFont(UITheme.FONT_REGULAR);
        table.setRowHeight(36);
        table.setSelectionBackground(new Color(0xEB, 0xE3, 0xD8));
        table.setSelectionForeground(UITheme.TEXT_DARK);
        table.setShowVerticalLines(false);
        table.setGridColor(UITheme.BORDER_LIGHT);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(0).setMaxWidth(90);
        table.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);

        table.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            private final UITheme.PillBadge badge = new UITheme.PillBadge("", null, Color.DARK_GRAY, Color.LIGHT_GRAY, null);
            private final JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
            {
                wrapper.setOpaque(true);
                wrapper.add(badge);
            }

            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean isSel, boolean hasFocus, int row, int col) {
                String status = (val != null) ? val.toString() : "";
                if (isSel) {
                    wrapper.setBackground(t.getSelectionBackground());
                } else {
                    wrapper.setBackground(row % 2 == 0 ? Color.WHITE : new Color(0xFA, 0xF8, 0xF6));
                }

                if (status.startsWith("LOW")) {
                    badge.updateBadge(status, IconFactory.createAlertIcon(13, UITheme.AMBER_WARNING), UITheme.AMBER_WARNING, UITheme.SOFT_AMBER_BG, new Color(0xFF, 0xCC, 0x80));
                } else if (status.startsWith("OUT")) {
                    badge.updateBadge(status, IconFactory.createAlertIcon(13, UITheme.CRIMSON_RED), UITheme.CRIMSON_RED, UITheme.SOFT_RED_BG, new Color(0xEF, 0x9A, 0x9A));
                } else {
                    badge.updateBadge(status, IconFactory.createCheckIcon(13, UITheme.EMERALD_GREEN), UITheme.EMERALD_GREEN, UITheme.SOFT_GREEN_BG, new Color(0xA5, 0xD6, 0xA7));
                }
                return wrapper;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_LIGHT, 1, true));
        panel.add(scroll, BorderLayout.CENTER);

        restockBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Please select an inventory item from the table to restock.", "Select Item", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int itemId = (int) table.getValueAt(row, 0);
            String itemName = (String) table.getValueAt(row, 1);

            String qtyStr = JOptionPane.showInputDialog(this, "Enter restock quantity for \"" + itemName + "\":", "25");
            if (qtyStr != null && !qtyStr.isBlank()) {
                try {
                    int addQty = Integer.parseInt(qtyStr.trim());
                    if (addQty > 0) {
                        inventoryService.restockItem(itemId, addQty);
                        loadInventoryData();
                        JOptionPane.showMessageDialog(this, "Successfully added " + addQty + " units to " + itemName + "!", "Restock Successful", JOptionPane.INFORMATION_MESSAGE);
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Please enter a valid positive whole number.", "Invalid Quantity", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        refreshBtn.addActionListener(e -> loadInventoryData());
        return panel;
    }

    private void updateFilterButtons() {
        filterAllBtn.setBackground(!filterLowStockOnly ? UITheme.ROAST_MOCHA : UITheme.CARD_WHITE);
        filterAllBtn.setForeground(!filterLowStockOnly ? Color.WHITE : UITheme.TEXT_DARK);

        filterLowBtn.setBackground(filterLowStockOnly ? UITheme.ROAST_MOCHA : UITheme.CARD_WHITE);
        filterLowBtn.setForeground(filterLowStockOnly ? Color.WHITE : UITheme.TEXT_DARK);
    }

    private JPanel createModernKpiCard(String title, JLabel valueLabel, String subtext, Icon icon, Color accentColor, Color iconBg) {
        JLabel subLbl = new JLabel(subtext);
        return createModernKpiCard(title, valueLabel, subLbl, icon, accentColor, iconBg);
    }

    private JPanel createModernKpiCard(String title, JLabel valueLabel, JLabel subLabel, Icon icon, Color accentColor, Color iconBg) {
        JPanel card = UITheme.createCardPanel();
        card.setLayout(new BorderLayout(14, 0));

        JPanel iconWrapper = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(iconBg);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        iconWrapper.setOpaque(false);
        iconWrapper.setPreferredSize(new Dimension(54, 54));
        iconWrapper.add(new JLabel(icon));
        card.add(iconWrapper, BorderLayout.WEST);

        JPanel details = new JPanel(new GridLayout(3, 1, 0, 2));
        details.setOpaque(false);

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(UITheme.FONT_SMALL);
        titleLbl.setForeground(UITheme.TEXT_MUTED);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        valueLabel.setForeground(accentColor);

        subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subLabel.setForeground(new Color(0x7A, 0x6E, 0x65));

        details.add(titleLbl);
        details.add(valueLabel);
        details.add(subLabel);

        card.add(details, BorderLayout.CENTER);
        return card;
    }

    private JPanel createMenuCatalogTab() {
        JPanel panel = new JPanel(new BorderLayout(14, 14));
        panel.setBackground(UITheme.WARM_CREAM);
        panel.setBorder(new EmptyBorder(18, 22, 18, 22));

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);

        JPanel titleBlock = new JPanel(new GridLayout(2, 1, 0, 2));
        titleBlock.setOpaque(false);
        JLabel tabTitle = new JLabel("Artisan Menu Catalog & Pricing");
        tabTitle.setFont(UITheme.FONT_TITLE);
        tabTitle.setForeground(UITheme.ESPRESSO_BLACK);
        JLabel tabDesc = new JLabel("Manage coffee, beverage, and bakery offerings across categories in Indian Rupees (" + UITheme.CURRENCY + ").");
        tabDesc.setFont(UITheme.FONT_REGULAR);
        tabDesc.setForeground(UITheme.TEXT_MUTED);

        titleBlock.add(tabTitle);
        titleBlock.add(tabDesc);
        head.add(titleBlock, BorderLayout.WEST);

        JButton addItemBtn = UITheme.createPrimaryButton("Create New Offering", IconFactory.createPlusIcon(15, Color.WHITE));
        addItemBtn.addActionListener(e -> showAddMenuItemDialog());
        head.add(addItemBtn, BorderLayout.EAST);

        panel.add(head, BorderLayout.NORTH);

        String[] cols = {"Item ID", "Name", "Description", "Unit Price (" + UITheme.CURRENCY + ")"};
        menuTableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = new JTable(menuTableModel);
        table.setFont(UITheme.FONT_REGULAR);
        table.setRowHeight(34);
        table.setSelectionBackground(new Color(0xEB, 0xE3, 0xD8));
        table.setSelectionForeground(UITheme.TEXT_DARK);
        table.setShowVerticalLines(false);
        table.setGridColor(UITheme.BORDER_LIGHT);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(0).setMaxWidth(90);

        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        table.getColumnModel().getColumn(3).setCellRenderer(rightRenderer);
        table.getColumnModel().getColumn(3).setMaxWidth(130);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_LIGHT, 1, true));
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private void showAddMenuItemDialog() {
        JDialog dialog = new JDialog(this, "Add New Menu Offering", true);
        dialog.setSize(480, 440);
        dialog.setLocationRelativeTo(this);

        JPanel content = new JPanel(new BorderLayout(14, 14));
        content.setBackground(UITheme.WARM_CREAM);
        content.setBorder(new EmptyBorder(20, 24, 20, 24));

        JLabel titleLbl = new JLabel("Create New Menu Offering");
        titleLbl.setFont(UITheme.FONT_TITLE);
        titleLbl.setForeground(UITheme.ESPRESSO_BLACK);
        content.add(titleLbl, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(5, 2, 12, 14));
        form.setOpaque(false);

        List<Category> categories = menuItemDAO.getAllCategories();
        JComboBox<Category> catCombo = new JComboBox<>(categories.toArray(new Category[0]));
        catCombo.setFont(UITheme.FONT_REGULAR);

        JTextField nameField = new JTextField();
        nameField.setFont(UITheme.FONT_REGULAR);
        JTextField descField = new JTextField();
        descField.setFont(UITheme.FONT_REGULAR);
        JTextField priceField = new JTextField();
        priceField.setFont(UITheme.FONT_REGULAR);
        JTextField stockField = new JTextField("25");
        stockField.setFont(UITheme.FONT_REGULAR);

        form.add(new JLabel("Category:"));
        form.add(catCombo);
        form.add(new JLabel("Product Name:"));
        form.add(nameField);
        form.add(new JLabel("Description:"));
        form.add(descField);
        form.add(new JLabel("Price (" + UITheme.CURRENCY + "):"));
        form.add(priceField);
        form.add(new JLabel("Initial Stock:"));
        form.add(stockField);

        content.add(form, BorderLayout.CENTER);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnBar.setOpaque(false);

        JButton saveBtn = UITheme.createPrimaryButton("Save Product", IconFactory.createCheckIcon(15, Color.WHITE));
        saveBtn.addActionListener(e -> {
            try {
                Category selCat = (Category) catCombo.getSelectedItem();
                String name = nameField.getText().trim();
                String desc = descField.getText().trim();
                BigDecimal price = new BigDecimal(priceField.getText().trim());
                int initialStock = Integer.parseInt(stockField.getText().trim());

                if (name.isEmpty() || price.compareTo(BigDecimal.ZERO) <= 0) {
                    JOptionPane.showMessageDialog(dialog, "Please enter a valid product name and positive price.");
                    return;
                }

                menuItemDAO.addMenuItem(selCat.getId(), name, desc, price, initialStock);
                dialog.dispose();
                loadAllData();
                JOptionPane.showMessageDialog(this, "New menu item added successfully!", "Product Created", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid input: " + ex.getMessage(), "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton cancelBtn = UITheme.createSecondaryButton("Cancel");
        cancelBtn.addActionListener(e -> dialog.dispose());

        btnBar.add(cancelBtn);
        btnBar.add(saveBtn);
        content.add(btnBar, BorderLayout.SOUTH);

        dialog.setContentPane(content);
        dialog.setVisible(true);
    }

    private JPanel createOrdersTab() {
        JPanel panel = new JPanel(new BorderLayout(14, 14));
        panel.setBackground(UITheme.WARM_CREAM);
        panel.setBorder(new EmptyBorder(16, 20, 16, 20));

        // 1. TOP KPI ROW: Today's Sales, Month's Sales, Total Revenue, Avg Ticket
        JPanel kpiRow = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiRow.setOpaque(false);

        kpiTodaySalesLabel = new JLabel(UITheme.CURRENCY + "0.00");
        kpiTodayOrdersLabel = new JLabel("0 orders placed today");

        kpiMonthSalesLabel = new JLabel(UITheme.CURRENCY + "0.00");
        kpiMonthOrdersLabel = new JLabel("0 orders this month");

        kpiRevenueLabel = new JLabel(UITheme.CURRENCY + "0.00");
        kpiOrderCountLabel = new JLabel("0 completed tickets");

        kpiAvgTicketLabel = new JLabel(UITheme.CURRENCY + "0.00");
        kpiAvgTicketSubtext = new JLabel("Per-customer order volume");

        kpiRow.add(createModernKpiCard(
            "Today's Sales",
            kpiTodaySalesLabel,
            kpiTodayOrdersLabel,
            IconFactory.createFinanceIcon(24, UITheme.EMERALD_GREEN),
            UITheme.EMERALD_GREEN,
            UITheme.SOFT_GREEN_BG
        ));

        kpiRow.add(createModernKpiCard(
            "This Month's Sales",
            kpiMonthSalesLabel,
            kpiMonthOrdersLabel,
            IconFactory.createCartIcon(24, UITheme.CARAMEL_GOLD),
            UITheme.CARAMEL_GOLD,
            UITheme.SOFT_GOLD_BG
        ));

        kpiRow.add(createModernKpiCard(
            "Cumulative Revenue",
            kpiRevenueLabel,
            kpiOrderCountLabel,
            IconFactory.createFinanceIcon(24, UITheme.ROAST_MOCHA),
            UITheme.ROAST_MOCHA,
            new Color(0xF3, 0xEE, 0xE9)
        ));

        kpiRow.add(createModernKpiCard(
            "Average Ticket Size",
            kpiAvgTicketLabel,
            kpiAvgTicketSubtext,
            IconFactory.createWalletIcon(24, UITheme.COFFEE_BROWN),
            UITheme.COFFEE_BROWN,
            new Color(0xEF, 0xE9, 0xE2)
        ));

        panel.add(kpiRow, BorderLayout.NORTH);

        // 2. CENTER SECTION: Filter Toolbar + Live Feed Table
        JPanel centerCard = UITheme.createCardPanel();
        centerCard.setLayout(new BorderLayout(0, 12));

        // Toolbar: Filter buttons, search box, action buttons
        JPanel toolbar = new JPanel(new BorderLayout(10, 8));
        toolbar.setOpaque(false);

        // Left: Filter pills (All / Today / This Month)
        JPanel filterPillBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filterPillBar.setOpaque(false);

        filterAllOrdersBtn = UITheme.createPillButton("All Orders", true);
        filterAllOrdersBtn.addActionListener(e -> setOrdersFilter("ALL"));

        filterTodayOrdersBtn = UITheme.createPillButton("Today's Orders", false);
        filterTodayOrdersBtn.addActionListener(e -> setOrdersFilter("TODAY"));

        filterMonthOrdersBtn = UITheme.createPillButton("This Month", false);
        filterMonthOrdersBtn.addActionListener(e -> setOrdersFilter("MONTH"));

        filterPillBar.add(filterAllOrdersBtn);
        filterPillBar.add(filterTodayOrdersBtn);
        filterPillBar.add(filterMonthOrdersBtn);

        // Search Box
        JPanel searchBoxPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        searchBoxPanel.setOpaque(false);
        ordersSearchField = new JTextField(16);
        ordersSearchField.setFont(UITheme.FONT_REGULAR);
        ordersSearchField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Search Order #, Customer, Item...");
        ordersSearchField.putClientProperty(FlatClientProperties.STYLE, "arc: 12; margin: 4,8,4,8;");
        ordersSearchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { applyOrdersFilter(); }
            @Override public void removeUpdate(DocumentEvent e) { applyOrdersFilter(); }
            @Override public void changedUpdate(DocumentEvent e) { applyOrdersFilter(); }
        });
        searchBoxPanel.add(new JLabel(IconFactory.createSearchIcon(15, UITheme.TEXT_MUTED)));
        searchBoxPanel.add(ordersSearchField);

        JPanel leftGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftGroup.setOpaque(false);
        leftGroup.add(filterPillBar);
        leftGroup.add(searchBoxPanel);
        toolbar.add(leftGroup, BorderLayout.WEST);

        // Right: Action buttons
        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightActions.setOpaque(false);

        ordersSummaryBadge = new UITheme.PillBadge(
            "0 Orders",
            IconFactory.createCheckIcon(12, UITheme.COFFEE_BROWN),
            UITheme.COFFEE_BROWN,
            new Color(0xF3, 0xEE, 0xE9),
            UITheme.BORDER_LIGHT
        );
        rightActions.add(ordersSummaryBadge);

        JButton viewDetailsBtn = UITheme.createPrimaryButton("View Order Details", IconFactory.createMenuIcon(14, Color.WHITE));
        viewDetailsBtn.addActionListener(e -> openSelectedOrderDetails());
        rightActions.add(viewDetailsBtn);

        JButton refreshBtn = UITheme.createSecondaryButton("Refresh Feed", IconFactory.createFinanceIcon(14, UITheme.TEXT_DARK));
        refreshBtn.addActionListener(e -> {
            loadOrdersData();
            JOptionPane.showMessageDialog(this, "Order feed and sales analytics refreshed!", "Sync Complete", JOptionPane.INFORMATION_MESSAGE);
        });
        rightActions.add(refreshBtn);

        toolbar.add(rightActions, BorderLayout.EAST);
        centerCard.add(toolbar, BorderLayout.NORTH);

        // Orders Table with Full Detail Columns
        String[] cols = {
            "Order #", "Date & Time", "Customer", "Items Summary", "Payment", "Subtotal", "Tax", "Settled Total", "Status"
        };
        ordersTableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        ordersTable = new JTable(ordersTableModel);
        ordersTable.setFont(UITheme.FONT_REGULAR);
        ordersTable.setRowHeight(34);
        ordersTable.setSelectionBackground(new Color(0xEB, 0xE3, 0xD8));
        ordersTable.setSelectionForeground(UITheme.TEXT_DARK);
        ordersTable.setShowVerticalLines(false);
        ordersTable.setGridColor(UITheme.BORDER_LIGHT);
        ordersTable.getTableHeader().setFont(UITheme.FONT_BOLD);

        // Alignments
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        ordersTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer); // Order #
        ordersTable.getColumnModel().getColumn(1).setCellRenderer(centerRenderer); // Date & Time
        ordersTable.getColumnModel().getColumn(4).setCellRenderer(centerRenderer); // Payment
        ordersTable.getColumnModel().getColumn(8).setCellRenderer(centerRenderer); // Status

        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        ordersTable.getColumnModel().getColumn(5).setCellRenderer(rightRenderer); // Subtotal
        ordersTable.getColumnModel().getColumn(6).setCellRenderer(rightRenderer); // Tax
        ordersTable.getColumnModel().getColumn(7).setCellRenderer(rightRenderer); // Settled Total

        // Column widths
        ordersTable.getColumnModel().getColumn(0).setPreferredWidth(75);
        ordersTable.getColumnModel().getColumn(1).setPreferredWidth(145);
        ordersTable.getColumnModel().getColumn(2).setPreferredWidth(130);
        ordersTable.getColumnModel().getColumn(3).setPreferredWidth(230);
        ordersTable.getColumnModel().getColumn(4).setPreferredWidth(85);
        ordersTable.getColumnModel().getColumn(5).setPreferredWidth(85);
        ordersTable.getColumnModel().getColumn(6).setPreferredWidth(75);
        ordersTable.getColumnModel().getColumn(7).setPreferredWidth(100);
        ordersTable.getColumnModel().getColumn(8).setPreferredWidth(85);

        // Double-click row listener opens Order Details
        ordersTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    openSelectedOrderDetails();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(ordersTable);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_LIGHT, 1, true));
        centerCard.add(scroll, BorderLayout.CENTER);

        panel.add(centerCard, BorderLayout.CENTER);
        return panel;
    }

    private void setOrdersFilter(String filter) {
        this.orderPeriodFilter = filter;

        filterAllOrdersBtn.setBackground("ALL".equals(filter) ? UITheme.ROAST_MOCHA : UITheme.CARD_WHITE);
        filterAllOrdersBtn.setForeground("ALL".equals(filter) ? Color.WHITE : UITheme.TEXT_DARK);

        filterTodayOrdersBtn.setBackground("TODAY".equals(filter) ? UITheme.ROAST_MOCHA : UITheme.CARD_WHITE);
        filterTodayOrdersBtn.setForeground("TODAY".equals(filter) ? Color.WHITE : UITheme.TEXT_DARK);

        filterMonthOrdersBtn.setBackground("MONTH".equals(filter) ? UITheme.ROAST_MOCHA : UITheme.CARD_WHITE);
        filterMonthOrdersBtn.setForeground("MONTH".equals(filter) ? Color.WHITE : UITheme.TEXT_DARK);

        applyOrdersFilter();
    }

    private void openSelectedOrderDetails() {
        int row = ordersTable.getSelectedRow();
        if (row < 0 || row >= displayedOrders.size()) {
            JOptionPane.showMessageDialog(this, "Please select an order from the table to inspect details.", "Select Order", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Order selected = displayedOrders.get(row);
        new OrderDetailDialog(this, selected).setVisible(true);
    }

    private void loadAllData() {
        loadInventoryData();
        loadMenuCatalogData();
        loadOrdersData();
    }

    private void loadInventoryData() {
        cachedInventory = inventoryService.getAllInventory();
        int totalUnits = 0;
        int lowStockCount = 0;

        for (Inventory inv : cachedInventory) {
            totalUnits += inv.getQuantityOnHand();
            if (inv.isLowStock()) lowStockCount++;
        }

        kpiTotalItemsLabel.setText(cachedInventory.size() + " Products");
        kpiLowStockLabel.setText(lowStockCount + (lowStockCount == 1 ? " Alert" : " Alerts"));
        kpiTotalUnitsLabel.setText(totalUnits + " Units");

        applyInventoryFilters();
    }

    private void applyInventoryFilters() {
        inventoryTableModel.setRowCount(0);
        String query = (inventorySearchField != null) ? inventorySearchField.getText().trim().toLowerCase() : "";

        for (Inventory inv : cachedInventory) {
            boolean isLow = inv.isLowStock();
            if (filterLowStockOnly && !isLow) {
                continue;
            }

            if (!query.isEmpty()) {
                String name = inv.getMenuItemName().toLowerCase();
                String idStr = String.valueOf(inv.getMenuItemId());
                if (!name.contains(query) && !idStr.contains(query)) {
                    continue;
                }
            }

            String status;
            if (inv.getQuantityOnHand() <= 0) {
                status = "OUT OF STOCK";
            } else if (isLow) {
                status = "LOW STOCK (" + inv.getQuantityOnHand() + " left)";
            } else {
                status = "IN STOCK (" + inv.getQuantityOnHand() + ")";
            }

            inventoryTableModel.addRow(new Object[]{
                inv.getMenuItemId(),
                inv.getMenuItemName(),
                inv.getQuantityOnHand(),
                inv.getMinThreshold(),
                status
            });
        }
    }

    private void loadMenuCatalogData() {
        menuTableModel.setRowCount(0);
        List<MenuItem> items = menuItemDAO.getAllMenuItems();
        for (MenuItem item : items) {
            menuTableModel.addRow(new Object[]{
                item.getId(),
                item.getName(),
                item.getDescription(),
                moneyFormat.format(item.getPrice())
            });
        }
    }

    private void loadOrdersData() {
        cachedOrders = orderService.getAllOrders();
        updateSalesKPIs();
        applyOrdersFilter();
    }

    private void loadOrdersDataSilently() {
        List<Order> latest = orderService.getAllOrders();
        if (latest.size() != cachedOrders.size()) {
            cachedOrders = latest;
            updateSalesKPIs();
            applyOrdersFilter();
        }
    }

    private void updateSalesKPIs() {
        OrderDAO.SalesAnalytics sa = orderService.computeSalesAnalytics(cachedOrders);

        kpiTodaySalesLabel.setText(moneyFormat.format(sa.todayTotalSales));
        kpiTodayOrdersLabel.setText(sa.todayOrderCount + (sa.todayOrderCount == 1 ? " order placed today" : " orders placed today"));

        kpiMonthSalesLabel.setText(moneyFormat.format(sa.monthTotalSales));
        kpiMonthOrdersLabel.setText(sa.monthOrderCount + (sa.monthOrderCount == 1 ? " order this month" : " orders this month"));

        kpiRevenueLabel.setText(moneyFormat.format(sa.totalRevenue));
        kpiOrderCountLabel.setText(sa.totalOrderCount + (sa.totalOrderCount == 1 ? " settled ticket" : " settled tickets"));

        kpiAvgTicketLabel.setText(moneyFormat.format(sa.avgTicketSize));
        kpiAvgTicketSubtext.setText("Per-customer order volume");
    }

    private void applyOrdersFilter() {
        ordersTableModel.setRowCount(0);
        displayedOrders.clear();

        String query = (ordersSearchField != null) ? ordersSearchField.getText().trim().toLowerCase() : "";
        LocalDate today = LocalDate.now();
        YearMonth thisMonth = YearMonth.now();

        BigDecimal filteredRevenue = BigDecimal.ZERO;

        for (Order o : cachedOrders) {
            // 1. Period filter
            if ("TODAY".equals(orderPeriodFilter)) {
                if (o.getOrderDate() == null || !o.getOrderDate().toLocalDate().equals(today)) {
                    continue;
                }
            } else if ("MONTH".equals(orderPeriodFilter)) {
                if (o.getOrderDate() == null || !YearMonth.from(o.getOrderDate()).equals(thisMonth)) {
                    continue;
                }
            }

            // 2. Search query filter
            if (!query.isEmpty()) {
                String idStr = String.valueOf(o.getId());
                String custName = o.getCustomerName().toLowerCase();
                String custUser = (o.getCustomerUsername() != null) ? o.getCustomerUsername().toLowerCase() : "";
                String itemsStr = o.getItemsSummary().toLowerCase();
                String payStr = o.getPaymentMethod().toLowerCase();

                if (!idStr.contains(query) && !custName.contains(query) &&
                    !custUser.contains(query) && !itemsStr.contains(query) && !payStr.contains(query)) {
                    continue;
                }
            }

            displayedOrders.add(o);
            filteredRevenue = filteredRevenue.add(o.getTotalAmount());

            ordersTableModel.addRow(new Object[]{
                "#" + o.getId(),
                o.getFormattedDate(),
                o.getCustomerName(),
                o.getItemsSummary(),
                o.getPaymentMethod(),
                moneyFormat.format(o.getSubtotal()),
                moneyFormat.format(o.getTaxAmount()),
                moneyFormat.format(o.getTotalAmount()),
                o.getStatus()
            });
        }

        if (ordersSummaryBadge != null) {
            String periodName = switch (orderPeriodFilter) {
                case "TODAY" -> "Today";
                case "MONTH" -> "This Month";
                default -> "All Time";
            };
            ordersSummaryBadge.updateBadge(
                periodName + ": " + displayedOrders.size() + " Orders (" + moneyFormat.format(filteredRevenue) + ")",
                IconFactory.createCheckIcon(12, UITheme.COFFEE_BROWN),
                UITheme.COFFEE_BROWN,
                new Color(0xF3, 0xEE, 0xE9),
                UITheme.BORDER_LIGHT
            );
        }
    }
}
