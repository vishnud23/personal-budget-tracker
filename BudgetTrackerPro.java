import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.*;
import java.util.HashMap;

public class BudgetTrackerPro extends JFrame {

    private DefaultTableModel tableModel;
    private JLabel balanceLabel;
    private JButton deleteBtn, exportBtn, chartBtn, themeBtn;
    private boolean darkMode = false;
    private double balance = 0;
    private final String FILE_NAME = "transactions.txt";

    Font mainFont = new Font("Segoe UI", Font.PLAIN, 15);
    Font headingFont = new Font("Segoe UI", Font.BOLD, 24);

    public BudgetTrackerPro() {

        setTitle("💰 Advanced Budget Tracker");
        setSize(820, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Top Title
        JLabel title = new JLabel("Personal Budget Tracker Pro", SwingConstants.CENTER);
        title.setFont(headingFont);
        title.setForeground(new Color(30, 30, 30));
        add(title, BorderLayout.NORTH);

        // Table
        tableModel = new DefaultTableModel(new String[]{"Type", "Category", "Amount"}, 0);
        JTable table = new JTable(tableModel);
        table.setFont(mainFont);
        table.setRowHeight(22);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // Input Panel
        JPanel panelBottom = new JPanel(new GridLayout(3, 1));
        JPanel formPanel = new JPanel();
        formPanel.setBackground(new Color(240, 240, 240));

        JComboBox<String> typeBox = new JComboBox<>(new String[]{"Income", "Expense"});
        JComboBox<String> categoryBox = new JComboBox<>(new String[]{"Salary", "Food", "Bills", "Travel", "Shopping", "Health", "Others"});
        JTextField amountField = new JTextField(7);

        JButton addButton = new JButton("➕ Add");

        formPanel.add(new JLabel("Type:"));
        formPanel.add(typeBox);
        formPanel.add(new JLabel("Category:"));
        formPanel.add(categoryBox);
        formPanel.add(new JLabel("Amount:"));
        formPanel.add(amountField);
        formPanel.add(addButton);

        panelBottom.add(formPanel);

        // Feature Buttons
        JPanel controlPanel = new JPanel();

        deleteBtn = new JButton("🗑 Delete");
        exportBtn = new JButton("📁 Export CSV");
        chartBtn = new JButton("📊 View Chart");
        themeBtn = new JButton("🌙 Dark Mode");

        controlPanel.add(deleteBtn);
        controlPanel.add(exportBtn);
        controlPanel.add(chartBtn);
        controlPanel.add(themeBtn);

        panelBottom.add(controlPanel);

        // Balance
        balanceLabel = new JLabel("Total Balance: ₹0.00", SwingConstants.CENTER);
        balanceLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        balanceLabel.setOpaque(true);
        balanceLabel.setBackground(new Color(60, 180, 75));
        balanceLabel.setForeground(Color.WHITE);

        panelBottom.add(balanceLabel);

        add(panelBottom, BorderLayout.SOUTH);

        // Add Transaction Action
        addButton.addActionListener(e -> {
            try {
                String type = typeBox.getSelectedItem().toString();
                String category = categoryBox.getSelectedItem().toString();
                double amount = Double.parseDouble(amountField.getText());

                if (amount <= 0) {
                    JOptionPane.showMessageDialog(this, "Enter a valid amount!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                tableModel.addRow(new Object[]{type, category, amount});
                updateBalance(type, amount);
                saveTransaction(type, category, amount);
                amountField.setText("");

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Delete Function
        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select a row to delete.");
                return;
            }

            String type = tableModel.getValueAt(row, 0).toString();
            double amount = Double.parseDouble(tableModel.getValueAt(row, 2).toString());

            if (type.equals("Income")) balance -= amount;
            else balance += amount;

            tableModel.removeRow(row);
            updateBalanceLabel();
            rewriteFile();
        });

        // Export CSV Action
        exportBtn.addActionListener(e -> exportCSV());

        // Chart Button
        chartBtn.addActionListener(e -> generateChart());

        // Theme Toggle
        themeBtn.addActionListener(this::toggleTheme);

        loadTransactions();
        updateBalanceLabel();
    }

    private void toggleTheme(ActionEvent e) {
        darkMode = !darkMode;
        getContentPane().setBackground(darkMode ? Color.DARK_GRAY : Color.WHITE);
        themeBtn.setText(darkMode ? "☀ Light Mode" : "🌙 Dark Mode");
    }

    private void generateChart() {
        HashMap<String, Double> map = new HashMap<>();

        for (int i = 0; i < tableModel.getRowCount(); i++) {
            if (tableModel.getValueAt(i, 0).equals("Expense")) {
                String cat = tableModel.getValueAt(i, 1).toString();
                double amt = Double.parseDouble(tableModel.getValueAt(i, 2).toString());
                map.put(cat, map.getOrDefault(cat, 0.0) + amt);
            }
        }

        JOptionPane.showMessageDialog(this, map.toString(), "Category-wise Spending", JOptionPane.INFORMATION_MESSAGE);
    }

    private void exportCSV() {
        try (PrintWriter pw = new PrintWriter("BudgetReport.csv")) {
            pw.println("Type,Category,Amount");
            for (int i = 0; i < tableModel.getRowCount(); i++)
                pw.println(tableModel.getValueAt(i, 0) + "," + tableModel.getValueAt(i, 1) + "," + tableModel.getValueAt(i, 2));

            JOptionPane.showMessageDialog(this, "Exported Successfully!");
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void updateBalance(String type, double amount) {
        if (type.equals("Income")) balance += amount;
        else balance -= amount;
        updateBalanceLabel();
    }

    private void updateBalanceLabel() {
        balanceLabel.setText("Total Balance: ₹" + String.format("%.2f", balance));
        balanceLabel.setBackground(balance >= 0 ? new Color(60, 180, 75) : new Color(200, 50, 50));
    }

    private void saveTransaction(String type, String category, double amount) {
        try (FileWriter fw = new FileWriter(FILE_NAME, true)) {
            fw.write(type + "," + category + "," + amount + "\n");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void rewriteFile() {
        try (FileWriter fw = new FileWriter(FILE_NAME)) {
            for (int i = 0; i < tableModel.getRowCount(); i++)
                fw.write(tableModel.getValueAt(i, 0) + "," + tableModel.getValueAt(i, 1) + "," + tableModel.getValueAt(i, 2) + "\n");
        } catch (IOException ignored) {}
    }

    private void loadTransactions() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] d = line.split(",");
                tableModel.addRow(new Object[]{d[0], d[1], Double.parseDouble(d[2])});
                updateBalance(d[0], Double.parseDouble(d[2]));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BudgetTrackerPro().setVisible(true));
    }
}