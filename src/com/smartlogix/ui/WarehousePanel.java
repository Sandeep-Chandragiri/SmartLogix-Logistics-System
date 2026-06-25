package com.smartlogix.ui;

import com.smartlogix.model.Warehouse;
import com.smartlogix.service.DataService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

public class WarehousePanel extends JPanel {

    public WarehousePanel(DataService dataService, AnalyticsPanel analyticsPanel) {
        setLayout(new BorderLayout());
        setBackground(new Color(241, 245, 249));
        setBorder(new EmptyBorder(30, 40, 30, 40));

        // Header Panel
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(new Color(241, 245, 249));
        headerPanel.setBorder(new EmptyBorder(0, 0, 20, 0));

        JLabel headerLabel = new JLabel("Warehouse Management");
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        headerLabel.setForeground(new Color(15, 23, 42));
        headerLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        headerPanel.add(headerLabel);
        
        headerPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        // Buttons Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        buttonPanel.setBackground(new Color(241, 245, 249));
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnAdd = createButton("Add Warehouse", new Color(16, 185, 129));
        JButton btnSearch = createButton("Search Warehouse", new Color(59, 130, 246));
        JButton btnDelete = createButton("Delete Warehouse", new Color(239, 68, 68));
        JButton btnViewAll = createButton("View Warehouses", new Color(99, 102, 241));

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnSearch);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnViewAll);

        headerPanel.add(buttonPanel);
        add(headerPanel, BorderLayout.NORTH);

        // Table Model
        String[] columnNames = {"Warehouse ID", "Warehouse Name", "City Location"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0);

        // Table styling
        JTable table = new JTable(model);
        table.setRowHeight(40);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(new Color(226, 232, 240));

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 16));
        header.setBackground(new Color(255, 255, 255));
        header.setForeground(new Color(100, 116, 139));
        header.setPreferredSize(new Dimension(100, 50));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        scrollPane.getViewport().setBackground(Color.WHITE);

        add(scrollPane, BorderLayout.CENTER);

        // Initial Load
        loadTableData(model, dataService.getWarehouses());

        // Button Actions
        btnViewAll.addActionListener(e -> {
            loadTableData(model, dataService.getWarehouseTree().displayWarehouses());
        });

        btnAdd.addActionListener(e -> {
            JTextField idField = new JTextField();
            JTextField nameField = new JTextField();
            JTextField cityField = new JTextField();
            
            JLabel formatLabel = new JLabel("Example: W001");
            formatLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
            formatLabel.setForeground(Color.GRAY);
            
            JPanel idPanel = new JPanel(new BorderLayout());
            idPanel.add(idField, BorderLayout.CENTER);
            idPanel.add(formatLabel, BorderLayout.SOUTH);

            Object[] message = {
                "Warehouse ID:", idPanel,
                "Warehouse Name:", nameField,
                "City:", cityField
            };
            int option = JOptionPane.showConfirmDialog(this, message, "Add Warehouse", JOptionPane.OK_CANCEL_OPTION);
            if (option == JOptionPane.OK_OPTION) {
                String id = idField.getText().trim();
                String name = nameField.getText().trim();
                String city = cityField.getText().trim();

                // 1. Empty fields validation
                if (id.isEmpty() || name.isEmpty() || city.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please complete all required fields.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // 2. Format validation
                if (!id.matches("^W\\d+$")) {
                    String errorMsg = "Invalid Warehouse ID Format.\n\nWarehouse ID must follow:\n\nW1\nW002\nW123\n\nFormat: W + numbers.";
                    JOptionPane.showMessageDialog(this, errorMsg, "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // 3. Duplicate validation
                boolean exists = false;
                for (Warehouse w : dataService.getWarehouses()) {
                    if (w.getWarehouseId().equalsIgnoreCase(id)) {
                        exists = true;
                        break;
                    }
                }
                if (exists) {
                    JOptionPane.showMessageDialog(this, "Warehouse ID already exists.\n\nPlease enter a unique Warehouse ID.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                Warehouse w = new Warehouse(id, name, city);
                dataService.getWarehouseTree().insertWarehouse(w);
                dataService.getBPlusWarehouse().insert(w.getWarehouseId(), w);
                loadTableData(model, dataService.getWarehouseTree().displayWarehouses());
                if (analyticsPanel != null) analyticsPanel.refreshAnalytics();
                JOptionPane.showMessageDialog(this, "Warehouse added to B-Tree successfully!");
            }
        });

        btnSearch.addActionListener(e -> {
            String id = JOptionPane.showInputDialog(this, "Enter Warehouse ID to search:");
            if (id != null && !id.trim().isEmpty()) {
                Warehouse w = dataService.getWarehouseTree().searchWarehouse(id.trim());
                if (w != null) {
                    model.setRowCount(0);
                    model.addRow(new Object[]{w.getWarehouseId(), w.getWarehouseName(), w.getCity()});
                } else {
                    JOptionPane.showMessageDialog(this, "Warehouse not found in B-Tree.");
                }
            }
        });

        btnDelete.addActionListener(e -> {
            String id = JOptionPane.showInputDialog(this, "Enter Warehouse ID to delete:");
            if (id != null && !id.trim().isEmpty()) {
                Warehouse w = dataService.getWarehouseTree().searchWarehouse(id.trim());
                if (w != null) {
                    dataService.getWarehouseTree().deleteWarehouse(id.trim());
                    loadTableData(model, dataService.getWarehouseTree().displayWarehouses());
                    if (analyticsPanel != null) analyticsPanel.refreshAnalytics();
                    JOptionPane.showMessageDialog(this, "Warehouse deleted from B-Tree successfully!");
                } else {
                    JOptionPane.showMessageDialog(this, "Warehouse not found.");
                }
            }
        });
    }

    private void loadTableData(DefaultTableModel model, List<Warehouse> warehouses) {
        model.setRowCount(0);
        for (Warehouse w : warehouses) {
            model.addRow(new Object[]{w.getWarehouseId(), w.getWarehouseName(), w.getCity()});
        }
    }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
}
