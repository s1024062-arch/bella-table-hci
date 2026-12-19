import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.util.Locale;

public class RestaurantHciApp extends JFrame {

    private final DefaultTableModel orderModel;
    private final JLabel subtotalLabel = new JLabel("$0.00");
    private final JLabel taxLabel = new JLabel("$0.00");
    private final JLabel totalLabel = new JLabel("$0.00");
    private final JTextField customerNameField = new JTextField(16);
    private final JComboBox<String> orderTypeCombo = new JComboBox<>(new String[]{"Dine-In", "Takeaway", "Delivery"});
    private final JComboBox<String> tableCombo = new JComboBox<>(new String[]{"Table 1", "Table 2", "Table 3", "Table 4", "Table 5", "N/A"});
    private final JTextArea notesArea = new JTextArea(3, 20);
    private final JLabel statusLabel = new JLabel("Ready");
    private final NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.US);
    private static final double TAX_RATE = 0.08;

    private static class MenuItem {
        final String name;
        final String category;
        final double price;
        final String description;

        MenuItem(String name, String category, double price, String description) {
            this.name = name;
            this.category = category;
            this.price = price;
            this.description = description;
        }
    }

    private final MenuItem[] menuItems = {
            new MenuItem("Margherita Pizza", "Mains", 11.50, "Fresh tomato, mozzarella, basil"),
            new MenuItem("Grilled Chicken Bowl", "Mains", 13.00, "Herb chicken, rice, roasted veggies"),
            new MenuItem("Classic Smash Burger", "Mains", 10.75, "Double beef, cheddar, house sauce"),
            new MenuItem("Caesar Salad", "Starters", 7.25, "Romaine, parmesan, croutons"),
            new MenuItem("Garlic Bread", "Starters", 4.50, "Toasted baguette, garlic butter"),
            new MenuItem("Tiramisu", "Desserts", 6.25, "Espresso-soaked ladyfingers, mascarpone"),
            new MenuItem("Lemonade", "Drinks", 3.50, "Freshly squeezed mint lemonade"),
            new MenuItem("Iced Latte", "Drinks", 4.25, "Double espresso, cold milk")
    };

    public RestaurantHciApp() {
        super("Restaurant Ordering System (HCI - Java Swing)");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1080, 680);
        setLocationRelativeTo(null);

        String[] columns = {"Item", "Qty", "Unit Price", "Subtotal"};
        orderModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        setLayout(new BorderLayout(10, 10));
        ((JPanel) getContentPane()).setBorder(new EmptyBorder(10, 10, 10, 10));

        add(buildHeaderPanel(), BorderLayout.NORTH);
        add(buildMainSplitPane(), BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);
    }

    private JPanel buildHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(4, 6, 8, 6));

        JLabel title = new JLabel("Bella Table — Order & UX Console");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));

        JPanel metaPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        metaPanel.add(new JLabel("Guest:"));
        metaPanel.add(customerNameField);
        metaPanel.add(new JLabel("Mode:"));
        metaPanel.add(orderTypeCombo);
        metaPanel.add(new JLabel("Table:"));
        metaPanel.add(tableCombo);

        orderTypeCombo.addActionListener(e -> {
            boolean isDineIn = "Dine-In".equals(orderTypeCombo.getSelectedItem());
            tableCombo.setEnabled(isDineIn);
            if (!isDineIn) {
                tableCombo.setSelectedItem("N/A");
            }
        });

        panel.add(title, BorderLayout.WEST);
        panel.add(metaPanel, BorderLayout.EAST);
        return panel;
    }

    private JSplitPane buildMainSplitPane() {
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buildMenuPanel(), buildOrderPanel());
        splitPane.setResizeWeight(0.58);
        return splitPane;
    }

    private JPanel buildMenuPanel() {
        JPanel container = new JPanel(new BorderLayout(6, 6));
        container.setBorder(BorderFactory.createTitledBorder("Menu"));

        JTabbedPane tabs = new JTabbedPane();
        String[] categories = {"All", "Starters", "Mains", "Desserts", "Drinks"};
        for (String cat : categories) {
            tabs.addTab(cat, createCategoryGrid(cat));
        }

        container.add(tabs, BorderLayout.CENTER);
        return container;
    }

    private JScrollPane createCategoryGrid(String category) {
        JPanel grid = new JPanel(new GridLayout(0, 2, 8, 8));
        grid.setBorder(new EmptyBorder(8, 8, 8, 8));

        for (MenuItem item : menuItems) {
            if (!"All".equals(category) && !item.category.equals(category)) {
                continue;
            }
            grid.add(createMenuCard(item));
        }

        JScrollPane scroll = new JScrollPane(grid);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    private JPanel createMenuCard(MenuItem item) {
        JPanel card = new JPanel(new BorderLayout(4, 4));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 210, 210)),
                new EmptyBorder(8, 10, 8, 10)
        ));

        JLabel nameLbl = new JLabel(item.name);
        nameLbl.setFont(new Font("SansSerif", Font.BOLD, 14));

        JLabel priceLbl = new JLabel(currency.format(item.price));
        priceLbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        priceLbl.setForeground(new Color(25, 110, 65));

        JPanel top = new JPanel(new BorderLayout());
        top.add(nameLbl, BorderLayout.WEST);
        top.add(priceLbl, BorderLayout.EAST);

        JTextArea desc = new JTextArea(item.description);
        desc.setEditable(false);
        desc.setOpaque(false);
        desc.setLineWrap(true);
        desc.setWrapStyleWord(true);
        desc.setFont(new Font("SansSerif", Font.PLAIN, 12));
        desc.setForeground(Color.DARK_GRAY);

        JButton addBtn = new JButton("Add to Order");
        addBtn.addActionListener(e -> addItemToOrder(item));

        card.add(top, BorderLayout.NORTH);
        card.add(desc, BorderLayout.CENTER);
        card.add(addBtn, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildOrderPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createTitledBorder("Current Order"));

        JTable table = new JTable(orderModel);
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel controls = new JPanel(new BorderLayout(6, 6));

        JPanel qtyActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        JButton incBtn = new JButton("+");
        JButton decBtn = new JButton("-");
        JButton removeBtn = new JButton("Remove");
        JButton clearBtn = new JButton("Clear");

        incBtn.addActionListener(e -> adjustQuantity(table.getSelectedRow(), 1));
        decBtn.addActionListener(e -> adjustQuantity(table.getSelectedRow(), -1));
        removeBtn.addActionListener(e -> removeSelectedRow(table.getSelectedRow()));
        clearBtn.addActionListener(e -> clearOrder());

        qtyActions.add(incBtn);
        qtyActions.add(decBtn);
        qtyActions.add(removeBtn);
        qtyActions.add(clearBtn);

        JPanel notesPanel = new JPanel(new BorderLayout(4, 4));
        notesPanel.add(new JLabel("Special Requests / Allergies:"), BorderLayout.NORTH);
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);
        notesPanel.add(new JScrollPane(notesArea), BorderLayout.CENTER);

        JPanel summaryPanel = new JPanel(new GridLayout(3, 2, 4, 2));
        summaryPanel.setBorder(new EmptyBorder(6, 0, 6, 0));
        summaryPanel.add(new JLabel("Subtotal:"));
        summaryPanel.add(subtotalLabel);
        summaryPanel.add(new JLabel("Tax (8%):"));
        summaryPanel.add(taxLabel);
        JLabel totalTitle = new JLabel("Total:");
        totalTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        totalLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        summaryPanel.add(totalTitle);
        summaryPanel.add(totalLabel);

        JButton submitBtn = new JButton("Place Order");
        submitBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        submitBtn.addActionListener(e -> placeOrder());

        JPanel bottom = new JPanel(new BorderLayout(6, 6));
        bottom.add(summaryPanel, BorderLayout.CENTER);
        bottom.add(submitBtn, BorderLayout.SOUTH);

        controls.add(qtyActions, BorderLayout.NORTH);
        controls.add(notesPanel, BorderLayout.CENTER);
        controls.add(bottom, BorderLayout.SOUTH);

        panel.add(controls, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBorder(new EmptyBorder(2, 6, 2, 6));
        statusLabel.setFont(new Font("SansSerif", Font.ITALIC, 12));
        bar.add(statusLabel, BorderLayout.WEST);
        return bar;
    }

    private void addItemToOrder(MenuItem item) {
        for (int i = 0; i < orderModel.getRowCount(); i++) {
            if (orderModel.getValueAt(i, 0).equals(item.name)) {
                int currentQty = (int) orderModel.getValueAt(i, 1);
                updateRowQuantity(i, currentQty + 1, item.price);
                statusLabel.setText("Increased quantity: " + item.name);
                return;
            }
        }
        orderModel.addRow(new Object[]{item.name, 1, currency.format(item.price), currency.format(item.price)});
        recalculateTotals();
        statusLabel.setText("Added: " + item.name);
    }

    private void adjustQuantity(int row, int delta) {
        if (row < 0 || row >= orderModel.getRowCount()) {
            statusLabel.setText("Select an item first.");
            return;
        }
        String name = (String) orderModel.getValueAt(row, 0);
        int qty = (int) orderModel.getValueAt(row, 1) + delta;
        double unitPrice = findPriceByName(name);

        if (qty <= 0) {
            orderModel.removeRow(row);
            statusLabel.setText("Removed: " + name);
        } else {
            updateRowQuantity(row, qty, unitPrice);
            statusLabel.setText("Updated quantity: " + name);
        }
        recalculateTotals();
    }

    private void removeSelectedRow(int row) {
        if (row < 0 || row >= orderModel.getRowCount()) {
            statusLabel.setText("Select an item to remove.");
            return;
        }
        String name = (String) orderModel.getValueAt(row, 0);
        orderModel.removeRow(row);
        recalculateTotals();
        statusLabel.setText("Removed: " + name);
    }

    private void updateRowQuantity(int row, int qty, double unitPrice) {
        orderModel.setValueAt(qty, row, 1);
        orderModel.setValueAt(currency.format(qty * unitPrice), row, 3);
        recalculateTotals();
    }

    private double findPriceByName(String name) {
        for (MenuItem item : menuItems) {
            if (item.name.equals(name)) {
                return item.price;
            }
        }
        return 0.0;
    }

    private void recalculateTotals() {
        double subtotal = 0.0;
        for (int i = 0; i < orderModel.getRowCount(); i++) {
            String name = (String) orderModel.getValueAt(i, 0);
            int qty = (int) orderModel.getValueAt(i, 1);
            subtotal += findPriceByName(name) * qty;
        }
        double tax = subtotal * TAX_RATE;
        double total = subtotal + tax;

        subtotalLabel.setText(currency.format(subtotal));
        taxLabel.setText(currency.format(tax));
        totalLabel.setText(currency.format(total));
    }

    private void clearOrder() {
        orderModel.setRowCount(0);
        notesArea.setText("");
        recalculateTotals();
        statusLabel.setText("Order cleared.");
    }

    private void placeOrder() {
        if (orderModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Please add at least one item before placing an order.",
                    "Empty Order", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String guest = customerNameField.getText().trim();
        if (guest.isEmpty()) {
            guest = "Walk-in Guest";
        }

        StringBuilder summary = new StringBuilder();
        summary.append("Guest: ").append(guest).append("\n");
        summary.append("Mode: ").append(orderTypeCombo.getSelectedItem());
        if ("Dine-In".equals(orderTypeCombo.getSelectedItem())) {
            summary.append(" (").append(tableCombo.getSelectedItem()).append(")");
        }
        summary.append("\n");
        if (!notesArea.getText().trim().isEmpty()) {
            summary.append("Notes: ").append(notesArea.getText().trim()).append("\n");
        }
        summary.append("Total: ").append(totalLabel.getText()).append("\n\nConfirm order?");

        int confirm = JOptionPane.showConfirmDialog(this, summary.toString(),
                "Confirm Order", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            JOptionPane.showMessageDialog(this, "Order sent to kitchen!",
                    "Order Placed", JOptionPane.INFORMATION_MESSAGE);
            clearOrder();
            customerNameField.setText("");
            statusLabel.setText("Last order placed for " + guest + ".");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RestaurantHciApp().setVisible(true));
    }
}
