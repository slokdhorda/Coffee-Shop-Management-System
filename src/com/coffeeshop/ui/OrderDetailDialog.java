package com.coffeeshop.ui;

import com.coffeeshop.model.Order;
import com.coffeeshop.model.OrderItem;
import com.coffeeshop.service.OrderService;
import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * OrderDetailDialog
 * -----------------
 * Full-screen modal inspector providing complete breakdown of any retail order:
 * - Order ID & exact Date / Time timestamp
 * - Customer profile & User account details
 * - Tender method & transaction reference
 * - Item-by-item breakdown (product name, unit price, quantity, line subtotal)
 * - Subtotal, tax, and total settled in Indian Rupees (₹)
 * - 1-Click thermal receipt viewer
 */
public class OrderDetailDialog extends JDialog {

    private final Order order;
    private final OrderService orderService = new OrderService();

    public OrderDetailDialog(Frame parent, Order order) {
        super(parent, "Order Details Inspector - Order #" + (order != null ? order.getId() : ""), true);
        this.order = order;

        setSize(780, 680);
        setMinimumSize(new Dimension(680, 560));
        setLocationRelativeTo(parent);

        initComponents();
    }

    private void initComponents() {
        if (order == null) {
            setContentPane(new JLabel("No order selected.", SwingConstants.CENTER));
            return;
        }

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.WARM_CREAM);

        // 1. TOP HEADER BANNER
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(UITheme.ESPRESSO_BLACK);
        headerPanel.setBorder(new EmptyBorder(16, 22, 16, 22));

        JPanel titleBlock = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        titleBlock.setOpaque(false);
        titleBlock.add(new JLabel(IconFactory.createCoffeeCupIcon(26, UITheme.CARAMEL_GOLD)));

        JPanel textGroup = new JPanel(new GridLayout(2, 1, 0, 2));
        textGroup.setOpaque(false);
        JLabel titleLabel = new JLabel("ORDER INSPECTOR #" + order.getId());
        titleLabel.setFont(UITheme.FONT_BRAND);
        titleLabel.setForeground(Color.WHITE);

        JLabel subLabel = new JLabel("Placed on: " + order.getFormattedDate() + "  •  Tender: " + order.getPaymentMethod());
        subLabel.setFont(UITheme.FONT_SMALL);
        subLabel.setForeground(new Color(0xD7, 0xCC, 0xC8));

        textGroup.add(titleLabel);
        textGroup.add(subLabel);
        titleBlock.add(textGroup);
        headerPanel.add(titleBlock, BorderLayout.WEST);

        // Status Badge on Right
        UITheme.PillBadge statusBadge = new UITheme.PillBadge(
            order.getStatus(),
            IconFactory.createCheckIcon(12, UITheme.EMERALD_GREEN),
            UITheme.EMERALD_GREEN,
            UITheme.SOFT_GREEN_BG,
            new Color(0xA5, 0xD6, 0xA7)
        );
        headerPanel.add(statusBadge, BorderLayout.EAST);
        root.add(headerPanel, BorderLayout.NORTH);

        // 2. MAIN BODY CONTENT (Scrollable)
        JPanel bodyPanel = new JPanel();
        bodyPanel.setLayout(new BoxLayout(bodyPanel, BoxLayout.Y_AXIS));
        bodyPanel.setBackground(UITheme.WARM_CREAM);
        bodyPanel.setBorder(new EmptyBorder(18, 22, 18, 22));

