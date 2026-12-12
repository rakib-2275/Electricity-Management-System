
package gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

import model.Appliance;
import model.StandardAppliance;
import service.ApplianceManager;

public class AppliancePanel extends JFrame {

    private JComboBox<String> applianceBox;

    private JTextField wattField;
    private JTextField quantityField;
    private JTextField hoursField;
    private JTextField daysField;

    private JTextField rateField;
    private JTextField balanceField;
    private JTextField safetyField;

    private JTable table;
    private DefaultTableModel tableModel;

    private JLabel totalUnitsLabel;
    private JLabel estimatedCostLabel;
    private JLabel highestLabel;
    private JLabel rechargeLabel;

    private ApplianceManager manager;

    public AppliancePanel() {

        manager = new ApplianceManager();

        setTitle("Prepaid Electricity Recharge Planner");
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // Heading
        JLabel heading = new JLabel(
                "Prepaid Electricity Recharge Planner",
                JLabel.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 24));

        // Appliance Input
        JPanel inputPanel = new JPanel(new GridLayout(5, 2, 10, 10));

        inputPanel.setBorder(
                BorderFactory.createTitledBorder("Appliance Information")
        );

        applianceBox = new JComboBox<>(
                new String[]{"AC", "Fan", "Light", "Fridge",
                             "TV", "Computer", "Other"}
        );

        wattField = new JTextField();
        quantityField = new JTextField();
        hoursField = new JTextField();
        daysField = new JTextField("30");

        inputPanel.add(new JLabel("Appliance Name:"));
        inputPanel.add(applianceBox);

        inputPanel.add(new JLabel("Power (Watt):"));
        inputPanel.add(wattField);

        inputPanel.add(new JLabel("Quantity:"));
        inputPanel.add(quantityField);

        inputPanel.add(new JLabel("Hours Per Day:"));
        inputPanel.add(hoursField);

        inputPanel.add(new JLabel("Days Per Month:"));
        inputPanel.add(daysField);

        // Buttons
        JButton addButton = new JButton("Add Appliance");
        JButton deleteButton = new JButton("Delete Selected");
        JButton clearButton = new JButton("Clear All");

        JPanel buttonPanel = new JPanel();

        buttonPanel.add(addButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);

        // Top Panel
        JPanel topPanel = new JPanel(new BorderLayout(5, 5));

        topPanel.add(heading, BorderLayout.NORTH);
        topPanel.add(inputPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        // Appliance Table
        String[] columns = {
                "Appliance",
                "Watt",
                "Quantity",
                "Hours/Day",
                "Days/Month",
                "Monthly Units"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(25);

        JScrollPane scrollPane = new JScrollPane(table);

        add(scrollPane, BorderLayout.CENTER);

        // Recharge Information
        JPanel rechargeInput = new JPanel(new GridLayout(3, 2, 10, 10));

        rechargeInput.setBorder(
                BorderFactory.createTitledBorder("Recharge Information")
        );

        rateField = new JTextField("8");
        balanceField = new JTextField("500");
        safetyField = new JTextField("300");

        rechargeInput.add(new JLabel("Unit Rate (৳):"));
        rechargeInput.add(rateField);

        rechargeInput.add(new JLabel("Current Meter Balance (৳):"));
        rechargeInput.add(balanceField);

        rechargeInput.add(new JLabel("Safety Amount (৳):"));
        rechargeInput.add(safetyField);

        // Summary
        JPanel summaryPanel = new JPanel(new GridLayout(4, 1, 5, 5));

        summaryPanel.setBorder(
                BorderFactory.createTitledBorder("Monthly Summary")
        );

        totalUnitsLabel = new JLabel("Total Monthly Units: 0");
        estimatedCostLabel = new JLabel("Estimated Monthly Cost: ৳0.00");
        highestLabel = new JLabel("Highest Consumer: None");
        rechargeLabel = new JLabel("Recommended Recharge: ৳0.00");

        summaryPanel.add(totalUnitsLabel);
        summaryPanel.add(estimatedCostLabel);
        summaryPanel.add(highestLabel);
        summaryPanel.add(rechargeLabel);

        // Calculate Button
        JButton calculateButton = new JButton("Calculate Recharge");

        calculateButton.setFont(
                new Font("Arial", Font.BOLD, 16)
        );

        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));

