package com.smartlogix.ui;

import com.smartlogix.model.Product;
import com.smartlogix.service.DataService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

public class InventoryPanel extends JPanel {

    public InventoryPanel(DataService dataService, AnalyticsPanel analyticsPanel) {
        setLayout(new BorderLayout());
        setBackground(new Color(241, 245, 249));
        setBorder(new EmptyBorder(30, 40, 30, 40));

        // Header Panel
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(new Color(241, 245, 249));
        headerPanel.setBorder(new EmptyBorder(0, 0, 20, 0));

        JLabel headerLabel = new JLabel("Inventory Management");
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        headerLabel.setForeground(new Color(15, 23, 42));
        headerLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        headerPanel.add(headerLabel);
        
        headerPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        // Buttons Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        buttonPanel.setBackground(new Color(241, 245, 249));
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnAdd = createButton("Add Product", new Color(16, 185, 129));
        JButton btnSearch = createButton("Search Product", new Color(59, 130, 246));
        JButton btnUpdate = createButton("Update Quantity", new Color(245, 158, 11));
        JButton btnDelete = createButton("Delete Product", new Color(239, 68, 68));
        JButton btnViewAll = createButton("View Inventory", new Color(99, 102, 241));

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnSearch);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnViewAll);

        headerPanel.add(buttonPanel);
        add(headerPanel, BorderLayout.NORTH);

        // Table Model
        String[] columnNames = {"Product ID", "Product Name", "Quantity in Stock"};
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
        loadTableData(model, dataService.getInventory());

        // Button Actions
        btnViewAll.addActionListener(e -> {
            loadTableData(model, dataService.getInventoryTree().inorderTraversal());
        });

        btnAdd.addActionListener(e -> {
            JTextField idField = new JTextField();
            JTextField nameField = new JTextField();
            JTextField qtyField = new JTextField();
            Object[] message = {
                "Product ID:", idField,
                "Product Name:", nameField,
                "Quantity:", qtyField
            };
            int option = JOptionPane.showConfirmDialog(this, message, "Add Product", JOptionPane.OK_CANCEL_OPTION);
            if (option == JOptionPane.OK_OPTION) {
                String id = idField.getText().trim();
                String name = nameField.getText().trim();
                String qtyStr = qtyField.getText().trim();

                if (id.isEmpty() || name.isEmpty() || qtyStr.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "All fields are required.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (!id.matches("^P\\d+$")) {
                    String errorMsg = "Invalid Product ID format.\n\nProduct IDs must start with 'P' followed by numbers.\n\nExamples:\nP1\nP100\nP9999";
                    JOptionPane.showMessageDialog(this, errorMsg, "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (dataService.getInventoryTree().searchProduct(id) != null) {
                    JOptionPane.showMessageDialog(this, "Product ID already exists.\n\nPlease enter a unique Product ID.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                try {
                    int qty = Integer.parseInt(qtyStr);
                    if (qty < 0) {
                        JOptionPane.showMessageDialog(this, "Quantity must be a valid non-negative integer.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    Product p = new Product(id, name, qty);
                    boolean added = dataService.addProduct(p);
                    if (added) {
                        loadTableData(model, dataService.getInventoryTree().inorderTraversal());
                        if (analyticsPanel != null) analyticsPanel.refreshAnalytics();
                        JOptionPane.showMessageDialog(this, "Product added successfully!");
                    } else {
                        JOptionPane.showMessageDialog(this, "Product ID already exists.\n\nPlease enter a unique Product ID.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Quantity must be a valid non-negative integer.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnSearch.addActionListener(e -> {
            String id = JOptionPane.showInputDialog(this, "Enter Product ID to search:");
            if (id != null && !id.trim().isEmpty()) {
                Product p = dataService.getInventoryTree().searchProduct(id.trim());
                if (p != null) {
                    model.setRowCount(0);
                    model.addRow(new Object[]{p.getProductId(), p.getProductName(), p.getQuantity()});
                } else {
                    JOptionPane.showMessageDialog(this, "Product not found.");
                }
            }
        });

        btnUpdate.addActionListener(e -> {
            JTextField idField = new JTextField();
            JTextField qtyField = new JTextField();
            Object[] message = {
                "Product ID:", idField,
                "New Quantity:", qtyField
            };
            int option = JOptionPane.showConfirmDialog(this, message, "Update Quantity", JOptionPane.OK_CANCEL_OPTION);
            if (option == JOptionPane.OK_OPTION) {
                try {
                    int qty = Integer.parseInt(qtyField.getText().trim());
                    boolean success = dataService.getInventoryTree().updateQuantity(idField.getText().trim(), qty);
                    if (success) {
                        loadTableData(model, dataService.getInventoryTree().inorderTraversal());
                        if (analyticsPanel != null) analyticsPanel.refreshAnalytics();
                        JOptionPane.showMessageDialog(this, "Quantity updated successfully!");
                    } else {
                        JOptionPane.showMessageDialog(this, "Product not found.");
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Invalid quantity format.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnDelete.addActionListener(e -> {
            String id = JOptionPane.showInputDialog(this, "Enter Product ID to delete:");
            if (id != null && !id.trim().isEmpty()) {
                Product p = dataService.getInventoryTree().searchProduct(id.trim());
                if (p != null) {
                    dataService.getInventoryTree().deleteProduct(id.trim());
                    loadTableData(model, dataService.getInventoryTree().inorderTraversal());
                    if (analyticsPanel != null) analyticsPanel.refreshAnalytics();
                    JOptionPane.showMessageDialog(this, "Product deleted successfully!");
                } else {
                    JOptionPane.showMessageDialog(this, "Product not found.");
                }
            }
        });
    }

    private void loadTableData(DefaultTableModel model, List<Product> products) {
        model.setRowCount(0);
        for (Product p : products) {
            model.addRow(new Object[]{p.getProductId(), p.getProductName(), p.getQuantity()});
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
