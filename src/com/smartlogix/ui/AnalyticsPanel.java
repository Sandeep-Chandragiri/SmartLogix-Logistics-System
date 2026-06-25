package com.smartlogix.ui;

import com.smartlogix.model.Product;
import com.smartlogix.model.Warehouse;
import com.smartlogix.service.DataService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AnalyticsPanel extends JPanel {

    private DataService dataService;
    private JLabel shipmentsValueLabel;
    private JLabel inventoryValueLabel;
    private JLabel warehousesValueLabel;
    private JLabel routesValueLabel;

    public AnalyticsPanel(DataService dataService) {
        this.dataService = dataService;
        setLayout(new BorderLayout());
        setBackground(new Color(241, 245, 249));
        setBorder(new EmptyBorder(30, 40, 30, 40));

        // Header
        JLabel headerLabel = new JLabel("Analytics Dashboard");
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        headerLabel.setForeground(new Color(15, 23, 42));
        add(headerLabel, BorderLayout.NORTH);

        JPanel mainContent = new JPanel();
        mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
        mainContent.setBackground(new Color(241, 245, 249));

        // Stats Panel (Removed M2 cards)
        JPanel statsPanel = new JPanel(new GridLayout(2, 2, 30, 30));
        statsPanel.setBackground(new Color(241, 245, 249));
        statsPanel.setBorder(new EmptyBorder(20, 0, 20, 0));

        shipmentsValueLabel = new JLabel();
        inventoryValueLabel = new JLabel();
        warehousesValueLabel = new JLabel();
        routesValueLabel = new JLabel();

        statsPanel.add(createStatCard("Total Shipments", shipmentsValueLabel, new Color(59, 130, 246)));
        statsPanel.add(createStatCard("Total Inventory Units", inventoryValueLabel, new Color(16, 185, 129)));
        statsPanel.add(createStatCard("Active Warehouses", warehousesValueLabel, new Color(245, 158, 11)));
        statsPanel.add(createStatCard("Monitored Routes", routesValueLabel, new Color(139, 92, 246)));

        refreshAnalytics(); // Load initial data

        mainContent.add(statsPanel);

        mainContent.add(Box.createRigidArea(new Dimension(0, 30)));

        // Large Professional Buttons Panel
        JPanel actionPanel = new JPanel(new GridLayout(1, 3, 30, 0));
        actionPanel.setBackground(new Color(241, 245, 249));

        JButton btnDelivery = createLargeActionButton("Delivery Volume Analytics", "Segment Tree",
                new Color(236, 72, 153));
        JButton btnInventory = createLargeActionButton("Inventory Movement Analytics", "Fenwick Tree",
                new Color(14, 165, 233));
        JButton btnBPlus = createLargeActionButton("B+ Tree Range Queries", "Advanced Search", new Color(99, 102, 241));

        actionPanel.add(btnDelivery);
        actionPanel.add(btnInventory);
        actionPanel.add(btnBPlus);

        mainContent.add(actionPanel);

        JScrollPane scrollPane = new JScrollPane(mainContent);
        scrollPane.setBorder(null);
        scrollPane.setBackground(new Color(241, 245, 249));

        add(scrollPane, BorderLayout.CENTER);

        // Actions
        btnDelivery.addActionListener(e -> showDeliveryVolumeDialog(dataService));
        btnInventory.addActionListener(e -> showInventoryMovementDialog(dataService));
        btnBPlus.addActionListener(e -> showBPlusTreeDialog(dataService));
    }

    private JButton createLargeActionButton(String title, String subtitle, Color color) {
        JButton btn = new JButton("<html><center><span style='font-size:18px; font-weight:bold;'>" + title
                + "</span><br><br><span style='font-size:14px; font-weight:normal;'>" + subtitle
                + "</span></center></html>");
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setPreferredSize(new Dimension(200, 120));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void showDeliveryVolumeDialog(DataService dataService) {
        JDialog dialog = new JDialog((JFrame) SwingUtilities.getWindowAncestor(this),
                "Delivery Volume Analytics (Segment Tree)", true);
        dialog.setSize(750, 650);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(20, 20));
        dialog.getContentPane().setBackground(Color.WHITE);

        String[] columns = { "Day", "Deliveries" };
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        for (int i = 0; i < 7; i++) {
            model.addRow(new Object[] { "Day " + (i + 1), dataService.getSegmentTree().rangeSumQuery(i, i) });
        }

        JTable table = new JTable(model);
        table.setRowHeight(35);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        JPanel updateContainer = new JPanel(new BorderLayout());
        updateContainer.setBackground(Color.WHITE);
        updateContainer.setBorder(new EmptyBorder(10, 20, 0, 20));
        
        JLabel updateTitle = new JLabel("Update Daily Delivery Data");
        updateTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        updateTitle.setForeground(new Color(15, 23, 42));
        updateTitle.setBorder(new EmptyBorder(0, 0, 10, 0));
        updateContainer.add(updateTitle, BorderLayout.NORTH);
        
        JPanel updatePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        updatePanel.setBackground(new Color(241, 245, 249));
        updatePanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        updateContainer.add(updatePanel, BorderLayout.CENTER);
        
        JComboBox<String> dayCombo = new JComboBox<>(new String[]{"Day 1", "Day 2", "Day 3", "Day 4", "Day 5", "Day 6", "Day 7"});
        dayCombo.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        
        JTextField updateField = new JTextField(6);
        updateField.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        
        JButton updateBtn = new JButton("Update Delivery Data");
        updateBtn.setFont(new Font("SansSerif", Font.BOLD, 15));
        updateBtn.setBackground(new Color(243, 156, 18)); // Orange-ish
        updateBtn.setForeground(Color.BLACK);
        updateBtn.setPreferredSize(new Dimension(200, 40));
        updateBtn.setOpaque(true);
        updateBtn.setContentAreaFilled(true);
        updateBtn.setFocusPainted(false);
        
        updatePanel.add(new JLabel("Select Day:"));
        updatePanel.add(dayCombo);
        updatePanel.add(new JLabel("New Value:"));
        updatePanel.add(updateField);
        updatePanel.add(updateBtn);
        
        updateBtn.addActionListener(ev -> {
            try {
                int dayIdx = dayCombo.getSelectedIndex();
                int newVal = Integer.parseInt(updateField.getText().trim());
                dataService.getSegmentTree().updateValue(dayIdx, newVal);
                model.setValueAt(newVal, dayIdx, 1);
                JOptionPane.showMessageDialog(dialog, "Delivery data updated successfully for Day " + (dayIdx + 1), "Update Success", JOptionPane.INFORMATION_MESSAGE);
                updateField.setText("");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid input. Please enter numbers.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 10));
        inputPanel.setBackground(Color.WHITE);

        JTextField startField = new JTextField(5);
        JTextField endField = new JTextField(5);
        startField.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        endField.setFont(new Font("Segoe UI", Font.PLAIN, 18));

        JLabel startLabel = new JLabel("Start Day (1-7):");
        JLabel endLabel = new JLabel("End Day (1-7):");
        startLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        endLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));

        inputPanel.add(startLabel);
        inputPanel.add(startField);
        inputPanel.add(endLabel);
        inputPanel.add(endField);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 10));
        btnPanel.setBackground(Color.WHITE);

        JButton calcBtn = new JButton("Calculate Delivery Range");
        calcBtn.setFont(new Font("SansSerif", Font.BOLD, 15));
        calcBtn.setPreferredSize(new Dimension(220, 45));
        calcBtn.setEnabled(true);
        calcBtn.setForeground(Color.BLACK);
        calcBtn.setBackground(new Color(52, 152, 219));
        calcBtn.setOpaque(true);
        calcBtn.setContentAreaFilled(true);
        calcBtn.setFocusPainted(false);
        btnPanel.add(calcBtn);

        JPanel resultPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 10));
        resultPanel.setBackground(Color.WHITE);

        JLabel resultLabel = new JLabel("Total Deliveries for Selected Range = --", SwingConstants.CENTER);
        resultLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        resultLabel.setForeground(new Color(15, 23, 42));
        resultPanel.add(resultLabel);

        bottomPanel.add(inputPanel);
        bottomPanel.add(btnPanel);
        bottomPanel.add(resultPanel);

        calcBtn.addActionListener(ev -> {
            try {
                int start = Integer.parseInt(startField.getText().trim());
                int end = Integer.parseInt(endField.getText().trim());
                if (start >= 1 && end <= 7 && start <= end) {
                    int sum = dataService.getSegmentTree().rangeSumQuery(start - 1, end - 1);
                    resultLabel.setText("Total Deliveries for Selected Range = " + sum);
                } else {
                    JOptionPane.showMessageDialog(dialog,
                            "Invalid range! Enter valid days where Start <= End and within 1-7.", "Validation Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(dialog, "Invalid input. Please enter numbers.", "Input Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel tableContainer = new JPanel(new BorderLayout());
        tableContainer.setBackground(Color.WHITE);
        tableContainer.setBorder(new EmptyBorder(10, 20, 0, 20));
        
        JLabel tableTitle = new JLabel("Daily Delivery Records");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        tableTitle.setForeground(new Color(15, 23, 42));
        tableTitle.setBorder(new EmptyBorder(0, 0, 10, 0));
        tableContainer.add(tableTitle, BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        scrollPane.getViewport().setBackground(Color.WHITE);
        tableContainer.add(scrollPane, BorderLayout.CENTER);

        dialog.add(updateContainer, BorderLayout.NORTH);
        dialog.add(tableContainer, BorderLayout.CENTER);
        dialog.add(bottomPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void showInventoryMovementDialog(DataService dataService) {
        JDialog dialog = new JDialog((JFrame) SwingUtilities.getWindowAncestor(this),
                "Inventory Movement Analytics (Fenwick Tree)", true);
        dialog.setSize(750, 650);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(20, 20));
        dialog.getContentPane().setBackground(Color.WHITE);

        String[] columns = { "Day", "Inventory Movement" };
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        for (int i = 0; i < 6; i++) {
            int val = dataService.getFenwickTree().rangeSum(i, i);
            model.addRow(new Object[] { "Day " + (i + 1), (val > 0 ? "+" : "") + val });
        }

        JTable table = new JTable(model);
        table.setRowHeight(35);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        JPanel updateContainer = new JPanel(new BorderLayout());
        updateContainer.setBackground(Color.WHITE);
        updateContainer.setBorder(new EmptyBorder(10, 20, 0, 20));
        
        JLabel updateTitle = new JLabel("Update Inventory Movement Data");
        updateTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        updateTitle.setForeground(new Color(15, 23, 42));
        updateTitle.setBorder(new EmptyBorder(0, 0, 10, 0));
        updateContainer.add(updateTitle, BorderLayout.NORTH);
        
        JPanel updatePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        updatePanel.setBackground(new Color(241, 245, 249));
        updatePanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        updateContainer.add(updatePanel, BorderLayout.CENTER);
        
        JComboBox<String> dayCombo = new JComboBox<>(new String[]{"Day 1", "Day 2", "Day 3", "Day 4", "Day 5", "Day 6"});
        dayCombo.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        
        JTextField updateField = new JTextField(6);
        updateField.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        
        JButton updateBtn = new JButton("Update Inventory Data");
        updateBtn.setFont(new Font("SansSerif", Font.BOLD, 15));
        updateBtn.setBackground(new Color(243, 156, 18));
        updateBtn.setForeground(Color.BLACK);
        updateBtn.setPreferredSize(new Dimension(200, 40));
        updateBtn.setOpaque(true);
        updateBtn.setContentAreaFilled(true);
        updateBtn.setFocusPainted(false);
        
        updatePanel.add(new JLabel("Select Day:"));
        updatePanel.add(dayCombo);
        updatePanel.add(new JLabel("New Movement:"));
        updatePanel.add(updateField);
        updatePanel.add(updateBtn);
        
        updateBtn.addActionListener(ev -> {
            try {
                int dayIdx = dayCombo.getSelectedIndex();
                int newVal = Integer.parseInt(updateField.getText().trim());
                int currentVal = dataService.getFenwickTree().rangeSum(dayIdx, dayIdx);
                dataService.getFenwickTree().setValue(dayIdx, currentVal, newVal);
                model.setValueAt((newVal > 0 ? "+" : "") + newVal, dayIdx, 1);
                JOptionPane.showMessageDialog(dialog, "Inventory data updated successfully for Day " + (dayIdx + 1), "Update Success", JOptionPane.INFORMATION_MESSAGE);
                updateField.setText("");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid input. Please enter valid integer numbers (e.g., +5, -3).", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 10));
        inputPanel.setBackground(Color.WHITE);

        JTextField startField = new JTextField(5);
        JTextField endField = new JTextField(5);
        startField.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        endField.setFont(new Font("Segoe UI", Font.PLAIN, 18));

        JLabel startLabel = new JLabel("Start Day (1-6):");
        JLabel endLabel = new JLabel("End Day (1-6):");
        startLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        endLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));

        inputPanel.add(startLabel);
        inputPanel.add(startField);
        inputPanel.add(endLabel);
        inputPanel.add(endField);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 10));
        btnPanel.setBackground(Color.WHITE);

        JButton calcBtn = new JButton("Calculate Inventory Range");
        calcBtn.setFont(new Font("SansSerif", Font.BOLD, 15));
        calcBtn.setPreferredSize(new Dimension(220, 45));
        calcBtn.setEnabled(true);
        calcBtn.setForeground(Color.BLACK);
        calcBtn.setBackground(new Color(52, 152, 219));
        calcBtn.setOpaque(true);
        calcBtn.setContentAreaFilled(true);
        calcBtn.setFocusPainted(false);
        btnPanel.add(calcBtn);

        JPanel resultPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 10));
        resultPanel.setBackground(Color.WHITE);

        JLabel resultLabel = new JLabel("Total Inventory Movement = --", SwingConstants.CENTER);
        resultLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        resultLabel.setForeground(new Color(15, 23, 42));
        resultPanel.add(resultLabel);

        bottomPanel.add(inputPanel);
        bottomPanel.add(btnPanel);
        bottomPanel.add(resultPanel);

        calcBtn.addActionListener(ev -> {
            try {
                int start = Integer.parseInt(startField.getText().trim());
                int end = Integer.parseInt(endField.getText().trim());
                if (start >= 1 && end <= 6 && start <= end) {
                    int sum = dataService.getFenwickTree().rangeSum(start - 1, end - 1);
                    resultLabel.setText("Total Inventory Movement = " + (sum > 0 ? "+" + sum : sum));
                } else {
                    JOptionPane.showMessageDialog(dialog,
                            "Invalid range! Enter valid days where Start <= End and within 1-6.", "Validation Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(dialog, "Invalid input. Please enter numbers.", "Input Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel tableContainer = new JPanel(new BorderLayout());
        tableContainer.setBackground(Color.WHITE);
        tableContainer.setBorder(new EmptyBorder(10, 20, 0, 20));
        
        JLabel tableTitle = new JLabel("Daily Inventory Movement Records");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        tableTitle.setForeground(new Color(15, 23, 42));
        tableTitle.setBorder(new EmptyBorder(0, 0, 10, 0));
        tableContainer.add(tableTitle, BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        scrollPane.getViewport().setBackground(Color.WHITE);
        tableContainer.add(scrollPane, BorderLayout.CENTER);

        dialog.add(updateContainer, BorderLayout.NORTH);
        dialog.add(tableContainer, BorderLayout.CENTER);
        dialog.add(bottomPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void showBPlusTreeDialog(DataService dataService) {
        JDialog dialog = new JDialog((JFrame) SwingUtilities.getWindowAncestor(this), "B+ Tree Range Query Analytics",
                true);
        dialog.setSize(850, 650);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(Color.WHITE);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 16));
        tabbedPane.setBackground(Color.WHITE);

        // Tab 1: Warehouse Range
        JPanel warehousePanel = new JPanel(new BorderLayout());
        warehousePanel.setBackground(Color.WHITE);

        JPanel wTopPanel = new JPanel();
        wTopPanel.setLayout(new BoxLayout(wTopPanel, BoxLayout.Y_AXIS));
        wTopPanel.setBackground(new Color(241, 245, 249));
        wTopPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel wInputPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        wInputPanel.setBackground(new Color(241, 245, 249));

        JTextField fromW = new JTextField(8);
        JTextField toW = new JTextField(8);
        fromW.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        toW.setFont(new Font("Segoe UI", Font.PLAIN, 18));

        JLabel wLabel1 = new JLabel("From Warehouse ID:");
        wLabel1.setFont(new Font("Segoe UI", Font.BOLD, 16));
        JLabel wLabel2 = new JLabel("To Warehouse ID:");
        wLabel2.setFont(new Font("Segoe UI", Font.BOLD, 16));

        wInputPanel.add(wLabel1);
        wInputPanel.add(fromW);
        wInputPanel.add(wLabel2);
        wInputPanel.add(toW);

        JPanel wBtnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        wBtnPanel.setBackground(new Color(241, 245, 249));

        JButton wBtn = new JButton("Search Warehouses");
        wBtn.setFont(new Font("SansSerif", Font.BOLD, 15));
        wBtn.setPreferredSize(new Dimension(220, 45));
        wBtn.setEnabled(true);
        wBtn.setForeground(Color.BLACK);
        wBtn.setBackground(new Color(52, 152, 219));
        wBtn.setOpaque(true);
        wBtn.setContentAreaFilled(true);
        wBtn.setFocusPainted(false);
        wBtnPanel.add(wBtn);

        wTopPanel.add(wInputPanel);
        wTopPanel.add(wBtnPanel);

        DefaultTableModel wModel = new DefaultTableModel(new String[] { "ID", "Name", "City" }, 0);
        JTable wTable = new JTable(wModel);
        wTable.setRowHeight(35);
        wTable.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        wTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 16));

        wBtn.addActionListener(e -> {
            wModel.setRowCount(0);
            if (fromW.getText().trim().isEmpty() || toW.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please enter both From and To Warehouse IDs.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            List<Warehouse> res = dataService.getBPlusWarehouse().rangeQuery(fromW.getText().trim(),
                    toW.getText().trim());
            if (res.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "No warehouses found in this range.", "No Results",
                        JOptionPane.INFORMATION_MESSAGE);
            }
            for (Warehouse w : res) {
                wModel.addRow(new Object[] { w.getWarehouseId(), w.getWarehouseName(), w.getCity() });
            }
        });

        JScrollPane wScroll = new JScrollPane(wTable);
        wScroll.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        wScroll.getViewport().setBackground(Color.WHITE);

        warehousePanel.add(wTopPanel, BorderLayout.NORTH);
        warehousePanel.add(wScroll, BorderLayout.CENTER);

        // Tab 2: Product Range
        JPanel productPanel = new JPanel(new BorderLayout());
        productPanel.setBackground(Color.WHITE);

        JPanel pTopPanel = new JPanel();
        pTopPanel.setLayout(new BoxLayout(pTopPanel, BoxLayout.Y_AXIS));
        pTopPanel.setBackground(new Color(241, 245, 249));
        pTopPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel pInputPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        pInputPanel.setBackground(new Color(241, 245, 249));

        JTextField minQty = new JTextField(8);
        JTextField maxQty = new JTextField(8);
        minQty.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        maxQty.setFont(new Font("Segoe UI", Font.PLAIN, 18));

        JLabel pLabel1 = new JLabel("Minimum Quantity:");
        pLabel1.setFont(new Font("Segoe UI", Font.BOLD, 16));
        JLabel pLabel2 = new JLabel("Maximum Quantity:");
        pLabel2.setFont(new Font("Segoe UI", Font.BOLD, 16));

        pInputPanel.add(pLabel1);
        pInputPanel.add(minQty);
        pInputPanel.add(pLabel2);
        pInputPanel.add(maxQty);

        JPanel pBtnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pBtnPanel.setBackground(new Color(241, 245, 249));

        JButton pBtn = new JButton("Search Products");
        pBtn.setFont(new Font("SansSerif", Font.BOLD, 15));
        pBtn.setPreferredSize(new Dimension(220, 45));
        pBtn.setEnabled(true);
        pBtn.setForeground(Color.BLACK);
        pBtn.setBackground(new Color(52, 152, 219));
        pBtn.setOpaque(true);
        pBtn.setContentAreaFilled(true);
        pBtn.setFocusPainted(false);
        pBtnPanel.add(pBtn);

        pTopPanel.add(pInputPanel);
        pTopPanel.add(pBtnPanel);

        DefaultTableModel pModel = new DefaultTableModel(new String[] { "ID", "Name", "Quantity" }, 0);
        JTable pTable = new JTable(pModel);
        pTable.setRowHeight(35);
        pTable.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        pTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 16));

        pBtn.addActionListener(e -> {
            try {
                pModel.setRowCount(0);
                int min = Integer.parseInt(minQty.getText().trim());
                int max = Integer.parseInt(maxQty.getText().trim());
                if (min > max) {
                    JOptionPane.showMessageDialog(dialog, "Minimum Quantity cannot be greater than Maximum Quantity.",
                            "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                List<Product> res = dataService.getBPlusProduct().rangeQuery(min, max);
                if (res.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "No products found in this quantity range.", "No Results",
                            JOptionPane.INFORMATION_MESSAGE);
                }
                for (Product p : res) {
                    pModel.addRow(new Object[] { p.getProductId(), p.getProductName(), p.getQuantity() });
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid quantity. Please enter numeric values.", "Input Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        JScrollPane pScroll = new JScrollPane(pTable);
        pScroll.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        pScroll.getViewport().setBackground(Color.WHITE);

        productPanel.add(pTopPanel, BorderLayout.NORTH);
        productPanel.add(pScroll, BorderLayout.CENTER);

        tabbedPane.addTab("Warehouse Range Query", warehousePanel);
        tabbedPane.addTab("Product Quantity Range Query", productPanel);

        dialog.add(tabbedPane);
        dialog.setVisible(true);
    }

    public void refreshAnalytics() {
        shipmentsValueLabel.setText(String.valueOf(dataService.getShipments().size()));
        inventoryValueLabel.setText(String.valueOf(
                dataService.getInventory().stream().mapToInt(com.smartlogix.model.Product::getQuantity).sum()));
        warehousesValueLabel.setText(String.valueOf(dataService.getWarehouses().size()));
        routesValueLabel.setText(String.valueOf(dataService.getRoutes().size()));
        repaint();
        revalidate();
    }

    private JPanel createStatCard(String title, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1, true),
                new EmptyBorder(30, 30, 30, 30)));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        titleLabel.setForeground(new Color(100, 116, 139));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 48));
        valueLabel.setForeground(accentColor);
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(titleLabel);
        card.add(Box.createRigidArea(new Dimension(0, 15)));
        card.add(valueLabel);

        return card;
    }
}
