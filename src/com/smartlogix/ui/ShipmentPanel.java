package com.smartlogix.ui;

import com.smartlogix.model.Shipment;
import com.smartlogix.service.DataService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

public class ShipmentPanel extends JPanel {

    public ShipmentPanel(DataService dataService, AnalyticsPanel analyticsPanel) {
        setLayout(new BorderLayout());
        setBackground(new Color(241, 245, 249));
        setBorder(new EmptyBorder(30, 40, 30, 40));

        // Header Panel
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(new Color(241, 245, 249));
        headerPanel.setBorder(new EmptyBorder(0, 0, 20, 0));

        JLabel headerLabel = new JLabel("Shipment Management");
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        headerLabel.setForeground(new Color(15, 23, 42));
        headerLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        headerPanel.add(headerLabel);
        
        headerPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        // Buttons Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        buttonPanel.setBackground(new Color(241, 245, 249));
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnAdd = createButton("Add Shipment", new Color(16, 185, 129));
        JButton btnSearch = createButton("Search Shipment", new Color(59, 130, 246));
        JButton btnDelete = createButton("Delete Shipment", new Color(239, 68, 68));
        JButton btnUpdatePriority = createButton("Update Priority", new Color(245, 158, 11));
        JButton btnViewAll = createButton("View All Shipments", new Color(99, 102, 241));

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnSearch);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnUpdatePriority);
        buttonPanel.add(btnViewAll);

        headerPanel.add(buttonPanel);

        // New Sorting Section Header
        JLabel sortLabel = new JLabel("Sorting & Ranking Algorithms");
        sortLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        sortLabel.setForeground(new Color(15, 23, 42));
        sortLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        // Sorting Buttons Panel
        JPanel sortButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        sortButtonPanel.setBackground(new Color(241, 245, 249));
        sortButtonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnMerge = createButton("<html><center><b>Sort Shipments</b><br><span style='font-size:70%;font-weight:normal'>Merge Sort</span></center></html>", new Color(16, 185, 129));
        JButton btnQuick = createButton("<html><center><b>Rank Shipments</b><br><span style='font-size:70%;font-weight:normal'>Quick Sort</span></center></html>", new Color(59, 130, 246));
        JButton btnHeap = createButton("<html><center><b>Prioritize Urgent</b><br><span style='font-size:70%;font-weight:normal'>Heap Sort</span></center></html>", new Color(245, 158, 11));
        JButton btnRadix = createButton("<html><center><b>Organize IDs</b><br><span style='font-size:70%;font-weight:normal'>Radix Sort</span></center></html>", new Color(139, 92, 246));

        sortButtonPanel.add(btnMerge);
        sortButtonPanel.add(btnQuick);
        sortButtonPanel.add(btnHeap);
        sortButtonPanel.add(btnRadix);

        headerPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        headerPanel.add(sortLabel);
        headerPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        headerPanel.add(sortButtonPanel);

        add(headerPanel, BorderLayout.NORTH);

        // Table Model
        String[] columnNames = {"Shipment ID", "Customer Name", "Source", "Destination", "Status", "Priority", "Rank"};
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
        loadTableData(model, dataService.getShipments());

        // Button Actions
        btnViewAll.addActionListener(e -> {
            loadTableData(model, dataService.getShipments());
        });

        btnAdd.addActionListener(e -> {
            JTextField idField = new JTextField();
            JTextField nameField = new JTextField();
            
            // Generate dropdown items dynamically
            List<com.smartlogix.model.Warehouse> warehouses = dataService.getWarehouses();
            String[] warehouseOptions = new String[warehouses.size() + 1];
            warehouseOptions[0] = ""; // Empty default option
            for (int i = 0; i < warehouses.size(); i++) {
                com.smartlogix.model.Warehouse w = warehouses.get(i);
                warehouseOptions[i + 1] = w.getWarehouseId() + " - " + w.getCity();
            }
            JComboBox<String> srcBox = new JComboBox<>(warehouseOptions);
            
            JTextField destField = new JTextField();
            JTextField statusField = new JTextField();
            
            String[] priorities = {"1 - Low", "2 - Medium", "3 - High", "4 - Critical", "5 - Emergency"};
            JComboBox<String> priorityBox = new JComboBox<>(priorities);
            priorityBox.setSelectedIndex(2); // Default to 3 - High
            
            Object[] message = {
                "Shipment ID:", idField,
                "Customer Name:", nameField,
                "Source Warehouse:", srcBox,
                "Destination:", destField,
                "Status:", statusField,
                "Priority:", priorityBox
            };
            
            int option = JOptionPane.showConfirmDialog(this, message, "Add Shipment", JOptionPane.OK_CANCEL_OPTION);
            if (option == JOptionPane.OK_OPTION) {
                String id = idField.getText().trim();
                String name = nameField.getText().trim();
                String srcSelection = srcBox.getSelectedItem() != null ? srcBox.getSelectedItem().toString().trim() : "";
                String dest = destField.getText().trim();
                String status = statusField.getText().trim();

                // 1. Empty Fields Validation
                if (id.isEmpty() || name.isEmpty() || srcSelection.isEmpty() || dest.isEmpty() || status.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "All fields are required!", "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // 2. Shipment ID Validation
                if (!id.matches("^SHP-\\d{3}$")) {
                    JOptionPane.showMessageDialog(this, "Invalid Shipment ID!\nExample: SHP-101", "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // Parse selected ID and City
                String[] parts = srcSelection.split(" - ");
                if (parts.length < 2) {
                    JOptionPane.showMessageDialog(this, "All fields are required!", "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                String srcId = parts[0].trim();
                String srcCity = parts[1].trim();

                // 3. Source Warehouse Validation
                boolean sourceExists = false;
                for (com.smartlogix.model.Warehouse w : warehouses) {
                    if (w.getWarehouseId().equals(srcId)) {
                        sourceExists = true;
                        break;
                    }
                }

                if (!sourceExists) {
                    JOptionPane.showMessageDialog(this, "Warehouse Not Found!\nPlease select a valid warehouse.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // Insert using the City Name instead of Warehouse ID
                int priority = priorityBox.getSelectedIndex() + 1;
                Shipment s = new Shipment(id, name, srcCity, dest, status, priority);
                dataService.addShipment(s);
                loadTableData(model, dataService.getShipments());
                if (analyticsPanel != null) analyticsPanel.refreshAnalytics();
                JOptionPane.showMessageDialog(this, "Shipment added successfully!");
            }
        });

        btnUpdatePriority.addActionListener(e -> {
            JTextField idField = new JTextField();
            String[] priorities = {"1 - Low", "2 - Medium", "3 - High", "4 - Critical", "5 - Emergency"};
            JComboBox<String> priorityBox = new JComboBox<>(priorities);

            Object[] message = {
                "Shipment ID:", idField,
                "New Priority:", priorityBox
            };

            int option = JOptionPane.showConfirmDialog(this, message, "Update Priority", JOptionPane.OK_CANCEL_OPTION);
            if (option == JOptionPane.OK_OPTION) {
                String id = idField.getText().trim();
                if (id.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please enter all required fields.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                Shipment s = dataService.getShipmentTree().searchShipment(id);
                if (s != null) {
                    s.setPriority(priorityBox.getSelectedIndex() + 1);
                    dataService.recalculateShipmentRanks();
                    loadTableData(model, dataService.getShipments());
                    if (analyticsPanel != null) analyticsPanel.refreshAnalytics();
                    JOptionPane.showMessageDialog(this, "Priority updated successfully!");
                } else {
                    JOptionPane.showMessageDialog(this, "Shipment not found.");
                }
            }
        });

        btnSearch.addActionListener(e -> {
            String id = JOptionPane.showInputDialog(this, "Enter Shipment ID to search:");
            if (id != null && !id.trim().isEmpty()) {
                Shipment s = dataService.getShipmentTree().searchShipment(id.trim());
                if (s != null) {
                    model.setRowCount(0);
                    model.addRow(new Object[]{s.getShipmentId(), s.getCustomerName(), s.getSource(), s.getDestination(), s.getStatus(), s.getPriority(), s.getRank()});
                } else {
                    JOptionPane.showMessageDialog(this, "Shipment not found.");
                }
            }
        });

        btnDelete.addActionListener(e -> {
            String id = JOptionPane.showInputDialog(this, "Enter Shipment ID to delete:");
            if (id != null && !id.trim().isEmpty()) {
                Shipment s = dataService.getShipmentTree().searchShipment(id.trim());
                if (s != null) {
                    dataService.removeShipment(id.trim());
                    loadTableData(model, dataService.getShipments());
                    if (analyticsPanel != null) analyticsPanel.refreshAnalytics();
                    JOptionPane.showMessageDialog(this, "Shipment deleted successfully!");
                } else {
                    JOptionPane.showMessageDialog(this, "Shipment not found.");
                }
            }
        });

        // Add Sorting Action Listeners
        btnMerge.addActionListener(e -> showMergeSortDialog(dataService));
        btnQuick.addActionListener(e -> showQuickSortDialog(dataService));
        btnHeap.addActionListener(e -> showHeapSortDialog(dataService));
        btnRadix.addActionListener(e -> showRadixSortDialog(dataService));
    }

    private void loadTableData(DefaultTableModel model, List<Shipment> shipments) {
        model.setRowCount(0);
        for (Shipment s : shipments) {
            model.addRow(new Object[]{s.getShipmentId(), s.getCustomerName(), s.getSource(), s.getDestination(), s.getStatus(), s.getPriority(), s.getRank()});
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

    private void showMergeSortDialog(DataService dataService) {
        String[] cols = {"Shipment ID", "Customer Name", "Source", "Destination", "Status", "Priority"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        List<Shipment> sorted = dataService.getMergeSortedShipments();
        for (Shipment s : sorted) {
            model.addRow(new Object[]{s.getShipmentId(), s.getCustomerName(), s.getSource(), s.getDestination(), s.getStatus(), getPriorityLabel(s.getPriority())});
        }
        showTableDialog("Merge Sort Results", model);
    }

    private void showQuickSortDialog(DataService dataService) {
        String[] cols = {"Rank", "Shipment ID", "Priority", "Destination", "Status"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        List<Shipment> sorted = dataService.getQuickSortedShipments();
        int rank = 1;
        for (Shipment s : sorted) {
            model.addRow(new Object[]{rank++, s.getShipmentId(), getPriorityLabel(s.getPriority()), s.getDestination(), s.getStatus()});
        }
        showTableDialog("Priority Ranking Results", model);
    }

    private void showHeapSortDialog(DataService dataService) {
        String[] cols = {"Rank", "Shipment ID", "Priority", "Status"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        List<Shipment> sorted = dataService.getHeapSortedShipments();
        int rank = 1;
        for (Shipment s : sorted) {
            model.addRow(new Object[]{rank++, s.getShipmentId(), getPriorityLabel(s.getPriority()), s.getStatus()});
        }
        showTableDialog("Urgent Shipment Queue", model);
    }

    private void showRadixSortDialog(DataService dataService) {
        String[] cols = {"Shipment ID", "Tracking Number", "Customer Name"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        List<Shipment> sorted = dataService.getRadixSortedShipments();
        for (Shipment s : sorted) {
            model.addRow(new Object[]{s.getShipmentId(), com.smartlogix.algorithms.RadixSortAlgorithm.getNumericPart(s.getShipmentId()), s.getCustomerName()});
        }
        showTableDialog("Tracking Number Sort Results", model);
    }

    private void showTableDialog(String title, DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(35);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setShowGrid(true);
        table.setGridColor(new Color(226, 232, 240));
        
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBackground(new Color(241, 245, 249));
        header.setForeground(new Color(15, 23, 42));
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(800, 400));
        scrollPane.getViewport().setBackground(Color.WHITE);
        
        JOptionPane.showMessageDialog(this, scrollPane, title, JOptionPane.PLAIN_MESSAGE);
    }

    private String getPriorityLabel(int priority) {
        switch (priority) {
            case 1: return "1 - Low";
            case 2: return "2 - Medium";
            case 3: return "3 - High";
            case 4: return "4 - Critical";
            case 5: return "5 - Emergency";
            default: return priority + " - Unknown";
        }
    }
}