        bottomPanel.add(rechargeInput, BorderLayout.NORTH);
        bottomPanel.add(summaryPanel, BorderLayout.CENTER);
        bottomPanel.add(calculateButton, BorderLayout.SOUTH);

        add(bottomPanel, BorderLayout.SOUTH);

        // Button Actions
        addButton.addActionListener(e -> addAppliance());

        deleteButton.addActionListener(e -> deleteAppliance());

        clearButton.addActionListener(e -> clearAll());

        calculateButton.addActionListener(e -> calculateRecharge());

        setVisible(true);
    }

    // Add Appliance
    private void addAppliance() {

        try {

            String name = applianceBox.getSelectedItem().toString();

            double watt = Double.parseDouble(wattField.getText());
            int quantity = Integer.parseInt(quantityField.getText());
            double hours = Double.parseDouble(hoursField.getText());
            int days = Integer.parseInt(daysField.getText());

            if (watt <= 0 || quantity <= 0 || hours <= 0
                    || hours > 24 || days <= 0 || days > 31) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please enter valid appliance information."
                );

                return;
            }

            Appliance appliance = new StandardAppliance(
                    name, watt, quantity, hours, days
            );

            manager.addAppliance(appliance);

            tableModel.addRow(new Object[]{
                    name,
                    watt,
                    quantity,
                    hours,
                    days,
                    String.format("%.2f", appliance.calculateUnits())
            });

            resetInputFields();
            updateSummary();

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter valid numbers."
            );
        }
    }

    // Delete Selected Appliance
    private void deleteAppliance() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select an appliance first."
            );

            return;
        }

        manager.removeAppliance(selectedRow);
        tableModel.removeRow(selectedRow);

        updateSummary();
    }

    // Clear All Appliances
    private void clearAll() {

        if (manager.getAppliances().isEmpty()) {
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Do you want to delete all appliances?",
                "Confirm",
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {

            manager.clearAll();
            tableModel.setRowCount(0);

            updateSummary();
        }
    }

    // Update Summary
    private void updateSummary() {

        double units = manager.getTotalUnits();

        totalUnitsLabel.setText(
                String.format("Total Monthly Units: %.2f", units)
        );

        Appliance highest = manager.getHighestConsumer();

        if (highest != null) {

            highestLabel.setText(
                    "Highest Consumer: " + highest.getName()
            );

        } else {

            highestLabel.setText("Highest Consumer: None");
        }

        estimatedCostLabel.setText(
                "Estimated Monthly Cost: Calculate to view"
        );

        rechargeLabel.setText(
                "Recommended Recharge: Calculate to view"
        );
    }

    // Calculate Recommended Recharge
    private void calculateRecharge() {

        try {

            if (manager.getAppliances().isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please add appliances first."
                );

                return;
            }

            double rate = Double.parseDouble(rateField.getText());

            double balance = Double.parseDouble(balanceField.getText());

            double safety = Double.parseDouble(safetyField.getText());

            if (rate <= 0 || balance < 0 || safety < 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please enter valid recharge information."
                );

                return;
            }

            double totalUnits = manager.getTotalUnits();

            double estimatedCost = manager.getEstimatedCost(rate);

            double recommendedRecharge =
                    Math.max(0, estimatedCost + safety - balance);

            estimatedCostLabel.setText(
                    String.format(
                            "Estimated Monthly Cost: ৳%.2f",
                            estimatedCost
                    )
            );

            rechargeLabel.setText(
                    String.format(
                            "Recommended Recharge: ৳%.2f",
                            recommendedRecharge
                    )
            );

            String result =
                    "Monthly Units: " + String.format("%.2f", totalUnits)
                    + "\nEstimated Cost: ৳" + String.format("%.2f", estimatedCost)
                    + "\nCurrent Balance: ৳" + String.format("%.2f", balance)
                    + "\nSafety Amount: ৳" + String.format("%.2f", safety)
                    + "\n\nRecommended Recharge: ৳"
                    + String.format("%.2f", recommendedRecharge);

            JOptionPane.showMessageDialog(
                    this,
                    result,
                    "Recharge Recommendation",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter valid recharge information."
            );
        }
    }

    // Reset Input Fields
    private void resetInputFields() {

        wattField.setText("");
        quantityField.setText("");
        hoursField.setText("");

        daysField.setText("30");

        applianceBox.setSelectedIndex(0);
    }
}
