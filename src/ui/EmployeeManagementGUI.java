package ui;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

import model.Employee;
import service.EmployeeService;

public class EmployeeManagementGUI extends JFrame {

    private JTextField txtId;
    private JTextField txtName;
    private JTextField txtEmail;
    private JTextField txtSalary;
    private JTextField txtRating;

    // Read-only fields calculated automatically
    private JTextField txtBonusPercent;
    private JTextField txtBonusAmount;
    private JTextField txtTotalSalary;

    private JButton btnAdd;
    private JButton btnUpdate;
    private JButton btnDelete;
    private JButton btnSearch;
    private JButton btnClear;

    private JTable employeeTable;
    private DefaultTableModel tableModel;

    private EmployeeService employeeService;

    public EmployeeManagementGUI() {

        employeeService = new EmployeeService();

        setTitle("Employee Management System");
        setSize(1200, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel heading = new JLabel(
            "EMPLOYEE MANAGEMENT SYSTEM",
            SwingConstants.CENTER
        );
        heading.setFont(new Font("Arial", Font.BOLD, 24));
        mainPanel.add(heading, BorderLayout.NORTH);

        // ---------- Form panel (left) ----------
        JPanel formPanel = new JPanel(new GridLayout(8, 2, 10, 10));
        formPanel.setBorder(
            BorderFactory.createTitledBorder("Employee Details")
        );

        formPanel.add(new JLabel("Employee ID:"));
        txtId = new JTextField();
        formPanel.add(txtId);

        formPanel.add(new JLabel("Name:"));
        txtName = new JTextField();
        formPanel.add(txtName);

        formPanel.add(new JLabel("Company Email:"));
        txtEmail = new JTextField();
        formPanel.add(txtEmail);

        formPanel.add(new JLabel("Base Salary:"));
        txtSalary = new JTextField();
        formPanel.add(txtSalary);

        formPanel.add(new JLabel("Performance Rating (0-5):"));
        txtRating = new JTextField();
        formPanel.add(txtRating);

        formPanel.add(new JLabel("Bonus Percentage:"));
        txtBonusPercent = createReadOnlyField();
        formPanel.add(txtBonusPercent);

        formPanel.add(new JLabel("Bonus Amount:"));
        txtBonusAmount = createReadOnlyField();
        formPanel.add(txtBonusAmount);

        formPanel.add(new JLabel("Total Salary:"));
        txtTotalSalary = createReadOnlyField();
        txtTotalSalary.setFont(new Font("Arial", Font.BOLD, 14));
        formPanel.add(txtTotalSalary);

        // ---------- Table (right) ----------
        String[] columns = {
            "Employee ID",
            "Name",
            "Company Email",
            "Base Salary",
            "Rating",
            "Bonus",
            "Total Salary"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        employeeTable = new JTable(tableModel);

        JScrollPane scrollPane = new JScrollPane(employeeTable);
        scrollPane.setBorder(
            BorderFactory.createTitledBorder("Employee Records")
        );

        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 15, 15));
        centerPanel.add(formPanel);
        centerPanel.add(scrollPane);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // ---------- Buttons (bottom) ----------
        JPanel buttonPanel = new JPanel(new GridLayout(1, 5, 10, 10));

        btnAdd = new JButton("Add Employee");
        btnUpdate = new JButton("Update");
        btnDelete = new JButton("Delete");
        btnSearch = new JButton("Search");
        btnClear = new JButton("Clear");

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnSearch);
        buttonPanel.add(btnClear);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // ---------- Events ----------
        btnAdd.addActionListener(e -> addEmployee());
        btnSearch.addActionListener(e -> searchEmployee());
        btnUpdate.addActionListener(e -> updateEmployee());
        btnDelete.addActionListener(e -> deleteEmployee());
        btnClear.addActionListener(e -> clearFields());

        employeeTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedEmployee();
            }
        });

        // Live preview of bonus and total while typing
        DocumentListener previewListener = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { updatePreview(); }
            public void removeUpdate(DocumentEvent e) { updatePreview(); }
            public void changedUpdate(DocumentEvent e) { updatePreview(); }
        };
        txtSalary.getDocument().addDocumentListener(previewListener);
        txtRating.getDocument().addDocumentListener(previewListener);

        setVisible(true);
    }

    private JTextField createReadOnlyField() {
        JTextField field = new JTextField();
        field.setEditable(false);
        field.setBackground(new Color(235, 235, 235));
        return field;
    }

    // Shows bonus % , bonus amount and total salary from the typed values
    private void updatePreview() {
        try {
            double salary = Double.parseDouble(txtSalary.getText().trim());
            double rating = Double.parseDouble(txtRating.getText().trim());

            if (salary < 0 || rating < 0 || rating > 5) {
                clearPreview();
                return;
            }

            Employee temp = new Employee("", "", "", salary, rating);

            txtBonusPercent.setText(
                String.format("%.1f %%", temp.getBonusPercentage())
            );
            txtBonusAmount.setText(
                String.format("%.2f", temp.calculateBonus())
            );
            txtTotalSalary.setText(
                String.format("%.2f", temp.getTotalSalary())
            );

        } catch (NumberFormatException ex) {
            clearPreview();
        }
    }

    private void clearPreview() {
        txtBonusPercent.setText("");
        txtBonusAmount.setText("");
        txtTotalSalary.setText("");
    }

    private void addEmployee() {

        if (!validateFields()) {
            return;
        }

        String id = txtId.getText().trim();
        String name = txtName.getText().trim();
        String email = txtEmail.getText().trim();
        double salary = Double.parseDouble(txtSalary.getText().trim());
        double rating = Double.parseDouble(txtRating.getText().trim());

        Employee employee = new Employee(id, name, email, salary, rating);

        boolean added = employeeService.addEmployee(employee);

        if (added) {
            refreshTable();
            JOptionPane.showMessageDialog(this, "Employee added successfully!");
            clearFields();
        } else {
            JOptionPane.showMessageDialog(this, "Employee ID already exists!");
        }
    }

    private void searchEmployee() {

        String id = txtId.getText().trim();

        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter Employee ID.");
            return;
        }

        Employee employee = employeeService.searchEmployee(id);

        if (employee != null) {
            txtName.setText(employee.getName());
            txtEmail.setText(employee.getEmail());
            txtSalary.setText(String.valueOf(employee.getBaseSalary()));
            txtRating.setText(String.valueOf(employee.getPerformanceRating()));
            updatePreview();

            JOptionPane.showMessageDialog(this, "Employee found successfully!");
        } else {
            JOptionPane.showMessageDialog(this, "Employee not found!");
        }
    }

    private void updateEmployee() {

        if (!validateFields()) {
            return;
        }

        String id = txtId.getText().trim();
        String name = txtName.getText().trim();
        String email = txtEmail.getText().trim();
        double salary = Double.parseDouble(txtSalary.getText().trim());
        double rating = Double.parseDouble(txtRating.getText().trim());

        boolean updated = employeeService.updateEmployee(
            id, name, email, salary, rating
        );

        if (updated) {
            refreshTable();
            JOptionPane.showMessageDialog(this, "Employee updated successfully!");
            clearFields();
        } else {
            JOptionPane.showMessageDialog(this, "Employee not found!");
        }
    }

    private void deleteEmployee() {

        String id = txtId.getText().trim();

        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter Employee ID.");
            return;
        }

        Employee employee = employeeService.searchEmployee(id);

        if (employee == null) {
            JOptionPane.showMessageDialog(this, "Employee not found!");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this employee?",
            "Delete Confirmation",
            JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {
            employeeService.deleteEmployee(id);
            refreshTable();
            JOptionPane.showMessageDialog(this, "Employee deleted successfully!");
            clearFields();
        }
    }

    private void clearFields() {
        txtId.setText("");
        txtName.setText("");
        txtEmail.setText("");
        txtSalary.setText("");
        txtRating.setText("");
        clearPreview();
        employeeTable.clearSelection();
    }

    private boolean validateFields() {

        String id = txtId.getText().trim();
        String name = txtName.getText().trim();
        String email = txtEmail.getText().trim();
        String salaryText = txtSalary.getText().trim();
        String ratingText = txtRating.getText().trim();

        if (id.isEmpty() || name.isEmpty() ||
            email.isEmpty() || salaryText.isEmpty() ||
            ratingText.isEmpty()) {

            JOptionPane.showMessageDialog(this, "Please fill in all fields.");
            return false;
        }

        if (!email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid company email.");
            return false;
        }

        try {
            double salary = Double.parseDouble(salaryText);
            if (salary <= 0) {
                JOptionPane.showMessageDialog(this, "Base salary must be greater than 0.");
                return false;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid base salary.");
            return false;
        }

        try {
            double rating = Double.parseDouble(ratingText);
            if (rating < 0.0 || rating > 5.0) {
                JOptionPane.showMessageDialog(this, "Rating must be between 0 and 5.");
                return false;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid rating.");
            return false;
        }

        return true;
    }

    private void refreshTable() {

        tableModel.setRowCount(0);

        for (Employee e : employeeService.getAllEmployees()) {

            Object[] row = {
                e.getEmployeeId(),
                e.getName(),
                e.getEmail(),
                String.format("%.2f", e.getBaseSalary()),
                e.getPerformanceRating(),
                String.format("%.2f", e.calculateBonus()),
                String.format("%.2f", e.getTotalSalary())
            };

            tableModel.addRow(row);
        }
    }

    private void loadSelectedEmployee() {

        int selectedRow = employeeTable.getSelectedRow();

        if (selectedRow >= 0) {
            String id = tableModel.getValueAt(selectedRow, 0).toString();
            Employee e = employeeService.searchEmployee(id);

            if (e != null) {
                txtId.setText(e.getEmployeeId());
                txtName.setText(e.getName());
                txtEmail.setText(e.getEmail());
                txtSalary.setText(String.valueOf(e.getBaseSalary()));
                txtRating.setText(String.valueOf(e.getPerformanceRating()));
                updatePreview();
            }
        }
    }

}