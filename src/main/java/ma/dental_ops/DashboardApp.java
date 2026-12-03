package ma.dental_ops;

import ma.dental_ops.service.implementation.DashboardServiceImpl;
import ma.dental_ops.ui.controller.DashboardController;
import ma.dental_ops.ui.view.DashboardPanel;

import javax.swing.*;

public class DashboardApp {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            DashboardController controller =
                    new DashboardController(new DashboardServiceImpl());

            DashboardPanel dashboard =
                    new DashboardPanel(controller);

            JFrame frame = new JFrame("DentalSoft - Tableau de bord");

            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(dashboard);
            frame.setSize(1200, 750);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}