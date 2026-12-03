package ma.dental_ops;

import ma.dental_ops.ui.view.MainView;

import javax.swing.*;

public class App {

    public static void main(String[] args) {
        System.out.println("Application DentalSoft démarrée !");

        SwingUtilities.invokeLater(() -> {
            MainView mainView = new MainView();
            mainView.setVisible(true);
        });
}}