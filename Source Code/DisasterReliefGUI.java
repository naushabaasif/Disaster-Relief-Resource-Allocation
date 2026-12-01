import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.List;

public class DisasterReliefGUI extends JFrame {
    private InventoryManager inventory;
    private AreaManager areaManager;
    private DispatchManager dispatchManager;

    private final Color PRIMARY = new Color(59, 130, 246);
    private final Color SUCCESS = new Color(34, 197, 94);
    private final Color WARNING = new Color(251, 146, 60);
    private final Color DANGER = new Color(239, 68, 68);
    private final Color BG_LIGHT = new Color(249, 250, 251);
    private final Color BG_WHITE = Color.WHITE;
    private final Color TEXT_PRIMARY = new Color(17, 24, 39);
    private final Color TEXT_SECONDARY = new Color(107, 114, 128);
    private final Color BORDER = new Color(229, 231, 235);

    private JTextArea logArea;
    private JPanel inventoryPanel;
    private JPanel areasPanel;

    public DisasterReliefGUI() {
        inventory = new InventoryManager();
        areaManager = new AreaManager();
        dispatchManager = new DispatchManager(inventory);

        inventory.loadInventory();
        areaManager.loadAreas();
        dispatchManager.loadHistory();

        if (inventory.getInventory().isEmpty()) {
            inventory.addItem(new Supply("Food Boxes", 1500));
            inventory.addItem(new Supply("First Aid Kits", 300));
            inventory.addItem(new Supply("Water Bottles", 10000));
            inventory.saveInventoryState();
        }

        DataLogger.logAudit("GUI System Initialized");
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Disaster Relief Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1400, 900);
        setLocationRelativeTo(null);

        JPanel mainContainer = new JPanel(new BorderLayout(20, 20));
        mainContainer.setBackground(BG_LIGHT);
        mainContainer.setBorder(new EmptyBorder(20, 20, 20, 20));

