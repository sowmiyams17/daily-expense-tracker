import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import java.util.List;
import java.util.ArrayList;


public class ExpenseTrackerGUI {

    private JFrame frame;
    private JTable table;
    private DefaultTableModel model;

    private JTextField itemField, amountField, dateField;
    private JComboBox<String> categoryBox;
    private JLabel totalLabel;

    private DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private ExpenseStorage storage = new ExpenseStorage("expenses.csv");

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ExpenseTrackerGUI().start());
    }

    public void start() {
        frame = new JFrame("Daily Expense Tracker");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(780, 600);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout());

        buildTopPanel();
        buildTablePanel();
        buildBottomPanel();

        loadData();
        frame.setVisible(true);
    }

    private void buildTopPanel() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(new Color(220, 240, 255));

        JLabel title = new JLabel("Daily Expense Tracker");
        title.setFont(new Font("SansSerif", Font.BOLD, 26));
        title.setForeground(new Color(10, 40, 80));
        title.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));

        top.add(title, BorderLayout.WEST);
        frame.add(top, BorderLayout.NORTH);
    }

    private void buildTablePanel() {
        model = new DefaultTableModel(
            new Object[]{"ID", "Item", "Category", "Amount (₹)", "Date"}, 
            0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(model);
        table.setRowHeight(28);
        table.setSelectionBackground(new Color(180, 215, 230));

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
        frame.add(sp, BorderLayout.CENTER);
    }

    private void buildBottomPanel() {
        JPanel bottom = new JPanel();
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        bottom.setBackground(new Color(224, 243, 255));

        // Input fields
        JPanel input = new JPanel(new GridLayout(4, 2, 10, 10));
        input.setBackground(new Color(224, 243, 255));

        itemField = new JTextField();
        amountField = new JTextField();
        dateField = new JTextField(LocalDate.now().format(dtf));
        categoryBox = new JComboBox<>(new String[]{"Food", "Travel", "Bills"});

        input.add(new JLabel("Item:"));
        input.add(itemField);

        input.add(new JLabel("Amount (₹):"));
        input.add(amountField);

        input.add(new JLabel("Date (YYYY-MM-DD):"));
        input.add(dateField);

        input.add(new JLabel("Category:"));
        input.add(categoryBox);

        bottom.add(input);

        // Buttons
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 12));
        buttons.setBackground(new Color(224, 243, 255));

        JButton addBtn = btn("Add Expense");
        JButton viewAllBtn = btn("View All");
        JButton totalBtn = btn("Total");
        JButton saveBtn = btn("Save");
        JButton exitBtn = btn("Exit");

        buttons.add(addBtn);
        buttons.add(viewAllBtn);
        buttons.add(totalBtn);
        buttons.add(saveBtn);
        buttons.add(exitBtn);

        addBtn.addActionListener(e -> addExpense());
        viewAllBtn.addActionListener(e -> table.clearSelection());
        totalBtn.addActionListener(e -> showTotals());
        saveBtn.addActionListener(e -> saveData());
        exitBtn.addActionListener(e -> frame.dispose());

        bottom.add(buttons);

        // Total label
        totalLabel = new JLabel("Total Spent: ₹0.00");
        totalLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        totalLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        bottom.add(totalLabel);

        frame.add(bottom, BorderLayout.SOUTH);
    }

    private JButton btn(String text) {
        JButton b = new JButton(text);
        b.setBackground(Color.WHITE);
        b.setForeground(new Color(10, 40, 80));
        b.setBorder(BorderFactory.createLineBorder(new Color(10, 40, 80)));
        return b;
    }

    private void addExpense() {
        String item = itemField.getText().trim();
        String amtStr = amountField.getText().trim();

        if (item.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Enter an item");
            return;
        }

        double amt;
        try {
            amt = Double.parseDouble(amtStr);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(frame, "Invalid amount");
            return;
        }

        String date = dateField.getText().trim();
        String category = categoryBox.getSelectedItem().toString();

        int id = model.getRowCount() + 1;

        model.addRow(new Object[]{
            id, item, category, String.format("%.2f", amt), date
        });

        updateTotal();
        itemField.setText("");
        amountField.setText("");
        dateField.setText(LocalDate.now().format(dtf));
    }

    private void showTotals() {
        double food = 0, travel = 0, bills = 0, total = 0;

        for (int i = 0; i < model.getRowCount(); i++) {
            double amt = Double.parseDouble(model.getValueAt(i, 3).toString());
            String cat = model.getValueAt(i, 2).toString();

            total += amt;
            if (cat.equals("Food")) food += amt;
            else if (cat.equals("Travel")) travel += amt;
            else if (cat.equals("Bills")) bills += amt;
        }

        JOptionPane.showMessageDialog(frame,
            "Total Spent: ₹" + total + "\nFood: ₹" + food +
            "\nTravel: ₹" + travel + "\nBills: ₹" + bills);
    }

    private void updateTotal() {
        double sum = 0;
        for (int i = 0; i < model.getRowCount(); i++) {
            sum += Double.parseDouble(model.getValueAt(i, 3).toString());
        }
        totalLabel.setText("Total Spent: ₹" + String.format("%.2f", sum));
    }

    private void loadData() {
        try {
            for (Expense e : storage.load()) {
                model.addRow(new Object[]{
                    e.getId(), e.getItem(), e.getCategory(),
                    e.getAmount(), e.getDate()
                });
            }
            updateTotal();
        } catch (Exception ignored) {}
    }

    private void saveData() {
        try {
            List <Expense> list = new ArrayList<>();
            for (int i = 0; i < model.getRowCount(); i++) {
                int id = Integer.parseInt(model.getValueAt(i, 0).toString());
                String item = model.getValueAt(i, 1).toString();
                String cat = model.getValueAt(i, 2).toString();
                double amt = Double.parseDouble(model.getValueAt(i, 3).toString());
                String date = model.getValueAt(i, 4).toString();

                list.add(new Expense(id, item, cat, amt, date));
            }
            storage.save(list);
            JOptionPane.showMessageDialog(frame, "Saved successfully!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(frame, "Error saving: " + e.getMessage());
        }
    }
}
