package com.smartlogix.ui;

import com.smartlogix.model.Route;
import com.smartlogix.service.DataService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;
import java.util.Map;
import com.smartlogix.algorithms.GraphNetwork;

public class RoutePanel extends JPanel {

    public RoutePanel(DataService dataService, AnalyticsPanel analyticsPanel) {
        setLayout(new BorderLayout(0, 20));
        setBackground(new Color(241, 245, 249));
        setBorder(new EmptyBorder(30, 40, 30, 40));

        // Header Panel (Header Label + Action Buttons)
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setBackground(new Color(241, 245, 249));

        JLabel headerLabel = new JLabel("Route Management");
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        headerLabel.setForeground(new Color(15, 23, 42));
        headerLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        topPanel.add(headerLabel);
        topPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Button Panels (Two Rows)
        JPanel btnPanel1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        btnPanel1.setBackground(new Color(241, 245, 249));
        btnPanel1.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel btnPanel2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        btnPanel2.setBackground(new Color(241, 245, 249));
        btnPanel2.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnView = createButton("Display Network", new Color(59, 130, 246));
        JButton btnBFS = createButton("Analyze Connectivity", new Color(16, 185, 129));
        JButton btnDFS = createButton("Analyze Routes", new Color(245, 158, 11));
        JButton btnPrim = createButton("Generate MST", new Color(139, 92, 246));

        JButton btnKruskal = createButton("Optimize MST", new Color(236, 72, 153));
        JButton btnAdd = createButton("Register Route", new Color(34, 197, 94));
        JButton btnUpdate = createButton("Modify Route", new Color(56, 189, 248));
        JButton btnDelete = createButton("Remove Route", new Color(239, 68, 68));

        btnPanel1.add(btnView);
        btnPanel1.add(btnBFS);
        btnPanel1.add(btnDFS);
        btnPanel1.add(btnPrim);

        btnPanel2.add(btnKruskal);
        btnPanel2.add(btnAdd);
        btnPanel2.add(btnUpdate);
        btnPanel2.add(btnDelete);

        topPanel.add(btnPanel1);
        topPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        topPanel.add(btnPanel2);

        JLabel spLabel = new JLabel("Shortest Path Optimization");
        spLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        spLabel.setForeground(new Color(15, 23, 42));
        spLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel btnPanel3 = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        btnPanel3.setBackground(new Color(241, 245, 249));
        btnPanel3.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnDijkstra = createButton("Shortest Route", new Color(14, 165, 233));
        JButton btnBellmanFord = createButton("Optimal Route", new Color(244, 63, 94));
        JButton btnFloydWarshall = createButton("All Routes", new Color(168, 85, 247));

        btnPanel3.add(btnDijkstra);
        btnPanel3.add(btnBellmanFord);
        btnPanel3.add(btnFloydWarshall);

        topPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        topPanel.add(spLabel);
        topPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        topPanel.add(btnPanel3);

        JPanel infoWrapper = new JPanel(new BorderLayout());
        infoWrapper.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoWrapper.setBackground(new Color(241, 245, 249));

        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(new Color(255, 255, 255));
        infoPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                new EmptyBorder(10, 15, 10, 15)));

        JLabel infoTitle = new JLabel("Algorithms Used");
        infoTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        infoTitle.setForeground(new Color(15, 23, 42));
        infoTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(infoTitle);
        infoPanel.add(Box.createRigidArea(new Dimension(0, 5)));

        JPanel gridPanel = new JPanel(new GridLayout(4, 2, 10, 5));
        gridPanel.setBackground(new Color(255, 255, 255));
        gridPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        String[] algos = {
                "• Graph Representation", "• Kruskal Minimum Spanning Tree",
                "• Breadth First Search (BFS)", "• Dijkstra Algorithm",
                "• Depth First Search (DFS)", "• Bellman-Ford Algorithm",
                "• Prim Minimum Spanning Tree", "• Floyd-Warshall Algorithm"
        };
        for (String algo : algos) {
            JLabel lbl = new JLabel(algo);
            lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            lbl.setForeground(new Color(100, 116, 139));
            gridPanel.add(lbl);
        }
        infoPanel.add(gridPanel);

        infoWrapper.add(infoPanel, BorderLayout.WEST);

        topPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        topPanel.add(infoWrapper);

        add(topPanel, BorderLayout.NORTH);

        // Table Model
        String[] columnNames = { "Source Hub", "Destination Hub", "Distance (km)" };
        DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        Runnable refreshTable = () -> {
            model.setRowCount(0);
            List<Route> routes = dataService.getRoutes();
            for (Route r : routes) {
                model.addRow(new Object[] { r.getSource(), r.getDestination(), r.getDistance() });
            }
        };
        refreshTable.run();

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
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);

        add(scrollPane, BorderLayout.CENTER);

        // Action Listeners
        btnView.addActionListener(e -> showNetworkDialog(dataService));
        btnBFS.addActionListener(e -> runBFS(dataService));
        btnDFS.addActionListener(e -> runDFS(dataService));
        btnPrim.addActionListener(e -> runPrim(dataService));
        btnKruskal.addActionListener(e -> runKruskal(dataService));
        btnDijkstra.addActionListener(e -> runDijkstra(dataService));
        btnBellmanFord.addActionListener(e -> runBellmanFord(dataService));
        btnFloydWarshall.addActionListener(e -> runFloydWarshall(dataService));

        btnAdd.addActionListener(e -> {
            java.util.List<com.smartlogix.model.Warehouse> warehouses = dataService.getWarehouses();
            String[] warehouseOptions = new String[warehouses.size() + 1];
            warehouseOptions[0] = "";
            for (int i = 0; i < warehouses.size(); i++) {
                com.smartlogix.model.Warehouse w = warehouses.get(i);
                warehouseOptions[i + 1] = w.getWarehouseId() + " - " + w.getCity();
            }
            JComboBox<String> srcBox = new JComboBox<>(warehouseOptions);

            JTextField destField = new JTextField();
            JTextField distField = new JTextField();
            Object[] message = {
                    "Source Warehouse:", srcBox,
                    "Destination Hub:", destField,
                    "Distance:", distField
            };
            int option = JOptionPane.showConfirmDialog(this, message, "Add Route", JOptionPane.OK_CANCEL_OPTION);
            if (option == JOptionPane.OK_OPTION) {
                try {
                    String srcSelection = srcBox.getSelectedItem() != null ? srcBox.getSelectedItem().toString().trim()
                            : "";
                    String dest = destField.getText().trim();

                    if (srcSelection.isEmpty() || dest.isEmpty() || distField.getText().trim().isEmpty()) {
                        JOptionPane.showMessageDialog(this, "Please complete all route details.", "Validation Error",
                                JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    double dist = Double.parseDouble(distField.getText().trim());
                    if (dist <= 0) {
                        JOptionPane.showMessageDialog(this, "Please complete all route details.", "Validation Error",
                                JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    String[] parts = srcSelection.split(" - ");
                    String srcCity = parts.length > 1 ? parts[1].trim() : parts[0].trim();

                    Route newRoute = new Route(srcCity, dest, dist);
                    dataService.addRoute(newRoute);
                    refreshTable.run();
                    if (analyticsPanel != null)
                        analyticsPanel.refreshAnalytics();
                    JOptionPane.showMessageDialog(this, "Route added successfully.");
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Please complete all route details.", "Validation Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnUpdate.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow != -1) {
                String oldSrc = (String) model.getValueAt(selectedRow, 0);
                String oldDest = (String) model.getValueAt(selectedRow, 1);
                double oldDist = (Double) model.getValueAt(selectedRow, 2);

                java.util.List<com.smartlogix.model.Warehouse> warehouses = dataService.getWarehouses();
                String[] warehouseOptions = new String[warehouses.size() + 1];
                warehouseOptions[0] = "";
                int selectedIndex = 0;
                for (int i = 0; i < warehouses.size(); i++) {
                    com.smartlogix.model.Warehouse w = warehouses.get(i);
                    warehouseOptions[i + 1] = w.getWarehouseId() + " - " + w.getCity();
                    if (w.getCity().equalsIgnoreCase(oldSrc)) {
                        selectedIndex = i + 1;
                    }
                }
                JComboBox<String> srcBox = new JComboBox<>(warehouseOptions);
                srcBox.setSelectedIndex(selectedIndex);

                JTextField destField = new JTextField(oldDest);
                JTextField distField = new JTextField(String.valueOf(oldDist));
                Object[] message = {
                        "Source Warehouse:", srcBox,
                        "Destination Hub:", destField,
                        "Distance:", distField
                };
                int option = JOptionPane.showConfirmDialog(this, message, "Update Route", JOptionPane.OK_CANCEL_OPTION);
                if (option == JOptionPane.OK_OPTION) {
                    try {
                        String srcSelection = srcBox.getSelectedItem() != null
                                ? srcBox.getSelectedItem().toString().trim()
                                : "";
                        String newDest = destField.getText().trim();

                        if (srcSelection.isEmpty() || newDest.isEmpty() || distField.getText().trim().isEmpty()) {
                            JOptionPane.showMessageDialog(this, "Please complete all route details.",
                                    "Validation Error", JOptionPane.ERROR_MESSAGE);
                            return;
                        }

                        double newDist = Double.parseDouble(distField.getText().trim());
                        if (newDist <= 0) {
                            JOptionPane.showMessageDialog(this, "Please complete all route details.",
                                    "Validation Error", JOptionPane.ERROR_MESSAGE);
                            return;
                        }

                        String[] parts = srcSelection.split(" - ");
                        String srcCity = parts.length > 1 ? parts[1].trim() : parts[0].trim();

                        Route newRoute = new Route(srcCity, newDest, newDist);
                        dataService.updateRoute(selectedRow, newRoute);
                        refreshTable.run();
                        if (analyticsPanel != null)
                            analyticsPanel.refreshAnalytics();
                        JOptionPane.showMessageDialog(this, "Route updated successfully.");
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(this, "Please complete all route details.", "Validation Error",
                                JOptionPane.ERROR_MESSAGE);
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a route from the table to update.", "Warning",
                        JOptionPane.WARNING_MESSAGE);
            }
        });

        btnDelete.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow != -1) {
                String src = (String) model.getValueAt(selectedRow, 0);
                String dest = (String) model.getValueAt(selectedRow, 1);
                int confirm = JOptionPane.showConfirmDialog(this, "Delete route from " + src + " to " + dest + "?",
                        "Confirm Delete", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    if (dataService.deleteRoute(src, dest)) {
                        refreshTable.run();
                        if (analyticsPanel != null)
                            analyticsPanel.refreshAnalytics();
                        JOptionPane.showMessageDialog(this, "Route deleted successfully.");
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a route from the table to delete.", "Warning",
                        JOptionPane.WARNING_MESSAGE);
            }
        });
    }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(190, 40));
        return btn;
    }

    private void showNetworkDialog(DataService dataService) {
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));

        Map<String, List<GraphNetwork.Edge>> adj = dataService.getGraphNetwork().getAdjList();

        // Tab 1: Adjacency List
        StringBuilder adjSb = new StringBuilder();
        adjSb.append("Logistics Graph Network (Adjacency List):\n\n");
        for (String node : adj.keySet()) {
            adjSb.append(node).append(" -> ");
            List<String> edges = new java.util.ArrayList<>();
            for (GraphNetwork.Edge e : adj.get(node)) {
                edges.add(e.destination + " (" + e.weight + ")");
            }
            adjSb.append(String.join(", ", edges)).append("\n");
        }

        JTextArea adjTextArea = new JTextArea(adjSb.toString());
        adjTextArea.setFont(new Font("Consolas", Font.PLAIN, 14));
        adjTextArea.setEditable(false);
        adjTextArea.setMargin(new Insets(10, 10, 10, 10));
        tabbedPane.addTab("Adjacency List", new JScrollPane(adjTextArea));

        // Tab 2: Tree Structure
        StringBuilder treeSb = new StringBuilder();
        treeSb.append("Warehouse Network Structure\n\n");
        for (String node : adj.keySet()) {
            treeSb.append(node).append("\n");
            List<GraphNetwork.Edge> edges = adj.get(node);
            for (int i = 0; i < edges.size(); i++) {
                treeSb.append("├── ").append(edges.get(i).destination).append(" (").append(edges.get(i).weight)
                        .append(")\n");
            }
            treeSb.append("\n");
        }

        JTextArea treeTextArea = new JTextArea(treeSb.toString());
        treeTextArea.setFont(new Font("Consolas", Font.PLAIN, 14));
        treeTextArea.setEditable(false);
        treeTextArea.setMargin(new Insets(10, 10, 10, 10));
        tabbedPane.addTab("Tree Structure", new JScrollPane(treeTextArea));

        tabbedPane.setPreferredSize(new Dimension(600, 400));
        JOptionPane.showMessageDialog(this, tabbedPane, "View Graph Network", JOptionPane.PLAIN_MESSAGE);
    }

    private void runBFS(DataService dataService) {
        java.util.List<com.smartlogix.model.Warehouse> warehouses = dataService.getWarehouses();
        String[] warehouseOptions = new String[warehouses.size()];
        for (int i = 0; i < warehouses.size(); i++) {
            com.smartlogix.model.Warehouse w = warehouses.get(i);
            warehouseOptions[i] = w.getWarehouseId() + " - " + w.getCity();
        }
        JComboBox<String> startBox = new JComboBox<>(warehouseOptions);
        if (warehouseOptions.length > 0)
            startBox.setSelectedIndex(0);

        java.util.List<com.smartlogix.model.Route> routes = dataService.getRoutes();
        java.util.Set<String> destSet = new java.util.TreeSet<>();
        for (com.smartlogix.model.Route r : routes) {
            destSet.add(r.getDestination());
        }
        String[] destOptions = destSet.toArray(new String[0]);
        JComboBox<String> destBox = new JComboBox<>(destOptions);
        if (destOptions.length > 0)
            destBox.setSelectedIndex(0);

        Object[] message = {
                "Start Warehouse:", startBox,
                "Destination Hub:", destBox
        };
        int option = JOptionPane.showConfirmDialog(this, message, "Run BFS", JOptionPane.OK_CANCEL_OPTION);

        if (option == JOptionPane.OK_OPTION) {
            String startSelection = startBox.getSelectedItem() != null ? startBox.getSelectedItem().toString() : "";
            String dest = destBox.getSelectedItem() != null ? destBox.getSelectedItem().toString() : "";

            String[] parts = startSelection.split(" - ");
            String start = parts.length > 1 ? parts[1].trim() : parts[0].trim();

            if (!start.isEmpty() && !dest.isEmpty()) {
                com.smartlogix.algorithms.BFSAlgorithm.BFSResult result = com.smartlogix.algorithms.BFSAlgorithm
                        .runBFS(dataService.getGraphNetwork(), start, dest);
                if (result.traversalOrder.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Start city not found in network.", "Error",
                            JOptionPane.ERROR_MESSAGE);
                } else {
                    String traversal = "Start Warehouse:\n" + start + "\n\nDestination Hub:\n" + dest
                            + "\n\nTraversal Order:\n" + String.join(" -> ", result.traversalOrder);
                    String path = result.pathFound ? "Path Found:\n" + String.join(" -> ", result.path)
                            : "No route found.";
                    showResultDialog("BFS Result", traversal + "\n\n" + path);
                }
            }
        }
    }

    private void runDFS(DataService dataService) {
        java.util.List<com.smartlogix.model.Warehouse> warehouses = dataService.getWarehouses();
        String[] warehouseOptions = new String[warehouses.size()];
        for (int i = 0; i < warehouses.size(); i++) {
            com.smartlogix.model.Warehouse w = warehouses.get(i);
            warehouseOptions[i] = w.getWarehouseId() + " - " + w.getCity();
        }
        JComboBox<String> startBox = new JComboBox<>(warehouseOptions);
        if (warehouseOptions.length > 0)
            startBox.setSelectedIndex(0);

        java.util.List<com.smartlogix.model.Route> routes = dataService.getRoutes();
        java.util.Set<String> destSet = new java.util.TreeSet<>();
        for (com.smartlogix.model.Route r : routes) {
            destSet.add(r.getDestination());
        }
        String[] destOptions = destSet.toArray(new String[0]);
        JComboBox<String> destBox = new JComboBox<>(destOptions);
        if (destOptions.length > 0)
            destBox.setSelectedIndex(0);

        Object[] message = {
                "Start Warehouse:", startBox,
                "Destination Hub:", destBox
        };
        int option = JOptionPane.showConfirmDialog(this, message, "Run DFS", JOptionPane.OK_CANCEL_OPTION);

        if (option == JOptionPane.OK_OPTION) {
            String startSelection = startBox.getSelectedItem() != null ? startBox.getSelectedItem().toString() : "";
            String dest = destBox.getSelectedItem() != null ? destBox.getSelectedItem().toString() : "";

            String[] parts = startSelection.split(" - ");
            String start = parts.length > 1 ? parts[1].trim() : parts[0].trim();

            if (!start.isEmpty() && !dest.isEmpty()) {
                com.smartlogix.algorithms.DFSAlgorithm.DFSResult result = com.smartlogix.algorithms.DFSAlgorithm
                        .runDFS(dataService.getGraphNetwork(), start, dest);
                if (result.traversalOrder.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Start city not found in network.", "Error",
                            JOptionPane.ERROR_MESSAGE);
                } else {
                    String traversal = "Start Warehouse:\n" + start + "\n\nDestination Hub:\n" + dest
                            + "\n\nTraversal Order:\n" + String.join(" -> ", result.traversalOrder);
                    String path = result.pathFound ? "Path Found:\n" + String.join(" -> ", result.path)
                            : "No route found.";
                    showResultDialog("DFS Result", traversal + "\n\n" + path);
                }
            }
        }
    }

    private void runPrim(DataService dataService) {
        Map<String, List<GraphNetwork.Edge>> adj = dataService.getGraphNetwork().getAdjList();
        String startNode = "New York";
        if (!adj.isEmpty() && !adj.containsKey(startNode)) {
            startNode = adj.keySet().iterator().next();
        }
        com.smartlogix.algorithms.PrimMST.MSTResult result = com.smartlogix.algorithms.PrimMST
                .generateMST(dataService.getGraphNetwork(), startNode);
        StringBuilder sb = new StringBuilder();
        sb.append("Prim's Minimum Spanning Tree\n\n");
        sb.append("Selected Routes:\n\n");
        for (String edge : result.edges) {
            sb.append(edge).append("\n");
        }
        sb.append("\nTotal Transportation Cost: ").append(String.format("%.2f", result.totalCost));
        showResultDialog("Generate Prim MST", sb.toString());
    }

    private void runKruskal(DataService dataService) {
        com.smartlogix.algorithms.KruskalMST.MSTResult result = com.smartlogix.algorithms.KruskalMST
                .generateMST(dataService.getGraphNetwork());
        StringBuilder sb = new StringBuilder();
        sb.append("Kruskal Minimum Spanning Tree\n\n");
        sb.append("Selected Routes:\n\n");
        for (String edge : result.edges) {
            sb.append(edge).append("\n");
        }
        sb.append("\nTotal Cost: ").append(String.format("%.2f", result.totalCost));
        showResultDialog("Generate Kruskal MST", sb.toString());
    }

    private void runDijkstra(DataService dataService) {
        java.util.List<com.smartlogix.model.Warehouse> warehouses = dataService.getWarehouses();
        String[] warehouseOptions = new String[warehouses.size()];
        for (int i = 0; i < warehouses.size(); i++) {
            com.smartlogix.model.Warehouse w = warehouses.get(i);
            warehouseOptions[i] = w.getWarehouseId() + " - " + w.getCity();
        }
        JComboBox<String> startBox = new JComboBox<>(warehouseOptions);
        if (warehouseOptions.length > 0)
            startBox.setSelectedIndex(0);

        java.util.List<com.smartlogix.model.Route> routes = dataService.getRoutes();
        java.util.Set<String> destSet = new java.util.TreeSet<>();
        for (com.smartlogix.model.Route r : routes) {
            destSet.add(r.getDestination());
        }
        String[] destOptions = destSet.toArray(new String[0]);
        JComboBox<String> destBox = new JComboBox<>(destOptions);
        if (destOptions.length > 0)
            destBox.setSelectedIndex(0);

        Object[] message = {
                "Source Warehouse:", startBox,
                "Destination Hub:", destBox
        };
        int option = JOptionPane.showConfirmDialog(this, message, "Run Dijkstra", JOptionPane.OK_CANCEL_OPTION);

        if (option == JOptionPane.OK_OPTION) {
            String startSelection = startBox.getSelectedItem() != null ? startBox.getSelectedItem().toString() : "";
            String dest = destBox.getSelectedItem() != null ? destBox.getSelectedItem().toString() : "";

            String[] parts = startSelection.split(" - ");
            String start = parts.length > 1 ? parts[1].trim() : parts[0].trim();

            if (!start.isEmpty() && !dest.isEmpty()) {
                com.smartlogix.algorithms.DijkstraAlgorithm.ShortestPathResult result = dataService.runDijkstra(start,
                        dest);
                if (result.pathFound) {
                    String out = "Algorithm: Dijkstra\n\nPath:\n" + String.join(" -> ", result.path) +
                            "\n\nDistance:\n" + String.format("%.0f", result.totalDistance) + " km\n\nNodes Visited:\n"
                            + result.nodesVisited;
                    showResultDialog("Dijkstra Result", out);
                } else {
                    showResultDialog("Dijkstra Result", "Algorithm: Dijkstra\n\nNo route found.");
                }
            }
        }
    }

    private void runBellmanFord(DataService dataService) {
        java.util.List<com.smartlogix.model.Warehouse> warehouses = dataService.getWarehouses();
        String[] warehouseOptions = new String[warehouses.size()];
        for (int i = 0; i < warehouses.size(); i++) {
            com.smartlogix.model.Warehouse w = warehouses.get(i);
            warehouseOptions[i] = w.getWarehouseId() + " - " + w.getCity();
        }
        JComboBox<String> startBox = new JComboBox<>(warehouseOptions);
        if (warehouseOptions.length > 0)
            startBox.setSelectedIndex(0);

        java.util.List<com.smartlogix.model.Route> routes = dataService.getRoutes();
        java.util.Set<String> destSet = new java.util.TreeSet<>();
        for (com.smartlogix.model.Route r : routes) {
            destSet.add(r.getDestination());
        }
        String[] destOptions = destSet.toArray(new String[0]);
        JComboBox<String> destBox = new JComboBox<>(destOptions);
        if (destOptions.length > 0)
            destBox.setSelectedIndex(0);

        Object[] message = {
                "Source Warehouse:", startBox,
                "Destination Hub:", destBox
        };
        int option = JOptionPane.showConfirmDialog(this, message, "Run Bellman-Ford", JOptionPane.OK_CANCEL_OPTION);

        if (option == JOptionPane.OK_OPTION) {
            String startSelection = startBox.getSelectedItem() != null ? startBox.getSelectedItem().toString() : "";
            String dest = destBox.getSelectedItem() != null ? destBox.getSelectedItem().toString() : "";

            String[] parts = startSelection.split(" - ");
            String start = parts.length > 1 ? parts[1].trim() : parts[0].trim();

            if (!start.isEmpty() && !dest.isEmpty()) {
                com.smartlogix.algorithms.BellmanFordAlgorithm.BellmanFordResult result = dataService
                        .runBellmanFord(start, dest);
                if (result.hasNegativeCycle) {
                    showResultDialog("Bellman-Ford Result", "Algorithm: Bellman-Ford\n\nNegative Cycle Detected");
                } else if (result.pathFound) {
                    String out = "Algorithm: Bellman-Ford\n\nPath:\n" + String.join(" -> ", result.path) +
                            "\n\nDistance:\n" + String.format("%.0f", result.totalDistance) + " km";
                    showResultDialog("Bellman-Ford Result", out);
                } else {
                    showResultDialog("Bellman-Ford Result", "Algorithm: Bellman-Ford\n\nNo route found.");
                }
            }
        }
    }

    private void runFloydWarshall(DataService dataService) {
        com.smartlogix.algorithms.FloydWarshallAlgorithm.FloydWarshallResult result = dataService.runFloydWarshall();

        int V = result.nodes.size();
        String[] columnNames = new String[V + 1];
        columnNames[0] = "From / To";
        for (int i = 0; i < V; i++) {
            columnNames[i + 1] = result.nodes.get(i);
        }

        DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (int i = 0; i < V; i++) {
            Object[] rowData = new Object[V + 1];
            rowData[0] = result.nodes.get(i);
            for (int j = 0; j < V; j++) {
                if (result.distMatrix[i][j] == Double.MAX_VALUE) {
                    rowData[j + 1] = "∞";
                } else {
                    rowData[j + 1] = String.format("%.0f", result.distMatrix[i][j]);
                }
            }
            model.addRow(rowData);
        }

        JTable table = new JTable(model);
        table.setRowHeight(35);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setShowGrid(true);
        table.setGridColor(new Color(226, 232, 240));

        javax.swing.table.DefaultTableCellRenderer centerRenderer = new javax.swing.table.DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 1; i <= V; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
        table.getColumnModel().getColumn(0).setPreferredWidth(120);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBackground(new Color(241, 245, 249));
        header.setForeground(new Color(15, 23, 42));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(700, 300));
        scrollPane.getViewport().setBackground(Color.WHITE);

        JOptionPane.showMessageDialog(this, scrollPane, "Floyd-Warshall Distance Matrix", JOptionPane.PLAIN_MESSAGE);
    }

    private void showResultDialog(String title, String content) {
        JTextArea textArea = new JTextArea(content);
        textArea.setFont(new Font("Consolas", Font.PLAIN, 14));
        textArea.setEditable(false);
        textArea.setMargin(new Insets(10, 10, 10, 10));

        JScrollPane scroll = new JScrollPane(textArea);
        scroll.setPreferredSize(new Dimension(500, 300));

        JOptionPane.showMessageDialog(this, scroll, title, JOptionPane.INFORMATION_MESSAGE);
    }
}
