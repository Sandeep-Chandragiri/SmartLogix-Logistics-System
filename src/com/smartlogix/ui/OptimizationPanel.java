package com.smartlogix.ui;

import com.smartlogix.algorithms.ActivitySelectionAlgorithm;
import com.smartlogix.algorithms.FractionalKnapsack;
import com.smartlogix.algorithms.ZeroOneKnapsack;
import com.smartlogix.algorithms.LongestIncreasingSubsequence;
import com.smartlogix.service.DataService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class OptimizationPanel extends JPanel {
    private DataService dataService;

    // Shared State for M6 Algorithms
    private List<ActivitySelectionAlgorithm.Dispatch> dispatches;
    private List<FractionalKnapsack.Cargo> cargoList;
    private double knapsackCapacity = 100.0;

    private String[] lisMonths = { "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul" };
    private int[] lisData = { 50, 60, 55, 70, 80, 65, 90 };

    public OptimizationPanel(DataService dataService, AnalyticsPanel analyticsPanel) {
        this.dataService = dataService;
        initSharedState();

        setLayout(new BorderLayout());
        setBackground(new Color(241, 245, 249));
        setBorder(new EmptyBorder(30, 40, 30, 40));

        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(new Color(241, 245, 249));
        headerPanel.setBorder(new EmptyBorder(0, 0, 20, 0));

        JLabel headerLabel = new JLabel("Optimization Center");
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        headerLabel.setForeground(new Color(15, 23, 42));
        headerLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        headerPanel.add(headerLabel);

        headerPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        JPanel buttonPanel = new JPanel(new GridLayout(2, 2, 20, 20));
        buttonPanel.setBackground(new Color(241, 245, 249));
        buttonPanel.setMaximumSize(new Dimension(800, 200));
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnActivity = createButton(
                "<html><center><b>Schedule Dispatches</b><br><span style='font-size:70%;font-weight:normal'>Activity Selection</span></center></html>",
                new Color(16, 185, 129));
        JButton btnFractional = createButton(
                "<html><center><b>Optimize Cargo Loading</b><br><span style='font-size:70%;font-weight:normal'>Fractional Knapsack</span></center></html>",
                new Color(59, 130, 246));
        JButton btnZeroOne = createButton(
                "<html><center><b>Select Optimal Cargo</b><br><span style='font-size:70%;font-weight:normal'>0/1 Knapsack</span></center></html>",
                new Color(245, 158, 11));
        JButton btnLIS = createButton(
                "<html><center><b>Analyze Growth Trend</b><br><span style='font-size:70%;font-weight:normal'>Longest Increasing Subsequence (LIS)</span></center></html>",
                new Color(139, 92, 246));

        buttonPanel.add(btnActivity);
        buttonPanel.add(btnFractional);
        buttonPanel.add(btnZeroOne);
        buttonPanel.add(btnLIS);

        headerPanel.add(buttonPanel);
        add(headerPanel, BorderLayout.NORTH);

        btnActivity.addActionListener(e -> runActivitySelection());
        btnFractional.addActionListener(e -> runFractionalKnapsack());
        btnZeroOne.addActionListener(e -> runZeroOneKnapsack());
        btnLIS.addActionListener(e -> runLIS());
    }

    private void initSharedState() {
        dispatches = new ArrayList<>();
        dispatches.add(new ActivitySelectionAlgorithm.Dispatch("D001", "Truck-A", 1, 4));
        dispatches.add(new ActivitySelectionAlgorithm.Dispatch("D002", "Truck-B", 3, 5));
        dispatches.add(new ActivitySelectionAlgorithm.Dispatch("D003", "Truck-C", 0, 6));
        dispatches.add(new ActivitySelectionAlgorithm.Dispatch("D004", "Truck-D", 5, 7));
        dispatches.add(new ActivitySelectionAlgorithm.Dispatch("D005", "Truck-E", 8, 9));

        cargoList = new ArrayList<>();
        cargoList.add(new FractionalKnapsack.Cargo("Electronics", 60, 600));
        cargoList.add(new FractionalKnapsack.Cargo("Mobiles", 40, 500));
        cargoList.add(new FractionalKnapsack.Cargo("Laptops", 50, 400));
    }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(300, 60));
        return btn;
    }

    // ----------------------------------------------------
    // ACTIVITY SELECTION
    // ----------------------------------------------------
    private void runActivitySelection() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                "Activity Selection – Vehicle Dispatch Scheduling", true);
        dialog.setSize(650, 550);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JComboBox<String> cbDispatch = new JComboBox<>();
        for (ActivitySelectionAlgorithm.Dispatch d : dispatches)
            cbDispatch.addItem(d.id);

        JButton btnUpdStart = new JButton("Update Start Time");
        JButton btnUpdEnd = new JButton("Update End Time");
        topPanel.add(cbDispatch);
        topPanel.add(btnUpdStart);
        topPanel.add(btnUpdEnd);

        String[] cols = { "Dispatch ID", "Vehicle", "Start Time", "End Time" };
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        refreshActivityTable(model);

        JTable table = new JTable(model);
        styleTable(table);
        JScrollPane scrollPane = new JScrollPane(table);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(topPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JButton btnRun = createButton("Run Selection", new Color(16, 185, 129));

        JPanel outputPanel = new JPanel();
        outputPanel.setLayout(new BoxLayout(outputPanel, BoxLayout.Y_AXIS));
        outputPanel.setBorder(new EmptyBorder(10, 0, 0, 0));

        btnUpdStart.addActionListener(e -> {
            String id = (String) cbDispatch.getSelectedItem();
            String val = JOptionPane.showInputDialog(dialog, "New Start Time for " + id + ":");
            if (val != null) {
                try {
                    int nv = Integer.parseInt(val.trim());
                    for (ActivitySelectionAlgorithm.Dispatch d : dispatches) {
                        if (d.id.equals(id))
                            d.start = nv;
                    }
                    refreshActivityTable(model);
                } catch (Exception ex) {
                }
            }
        });

        btnUpdEnd.addActionListener(e -> {
            String id = (String) cbDispatch.getSelectedItem();
            String val = JOptionPane.showInputDialog(dialog, "New End Time for " + id + ":");
            if (val != null) {
                try {
                    int nv = Integer.parseInt(val.trim());
                    for (ActivitySelectionAlgorithm.Dispatch d : dispatches) {
                        if (d.id.equals(id))
                            d.end = nv;
                    }
                    refreshActivityTable(model);
                } catch (Exception ex) {
                }
            }
        });

        btnRun.addActionListener(e -> {
            outputPanel.removeAll();
            ActivitySelectionAlgorithm.Result res = ActivitySelectionAlgorithm.run(dispatches);

            JLabel title = new JLabel("Selected Dispatches (using non-overlapping timings)");
            title.setFont(new Font("Segoe UI", Font.BOLD, 16));
            outputPanel.add(title);
            outputPanel.add(Box.createRigidArea(new Dimension(0, 10)));

            for (ActivitySelectionAlgorithm.Dispatch d : res.selected) {
                JLabel item = new JLabel(d.id + " (" + d.start + "-" + d.end + ")");
                item.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                outputPanel.add(item);
            }

            outputPanel.add(Box.createRigidArea(new Dimension(0, 10)));
            JLabel sum = new JLabel("Total Scheduled Dispatches = " + res.count);
            sum.setFont(new Font("Segoe UI", Font.BOLD, 16));
            outputPanel.add(sum);

            outputPanel.revalidate();
            outputPanel.repaint();
        });

        bottomPanel.add(btnRun, BorderLayout.NORTH);
        bottomPanel.add(outputPanel, BorderLayout.CENTER);

        dialog.add(centerPanel, BorderLayout.CENTER);
        dialog.add(bottomPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void refreshActivityTable(DefaultTableModel model) {
        model.setRowCount(0);
        for (ActivitySelectionAlgorithm.Dispatch d : dispatches) {
            model.addRow(new Object[] { d.id, d.vehicle, d.start, d.end });
        }
    }

    // ----------------------------------------------------
    // KNAPSACK HELPERS
    // ----------------------------------------------------
    private JPanel createKnapsackTopPanel(JDialog dialog, JLabel capLabel, DefaultTableModel model,
            Runnable runAction) {
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton btnAdd = new JButton("Add Cargo");
        JButton btnUpdCap = new JButton("Update Vehicle Capacity");
        JButton btnUpdCargo = new JButton("Update Cargo Weight/Profit");

        topPanel.add(capLabel);
        topPanel.add(btnAdd);
        topPanel.add(btnUpdCap);
        topPanel.add(btnUpdCargo);

        btnAdd.addActionListener(e -> {
            JTextField nameField = new JTextField();
            JTextField weightField = new JTextField();
            JTextField profitField = new JTextField();
            Object[] msg = { "Cargo Name:", nameField, "Weight:", weightField, "Profit:", profitField };
            if (JOptionPane.showConfirmDialog(dialog, msg, "Add Cargo",
                    JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                try {
                    cargoList.add(new FractionalKnapsack.Cargo(nameField.getText().trim(),
                            Double.parseDouble(weightField.getText().trim()),
                            Double.parseDouble(profitField.getText().trim())));
                    refreshCargoTable(model);
                } catch (Exception ex) {
                }
            }
        });

        btnUpdCap.addActionListener(e -> {
            String val = JOptionPane.showInputDialog(dialog, "New Capacity:");
            if (val != null) {
                try {
                    knapsackCapacity = Double.parseDouble(val.trim());
                    capLabel.setText("Vehicle Capacity = " + String.format("%.0f", knapsackCapacity) + " kg");
                } catch (Exception ex) {
                }
            }
        });

        btnUpdCargo.addActionListener(e -> {
            JComboBox<String> cbCargo = new JComboBox<>();
            for (FractionalKnapsack.Cargo c : cargoList)
                cbCargo.addItem(c.name);
            JTextField weightField = new JTextField();
            JTextField profitField = new JTextField();
            Object[] msg = { "Select Cargo:", cbCargo, "New Weight:", weightField, "New Profit:", profitField };

            if (JOptionPane.showConfirmDialog(dialog, msg, "Update Cargo",
                    JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                try {
                    String sel = (String) cbCargo.getSelectedItem();
                    for (FractionalKnapsack.Cargo c : cargoList) {
                        if (c.name.equals(sel)) {
                            if (!weightField.getText().trim().isEmpty())
                                c.weight = Double.parseDouble(weightField.getText().trim());
                            if (!profitField.getText().trim().isEmpty())
                                c.profit = Double.parseDouble(profitField.getText().trim());
                        }
                    }
                    refreshCargoTable(model);
                } catch (Exception ex) {
                }
            }
        });

        return topPanel;
    }

    private void refreshCargoTable(DefaultTableModel model) {
        model.setRowCount(0);
        for (FractionalKnapsack.Cargo c : cargoList) {
            model.addRow(new Object[] { c.name, (int) c.weight, (int) c.profit });
        }
    }

    // ----------------------------------------------------
    // FRACTIONAL KNAPSACK
    // ----------------------------------------------------
    private void runFractionalKnapsack() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Fractional Cargo Optimization",
                true);
        dialog.setSize(750, 550);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        JLabel capLabel = new JLabel("Vehicle Capacity = " + String.format("%.0f", knapsackCapacity) + " kg");
        capLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

        String[] cols = { "Cargo", "Weight", "Profit" };
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        refreshCargoTable(model);

        JTable table = new JTable(model);
        styleTable(table);
        JScrollPane scrollPane = new JScrollPane(table);

        JPanel topPanel = createKnapsackTopPanel(dialog, capLabel, model, null);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(topPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JButton btnRun = createButton("Run Optimization", new Color(59, 130, 246));

        JPanel outputPanel = new JPanel();
        outputPanel.setLayout(new BoxLayout(outputPanel, BoxLayout.Y_AXIS));
        outputPanel.setBorder(new EmptyBorder(10, 0, 0, 0));

        btnRun.addActionListener(e -> {
            outputPanel.removeAll();
            FractionalKnapsack.Result res = FractionalKnapsack.run(cargoList, knapsackCapacity);

            JLabel title = new JLabel("Selected Cargo Loading");
            title.setFont(new Font("Segoe UI", Font.BOLD, 16));
            outputPanel.add(title);
            outputPanel.add(Box.createRigidArea(new Dimension(0, 10)));

            for (FractionalKnapsack.ResultItem ri : res.loaded) {
                long percent = Math.round(ri.fractionLoaded * 100);
                JLabel item = new JLabel(ri.cargo.name + " -> " + percent + "%");
                item.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                outputPanel.add(item);
            }

            outputPanel.add(Box.createRigidArea(new Dimension(0, 10)));
            JLabel sum = new JLabel("Maximum Profit = ₹" + String.format("%.0f", res.maxProfit));
            sum.setFont(new Font("Segoe UI", Font.BOLD, 16));
            outputPanel.add(sum);

            outputPanel.revalidate();
            outputPanel.repaint();
        });

        bottomPanel.add(btnRun, BorderLayout.NORTH);
        bottomPanel.add(outputPanel, BorderLayout.CENTER);

        dialog.add(centerPanel, BorderLayout.CENTER);
        dialog.add(bottomPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    // ----------------------------------------------------
    // 0/1 KNAPSACK
    // ----------------------------------------------------
    private void runZeroOneKnapsack() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "0/1 Cargo Optimization", true);
        dialog.setSize(750, 550);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        JLabel capLabel = new JLabel("Vehicle Capacity = " + String.format("%.0f", knapsackCapacity) + " kg");
        capLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

        String[] cols = { "Cargo", "Weight", "Profit" };
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        refreshCargoTable(model);

        JTable table = new JTable(model);
        styleTable(table);
        JScrollPane scrollPane = new JScrollPane(table);

        JPanel topPanel = createKnapsackTopPanel(dialog, capLabel, model, null);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(topPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JButton btnRun = createButton("Run Optimization", new Color(245, 158, 11));

        JPanel outputPanel = new JPanel();
        outputPanel.setLayout(new BoxLayout(outputPanel, BoxLayout.Y_AXIS));
        outputPanel.setBorder(new EmptyBorder(10, 0, 0, 0));

        btnRun.addActionListener(e -> {
            outputPanel.removeAll();

            List<ZeroOneKnapsack.Cargo> zItems = new ArrayList<>();
            for (FractionalKnapsack.Cargo c : cargoList) {
                zItems.add(new ZeroOneKnapsack.Cargo(c.name, (int) c.weight, (int) c.profit));
            }

            ZeroOneKnapsack.Result res = ZeroOneKnapsack.run(zItems, (int) knapsackCapacity);

            JLabel title = new JLabel("Selected Cargo");
            title.setFont(new Font("Segoe UI", Font.BOLD, 16));
            outputPanel.add(title);
            outputPanel.add(Box.createRigidArea(new Dimension(0, 10)));

            for (ZeroOneKnapsack.Cargo c : res.selected) {
                JLabel item = new JLabel(c.name);
                item.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                outputPanel.add(item);
            }

            outputPanel.add(Box.createRigidArea(new Dimension(0, 10)));
            JLabel sum = new JLabel("Maximum Profit = ₹" + res.maxProfit);
            sum.setFont(new Font("Segoe UI", Font.BOLD, 16));
            outputPanel.add(sum);

            outputPanel.revalidate();
            outputPanel.repaint();
        });

        bottomPanel.add(btnRun, BorderLayout.NORTH);
        bottomPanel.add(outputPanel, BorderLayout.CENTER);

        dialog.add(centerPanel, BorderLayout.CENTER);
        dialog.add(bottomPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    // ----------------------------------------------------
    // LIS
    // ----------------------------------------------------
    private void runLIS() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Shipment Growth Trend (LIS)",
                true);
        dialog.setSize(600, 550);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JComboBox<String> cbMonth = new JComboBox<>(lisMonths);
        JButton btnUpd = new JButton("Update Monthly Data");

        topPanel.add(cbMonth);
        topPanel.add(btnUpd);

        String[] cols = { "Month", "Shipments" };
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        refreshLISTable(model);

        JTable table = new JTable(model);
        styleTable(table);
        JScrollPane scrollPane = new JScrollPane(table);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(topPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JButton btnRun = createButton("Analyze Growth Trend", new Color(139, 92, 246));

        JPanel outputPanel = new JPanel();
        outputPanel.setLayout(new BoxLayout(outputPanel, BoxLayout.Y_AXIS));
        outputPanel.setBorder(new EmptyBorder(10, 0, 0, 0));

        btnUpd.addActionListener(e -> {
            int idx = cbMonth.getSelectedIndex();
            String val = JOptionPane.showInputDialog(dialog, "New Value for " + lisMonths[idx] + ":");
            if (val != null) {
                try {
                    lisData[idx] = Integer.parseInt(val.trim());
                    refreshLISTable(model);
                } catch (Exception ex) {
                }
            }
        });

        btnRun.addActionListener(e -> {
            outputPanel.removeAll();
            LongestIncreasingSubsequence.Result res = LongestIncreasingSubsequence.run(lisData);

            JLabel title = new JLabel("Longest Increasing Subsequence");
            title.setFont(new Font("Segoe UI", Font.BOLD, 16));
            outputPanel.add(title);
            outputPanel.add(Box.createRigidArea(new Dimension(0, 10)));

            StringBuilder seq = new StringBuilder();
            for (int i = 0; i < res.sequence.size(); i++) {
                seq.append(res.sequence.get(i));
                if (i < res.sequence.size() - 1)
                    seq.append(" -> ");
            }
            JLabel item = new JLabel(seq.toString());
            item.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            outputPanel.add(item);

            outputPanel.add(Box.createRigidArea(new Dimension(0, 10)));
            JLabel sum = new JLabel("LIS Length = " + res.length);
            sum.setFont(new Font("Segoe UI", Font.BOLD, 16));
            outputPanel.add(sum);

            outputPanel.revalidate();
            outputPanel.repaint();
        });

        bottomPanel.add(btnRun, BorderLayout.NORTH);
        bottomPanel.add(outputPanel, BorderLayout.CENTER);

        dialog.add(centerPanel, BorderLayout.CENTER);
        dialog.add(bottomPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void refreshLISTable(DefaultTableModel model) {
        model.setRowCount(0);
        for (int i = 0; i < lisMonths.length; i++) {
            model.addRow(new Object[] { lisMonths[i], lisData[i] });
        }
    }

    private void styleTable(JTable table) {
        table.setRowHeight(35);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setShowGrid(true);
        table.setGridColor(new Color(226, 232, 240));

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBackground(new Color(241, 245, 249));
        header.setForeground(new Color(15, 23, 42));
    }
}