        mainContainer.add(createHeader(), BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        centerPanel.setBackground(BG_LIGHT);
        centerPanel.add(createInventoryCard());
        centerPanel.add(createAreasCard());
        centerPanel.add(createActionsCard());

        mainContainer.add(centerPanel, BorderLayout.CENTER);
        mainContainer.add(createLogCard(), BorderLayout.SOUTH);

        add(mainContainer);

        refreshInventory();
        refreshAreas();
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG_WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(20, 30, 20, 30)
        ));

        JLabel title = new JLabel("Disaster Relief Resource Allocator");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Area Management & Resource Allocator by Severity");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(TEXT_SECONDARY);

        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 0, 5));
        titlePanel.setBackground(BG_WHITE);
        titlePanel.add(title);
        titlePanel.add(subtitle);

        header.add(titlePanel, BorderLayout.WEST);
        return header;
    }

    private JPanel createInventoryCard() {
        JPanel card = createCard("Current Inventory");

        inventoryPanel = new JPanel();
        inventoryPanel.setLayout(new BoxLayout(inventoryPanel, BoxLayout.Y_AXIS));
        inventoryPanel.setBackground(BG_WHITE);

        JScrollPane scroll = new JScrollPane(inventoryPanel);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        JButton restockBtn = createButton("+ Restock Supplies", SUCCESS);
        restockBtn.addActionListener(e -> showRestockDialog());

        card.add(scroll, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnPanel.setBackground(BG_WHITE);
        btnPanel.add(restockBtn);
        card.add(btnPanel, BorderLayout.SOUTH);

        return card;
    }

    private JPanel createAreasCard() {
        JPanel card = createCard("Pending Areas");

        areasPanel = new JPanel();
        areasPanel.setLayout(new BoxLayout(areasPanel, BoxLayout.Y_AXIS));
        areasPanel.setBackground(BG_WHITE);

        JScrollPane scroll = new JScrollPane(areasPanel);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        JButton addAreaBtn = createButton("Add Disaster Area", PRIMARY);
        addAreaBtn.addActionListener(e -> showAddAreaDialog());

        card.add(scroll, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnPanel.setBackground(BG_WHITE);
        btnPanel.add(addAreaBtn);
        card.add(btnPanel, BorderLayout.SOUTH);

        return card;
    }

    private JPanel createActionsCard() {
        JPanel card = createCard("Quick Actions");

        JPanel actionsPanel = new JPanel();
        actionsPanel.setLayout(new BoxLayout(actionsPanel, BoxLayout.Y_AXIS));
        actionsPanel.setBackground(BG_WHITE);
        actionsPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JButton dispatchBtn = createLargeActionButton("Dispatch Supplies", PRIMARY);
        dispatchBtn.addActionListener(e -> showDispatchDialog());

        JButton undoBtn = createLargeActionButton("Undo Last Dispatch", WARNING);
        undoBtn.addActionListener(e -> undoLastDispatch());

        JButton refreshBtn = createLargeActionButton("Refresh Data", new Color(100, 116, 139));
        refreshBtn.addActionListener(e -> {
            refreshInventory();
            refreshAreas();
            log("Data refreshed");
        });

        actionsPanel.add(dispatchBtn);
        actionsPanel.add(Box.createVerticalStrut(15));
        actionsPanel.add(undoBtn);
        actionsPanel.add(Box.createVerticalStrut(15));
        actionsPanel.add(refreshBtn);
        actionsPanel.add(Box.createVerticalGlue());

        card.add(actionsPanel, BorderLayout.CENTER);
        return card;
    }

    private JPanel createLogCard() {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(BG_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(15, 15, 15, 15)
        ));

        JLabel title = new JLabel("Activity Log");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(TEXT_PRIMARY);

        logArea = new JTextArea(5, 0);
        logArea.setEditable(false);
        logArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        logArea.setBackground(new Color(250, 246, 246));
        logArea.setBorder(new EmptyBorder(10, 10, 10, 10));

        JScrollPane scroll = new JScrollPane(logArea);
        scroll.setBorder(new LineBorder(BORDER, 1));

        card.add(title, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        card.setPreferredSize(new Dimension(0, 180));

        return card;
    }

    private JPanel createCard(String title) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(BG_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(15, 15, 15, 15)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(TEXT_PRIMARY);

        card.add(titleLabel, BorderLayout.NORTH);
        return card;
    }

    private JButton createButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(color);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(180, 38));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(color.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(color);
            }
        });

        return btn;
    }

    private JButton createLargeActionButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btn.setForeground(Color.WHITE);
        btn.setBackground(color);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(color.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(color);
            }
        });

        return btn;
    }

    private void refreshInventory() {
        inventoryPanel.removeAll();
        List<Supply> items = inventory.getInventory();

        for (Supply item : items) {
            JPanel itemPanel = new JPanel(new BorderLayout(10, 5));
            itemPanel.setBackground(BG_LIGHT);
            itemPanel.setBorder(new EmptyBorder(10, 15, 10, 15));
            itemPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

            JLabel nameLabel = new JLabel(item.getItemName());
            nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
            nameLabel.setForeground(TEXT_PRIMARY);

            JLabel qtyLabel = new JLabel(item.getQuantity() + " units");
            qtyLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            qtyLabel.setForeground(TEXT_SECONDARY);

            Color statusColor = item.getQuantity() > 1000 ? SUCCESS :
                    item.getQuantity() > 500 ? WARNING : DANGER;
            JPanel indicator = new JPanel();
            indicator.setBackground(statusColor);
            indicator.setPreferredSize(new Dimension(4, 40));

            itemPanel.add(indicator, BorderLayout.WEST);
            itemPanel.add(nameLabel, BorderLayout.CENTER);
            itemPanel.add(qtyLabel, BorderLayout.EAST);

            inventoryPanel.add(itemPanel);
            inventoryPanel.add(Box.createVerticalStrut(5));
        }

        inventoryPanel.revalidate();
        inventoryPanel.repaint();
    }

    private void refreshAreas() {
        areasPanel.removeAll();

        java.util.List<DisasterArea> tempAreas = new java.util.ArrayList<>();

        try {
            while (true) {
                DisasterArea area = areaManager.serveNextArea();
                tempAreas.add(area);
            }
        } catch (Exception e) {
        }

        for (DisasterArea area : tempAreas) {
            areaManager.addArea(area);
        }

        for (DisasterArea area : tempAreas) {
            JPanel areaPanel = new JPanel(new BorderLayout(10, 5));
            areaPanel.setBackground(BG_LIGHT);
            areaPanel.setBorder(new EmptyBorder(10, 15, 10, 15));
            areaPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));

            String severityEmoji = area.getSeverityScore() >= 8 ? "🔴" :
                    area.getSeverityScore() >= 6 ? "🟠" : "🟡";

            JLabel nameLabel = new JLabel(severityEmoji + " " + area.getAreaName());
            nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
            nameLabel.setForeground(TEXT_PRIMARY);

            JLabel detailsLabel = new JLabel(String.format("Pop: %,d | Injuries: %,d | Severity: %d",
                    area.getPopulation(), area.getInjuries(), area.getSeverityScore()));
            detailsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            detailsLabel.setForeground(TEXT_SECONDARY);

            JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 3));
            textPanel.setBackground(BG_LIGHT);
            textPanel.add(nameLabel);
            textPanel.add(detailsLabel);

            Color severityColor = area.getSeverityScore() >= 8 ? DANGER :
                    area.getSeverityScore() >= 6 ? WARNING : SUCCESS;
            JPanel indicator = new JPanel();
            indicator.setBackground(severityColor);
            indicator.setPreferredSize(new Dimension(4, 50));

            areaPanel.add(indicator, BorderLayout.WEST);
            areaPanel.add(textPanel, BorderLayout.CENTER);

            areasPanel.add(areaPanel);
            areasPanel.add(Box.createVerticalStrut(5));
        }

        if (tempAreas.isEmpty()) {
            JLabel emptyLabel = new JLabel("No pending areas");
            emptyLabel.setFont(new Font("Segoe UI", Font.ITALIC, 13));
            emptyLabel.setForeground(TEXT_SECONDARY);
            emptyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            areasPanel.add(Box.createVerticalStrut(20));
            areasPanel.add(emptyLabel);
        }

        areasPanel.revalidate();
        areasPanel.repaint();
    }

    private void showAddAreaDialog() {
        JDialog dialog = new JDialog(this, "Add Disaster Area", true);
        dialog.setSize(450, 350);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BG_WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        JTextField nameField = createTextField();
        JTextField popField = createTextField();
        JTextField injField = createTextField();
        JSlider sevSlider = new JSlider(1, 10, 5);
        sevSlider.setMajorTickSpacing(1);
        sevSlider.setPaintTicks(true);
        sevSlider.setPaintLabels(true);
        sevSlider.setBackground(BG_WHITE);

        addFormField(panel, gbc, 0, "Area Name:", nameField);
        addFormField(panel, gbc, 1, "Population:", popField);
        addFormField(panel, gbc, 2, "Injuries:", injField);
        addFormField(panel, gbc, 3, "Severity (1-10):", sevSlider);

        JButton saveBtn = createButton("Add Area", PRIMARY);
        JButton cancelBtn = createButton("Cancel", new Color(156, 163, 175));

        saveBtn.addActionListener(e -> {
            try {
                String name = nameField.getText().trim();
                int pop = Integer.parseInt(popField.getText());
                int inj = Integer.parseInt(injField.getText());
                int sev = sevSlider.getValue();

                DisasterArea area = new DisasterArea(name, pop, inj, sev);
                areaManager.addArea(area);
                DataLogger.logAudit("Added area: " + name);

                log("✓ Area added: " + name);
                refreshAreas();
                dialog.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        btnPanel.setBackground(BG_WHITE);
        btnPanel.add(saveBtn);
        btnPanel.add(cancelBtn);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(15, 5, 5, 5);
        panel.add(btnPanel, gbc);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void showDispatchDialog() {
        java.util.List<DisasterArea> checkAreas = new java.util.ArrayList<>();
        try {
            while (true) {
                checkAreas.add(areaManager.serveNextArea());
            }
        } catch (Exception e) {
        }

        for (DisasterArea a : checkAreas) {
            areaManager.addArea(a);
        }

        if (checkAreas.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No areas available for dispatch", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        DisasterArea nextArea = checkAreas.get(0);

        JDialog dialog = new JDialog(this, "Dispatch Supplies", true);
        dialog.setSize(450, 350);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BG_WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        JLabel areaLabel = new JLabel("Next area: " + nextArea.getAreaName());
        areaLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        areaLabel.setForeground(PRIMARY);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(areaLabel, gbc);
        gbc.gridwidth = 1;

        JTextField foodField = createTextField();
        foodField.setText("0");
        JTextField medField = createTextField();
        medField.setText("0");
        JTextField waterField = createTextField();
        waterField.setText("0");

        addFormField(panel, gbc, 1, "Food Boxes:", foodField);
        addFormField(panel, gbc, 2, "First Aid Kits:", medField);
        addFormField(panel, gbc, 3, "Water Bottles:", waterField);

        JButton dispatchBtn = createButton("Dispatch", PRIMARY);
        JButton cancelBtn = createButton("Cancel", new Color(156, 163, 175));

        dispatchBtn.addActionListener(e -> {
            try {
                DisasterArea area = areaManager.serveNextArea();

                int batchId = dispatchManager.startNewBatch();
                int food = Integer.parseInt(foodField.getText());
                int med = Integer.parseInt(medField.getText());
                int water = Integer.parseInt(waterField.getText());

                if (food > 0)
                    dispatchManager.dispatch(area, new Supply("Food Boxes", food), batchId);
                if (med > 0)
                    dispatchManager.dispatch(area, new Supply("First Aid Kits", med), batchId);
                if (water > 0)
                    dispatchManager.dispatch(area, new Supply("Water Bottles", water), batchId);

                areaManager.confirmAreasServed();
                log("Dispatched to " + area.getAreaName());

                refreshInventory();
                refreshAreas();
                dialog.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage(),
                        "Dispatch Failed", JOptionPane.ERROR_MESSAGE);
                refreshAreas();
            }
        });

        cancelBtn.addActionListener(e -> {
            dialog.dispose();
        });

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        btnPanel.setBackground(BG_WHITE);
        btnPanel.add(dispatchBtn);
        btnPanel.add(cancelBtn);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(15, 5, 5, 5);
        panel.add(btnPanel, gbc);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void showRestockDialog() {
        String[] items = {"Food Boxes", "First Aid Kits", "Water Bottles"};
        String selected = (String) JOptionPane.showInputDialog(this,
                "Select item to restock:", "Restock",
                JOptionPane.QUESTION_MESSAGE, null, items, items[0]);

        if (selected != null) {
            String input = JOptionPane.showInputDialog(this, "Enter quantity:");
            if (input != null) {
                try {
                    int amount = Integer.parseInt(input);
                    inventory.restockSupply(selected, amount);
                    log("✓ Restocked " + amount + " " + selected);
                    refreshInventory();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    private void undoLastDispatch() {
        try {
            dispatchManager.undoLastDispatch(areaManager);
            log("✓ Undo completed");
            refreshInventory();
            refreshAreas();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private JTextField createTextField() {
        JTextField field = new JTextField(15);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1),
                new EmptyBorder(5, 8, 5, 8)
        ));
        return field;
    }

    private void addFormField(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent field) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lbl.setForeground(TEXT_PRIMARY);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.3;
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        panel.add(field, gbc);
    }

    private void log(String message) {
        logArea.append("• " + message + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            DisasterReliefGUI gui = new DisasterReliefGUI();
            gui.setVisible(true);
        });
    }
}