        // METADATA CARDS ROW (Customer & Payment Cards)
        JPanel metaRow = new JPanel(new GridLayout(1, 2, 16, 0));
        metaRow.setOpaque(false);
        metaRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 115));

        // Customer Card
        JPanel custCard = UITheme.createCardPanel();
        custCard.setLayout(new GridLayout(3, 1, 0, 4));
        custCard.add(createMetaRow("Customer:", order.getCustomerName(), true));
        custCard.add(createMetaRow("Account User:", (order.getCustomerUsername() != null ? "@" + order.getCustomerUsername() : "User #" + order.getUserId()), false));
        custCard.add(createMetaRow("User ID:", "ID #" + order.getUserId(), false));
        metaRow.add(custCard);

        // Payment & Order Metadata Card
        JPanel payCard = UITheme.createCardPanel();
        payCard.setLayout(new GridLayout(3, 1, 0, 4));
        payCard.add(createMetaRow("Payment Mode:", order.getPaymentMethod(), true));
        payCard.add(createMetaRow("Transaction Ref:", (order.getTransactionRef() != null ? order.getTransactionRef() : "TXN-AUTO"), false));
        payCard.add(createMetaRow("Settlement Time:", order.getFormattedDate(), false));
        metaRow.add(payCard);

        bodyPanel.add(metaRow);
        bodyPanel.add(Box.createVerticalStrut(14));

        // LINE ITEMS SECTION
        JPanel tableCard = UITheme.createCardPanel();
        tableCard.setLayout(new BorderLayout(0, 10));

        JPanel tableTitleRow = new JPanel(new BorderLayout());
        tableTitleRow.setOpaque(false);
        JLabel tableTitle = new JLabel("ORDER LINE ITEMS BREAKDOWN");
        tableTitle.setFont(UITheme.FONT_TITLE);
        tableTitle.setForeground(UITheme.ESPRESSO_BLACK);
        tableTitleRow.add(tableTitle, BorderLayout.WEST);

        tableCard.add(tableTitleRow, BorderLayout.NORTH);

        // Fetch line items if not loaded
        List<OrderItem> loadedItems = order.getItems();
        if (loadedItems == null || loadedItems.isEmpty()) {
            loadedItems = orderService.getOrderItems(order.getId());
            order.setItems(loadedItems);
        }
        final List<OrderItem> items = loadedItems;

        String[] cols = {"Item Name", "Unit Price", "Qty", "Line Subtotal"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        for (OrderItem item : items) {
            model.addRow(new Object[]{
                item.getItemName(),
                UITheme.formatMoney(item.getUnitPrice()),
                item.getQuantity(),
                UITheme.formatMoney(item.getSubtotal())
            });
        }

        JTable table = new JTable(model);
        table.setFont(UITheme.FONT_REGULAR);
        table.setRowHeight(32);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 2));
        table.getTableHeader().setFont(UITheme.FONT_BOLD);
        table.setSelectionBackground(new Color(0xEF, 0xE9, 0xE2));
        table.setSelectionForeground(UITheme.TEXT_DARK);

        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        table.getColumnModel().getColumn(1).setCellRenderer(rightRenderer);
        table.getColumnModel().getColumn(3).setCellRenderer(rightRenderer);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_LIGHT, 1, true));
        scroll.setPreferredSize(new Dimension(700, 180));
        tableCard.add(scroll, BorderLayout.CENTER);

        bodyPanel.add(tableCard);
        bodyPanel.add(Box.createVerticalStrut(14));

        // FINANCIAL TOTALS SUMMARY CARD
        JPanel totalsCard = UITheme.createCardPanel();
        totalsCard.setLayout(new BorderLayout());
        totalsCard.setBackground(new Color(0xFA, 0xF8, 0xF5));

        JPanel totalsList = new JPanel(new GridLayout(3, 1, 0, 6));
        totalsList.setOpaque(false);
        totalsList.setBorder(new EmptyBorder(4, 8, 4, 8));

        totalsList.add(createAmountSummaryRow("Subtotal:", UITheme.formatMoney(order.getSubtotal()), false));
        totalsList.add(createAmountSummaryRow("Applicable Tax (GST / Local):", UITheme.formatMoney(order.getTaxAmount()), false));
        totalsList.add(createAmountSummaryRow("TOTAL SETTLED AMOUNT:", UITheme.formatMoney(order.getTotalAmount()), true));

        totalsCard.add(totalsList, BorderLayout.CENTER);
        bodyPanel.add(totalsCard);

        root.add(bodyPanel, BorderLayout.CENTER);

        // 3. BOTTOM BUTTON BAR
        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 14));
        bottomBar.setBackground(UITheme.CARD_WHITE);
        bottomBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER_LIGHT));

        JButton receiptBtn = UITheme.createSecondaryButton("View Thermal Receipt", IconFactory.createMenuIcon(16, UITheme.COFFEE_BROWN));
        receiptBtn.addActionListener(e -> showThermalReceipt(items));

        JButton closeBtn = UITheme.createPrimaryButton("Close Inspector");
        closeBtn.addActionListener(e -> dispose());

        bottomBar.add(receiptBtn);
        bottomBar.add(closeBtn);
        root.add(bottomBar, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JPanel createMetaRow(String label, String value, boolean bold) {
        JPanel p = new JPanel(new BorderLayout(8, 0));
        p.setOpaque(false);

        JLabel l = new JLabel(label);
        l.setFont(UITheme.FONT_SMALL);
        l.setForeground(UITheme.TEXT_MUTED);

        JLabel v = new JLabel(value != null ? value : "—");
        v.setFont(bold ? UITheme.FONT_BOLD : UITheme.FONT_REGULAR);
        v.setForeground(UITheme.TEXT_DARK);

        p.add(l, BorderLayout.WEST);
        p.add(v, BorderLayout.EAST);
        return p;
    }

    private JPanel createAmountSummaryRow(String label, String value, boolean isGrandTotal) {
        JPanel p = new JPanel(new BorderLayout(8, 0));
        p.setOpaque(false);

        JLabel l = new JLabel(label);
        JLabel v = new JLabel(value);

        if (isGrandTotal) {
            l.setFont(new Font("Segoe UI", Font.BOLD, 16));
            l.setForeground(UITheme.ESPRESSO_BLACK);
            v.setFont(new Font("Segoe UI", Font.BOLD, 18));
            v.setForeground(UITheme.ROAST_MOCHA);
        } else {
            l.setFont(UITheme.FONT_REGULAR);
            l.setForeground(UITheme.TEXT_MUTED);
            v.setFont(UITheme.FONT_BOLD);
            v.setForeground(UITheme.TEXT_DARK);
        }

        p.add(l, BorderLayout.WEST);
        p.add(v, BorderLayout.EAST);
        return p;
    }

    private void showThermalReceipt(List<OrderItem> items) {
        StringBuilder receipt = new StringBuilder();
        receipt.append("=========================================\n");
        receipt.append("       JAVA AROMA ARTISAN CAFE           \n");
        receipt.append("          104 Roast Boulevard            \n");
        receipt.append("=========================================\n");
        receipt.append("ORDER RECEIPT #: ").append(order.getId()).append("\n");
        receipt.append("DATE / TIME:    ").append(order.getFormattedDate()).append("\n");
        receipt.append("CUSTOMER:       ").append(order.getCustomerName()).append("\n");
        receipt.append("TENDER METHOD:  ").append(order.getPaymentMethod()).append("\n");
        receipt.append("TRANSACTION ID: ").append(order.getTransactionRef()).append("\n");
        receipt.append("-----------------------------------------\n");
        receipt.append(String.format("%-22s %3s %12s\n", "Item", "Qty", "Subtotal"));
        receipt.append("-----------------------------------------\n");

        if (items != null) {
            for (OrderItem ci : items) {
                receipt.append(String.format("%-22s %3d %12s\n",
                    ci.getItemName(),
                    ci.getQuantity(),
                    UITheme.formatMoney(ci.getSubtotal())
                ));
            }
        }

        receipt.append("-----------------------------------------\n");
        receipt.append(String.format("%-26s %12s\n", "Subtotal:", UITheme.formatMoney(order.getSubtotal())));
        receipt.append(String.format("%-26s %12s\n", "Tax / GST:", UITheme.formatMoney(order.getTaxAmount())));
        receipt.append(String.format("%-26s %12s\n", "Total Settled:", UITheme.formatMoney(order.getTotalAmount())));
        receipt.append("STATUS: ").append(order.getStatus()).append(" & SETTLED\n");
        receipt.append("=========================================\n");
        receipt.append("          THANK YOU FOR YOUR VISIT!      \n");
        receipt.append("=========================================\n");

        JTextArea textArea = new JTextArea(receipt.toString());
        textArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        textArea.setEditable(false);
        textArea.setBackground(new Color(0xFF, 0xFD, 0xF9));
        textArea.setBorder(new EmptyBorder(12, 12, 12, 12));

        JScrollPane scroll = new JScrollPane(textArea);
        scroll.setPreferredSize(new Dimension(420, 460));

        JOptionPane.showMessageDialog(this, scroll, "Thermal Receipt - Order #" + order.getId(), JOptionPane.INFORMATION_MESSAGE);
    }
}
