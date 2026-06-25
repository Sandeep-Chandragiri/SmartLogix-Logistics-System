package com.smartlogix.ui;

import com.smartlogix.service.DataService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;

public class MainDashboard extends JFrame {
    private JPanel contentPanel;
    private CardLayout cardLayout;

    // Theme Colors
    private static final Color SIDEBAR_COLOR = new Color(30, 41, 59);
    private static final Color BACKGROUND_COLOR = new Color(241, 245, 249);
    private static final Color HOVER_COLOR = new Color(51, 65, 85);
    private static final Color TEXT_COLOR = new Color(248, 250, 252);

    public MainDashboard(DataService dataService) {

        setTitle("SmartLogix - Logistics & Supply Chain Optimization System");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Setup Sidebar
        JPanel sidebar = createSidebar();
        add(sidebar, BorderLayout.WEST);

        // Setup Main Content Area
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(BACKGROUND_COLOR);
        
        // Add Panels
        AnalyticsPanel analyticsPanel = new AnalyticsPanel(dataService);
        contentPanel.add(analyticsPanel, "Analytics");
        contentPanel.add(new ShipmentPanel(dataService, analyticsPanel), "Shipments");
        contentPanel.add(new InventoryPanel(dataService, analyticsPanel), "Inventory");
        contentPanel.add(new WarehousePanel(dataService, analyticsPanel), "Warehouses");
        contentPanel.add(new RoutePanel(dataService, analyticsPanel), "Routes");
        contentPanel.add(new OptimizationPanel(dataService, analyticsPanel), "Optimization");

        add(contentPanel, BorderLayout.CENTER);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(250, 800));
        sidebar.setBackground(SIDEBAR_COLOR);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(20, 10, 20, 10));

        JLabel logo = new JLabel("SmartLogix");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        logo.setForeground(TEXT_COLOR);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(logo);
        sidebar.add(Box.createRigidArea(new Dimension(0, 40)));

        sidebar.add(createNavButton("Analytics Dashboard", "Analytics"));
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(createNavButton("Shipment Management", "Shipments"));
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(createNavButton("Inventory Management", "Inventory"));
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(createNavButton("Warehouse Management", "Warehouses"));
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(createNavButton("Route Management", "Routes"));
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(createNavButton("Optimization Center", "Optimization"));

        return sidebar;
    }

    private JButton createNavButton(String text, String cardName) {
        JButton button = new JButton(text);
        button.setMaximumSize(new Dimension(230, 45));
        button.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        button.setForeground(TEXT_COLOR);
        button.setBackground(SIDEBAR_COLOR);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(HOVER_COLOR);
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(SIDEBAR_COLOR);
            }
        });

        button.addActionListener((ActionEvent e) -> {
            cardLayout.show(contentPanel, cardName);
        });

        return button;
    }
}
