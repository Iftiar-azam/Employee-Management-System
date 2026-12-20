package main;

import javax.swing.SwingUtilities;

import ui.EmployeeManagementGUI;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new EmployeeManagementGUI();
        });

    }

}