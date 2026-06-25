package com.smartlogix;

import com.smartlogix.service.DataService;
import com.smartlogix.ui.MainDashboard;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Use system look and feel for a better appearance
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            DataService dataService = new DataService();
            MainDashboard dashboard = new MainDashboard(dataService);
            dashboard.setVisible(true);
        });
    }
}
