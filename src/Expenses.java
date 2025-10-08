import javax.swing.*;
import java.awt.*;
import java.awt.Font;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.sql.*;
import java.text.*;
import java.util.Date;
import com.toedter.calendar.JCalendar;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import com.toedter.calendar.JDateChooser;
import jxl.*;
import jxl.write.*;
import jxl.write.Label;
import java.io.File;
import java.io.IOException;

public class Expenses {

    public Expenses() {
        // Options
        JFrame frame = new JFrame("Expenses Options");
        frame.setSize(300, 200);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel label = new JLabel("What Do You Like to Do", SwingConstants.CENTER);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        label.setFont(new Font("Segoe UI", Font.BOLD, 18));
        panel.add(label);
        panel.add(Box.createRigidArea(new Dimension(0, 15))); // Spacer

        JButton addExpenseButton = new JButton("Add Expense");
        addExpenseButton.setBackground(new Color(34, 139, 34));
        addExpenseButton.setForeground(Color.WHITE);
        addExpenseButton.setFocusPainted(false);
        addExpenseButton.setFont(new Font("Arial", Font.PLAIN, 12));
        addExpenseButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton showExpenseButton = new JButton("Show Expense");
        showExpenseButton.setBackground(new Color(255,165,0));
        showExpenseButton.setForeground(Color.WHITE);
        showExpenseButton.setFocusPainted(false);
        showExpenseButton.setFont(new Font("Arial", Font.PLAIN, 12));
        showExpenseButton.setAlignmentX(Component.CENTER_ALIGNMENT);


        addExpenseButton.addActionListener(e -> {
            frame.dispose();
                AddExpense();
        });
        showExpenseButton.addActionListener(e -> {
            frame.dispose();;
                ShowExpense();
                });

        panel.add(addExpenseButton);
        panel.add(Box.createRigidArea(new Dimension(0, 10))); // Spacer
        panel.add(showExpenseButton);

        frame.add(panel, BorderLayout.CENTER);
        frame.setVisible(true);


    }

    // AddExpense
    public void AddExpense() {
        JFrame addExpenseFrame = new JFrame("Add Expense");
        addExpenseFrame.setSize(450, 450);
        addExpenseFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        addExpenseFrame.setLocationRelativeTo(null);
        addExpenseFrame.setLayout(new BorderLayout(10, 10));


        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(54, 69, 79));
        JLabel headerLabel = new JLabel("Add Expense", JLabel.CENTER);
        headerLabel.setFont(new Font("Arial", Font.BOLD, 22));
        headerLabel.setForeground(Color.WHITE);
        headerPanel.setPreferredSize(new Dimension(450, 50));
        headerPanel.add(headerLabel);
        addExpenseFrame.add(headerPanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new GridLayout(5, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        formPanel.setBackground(Color.WHITE);

        JLabel nameLabel = new JLabel("Expense Name:");
        nameLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        JTextField nameField = new JTextField();
        nameField.setFont(new Font("Arial", Font.PLAIN, 14));
        nameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0,0,0), 1),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));

        JLabel priceLabel = new JLabel("Price:");
        priceLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        JTextField priceField = new JTextField();
        priceField.setFont(new Font("Arial", Font.PLAIN, 14));
        priceField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0,0,0), 1),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));

        JLabel remarksLabel = new JLabel("Remarks:");
        remarksLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        JTextField remarksField = new JTextField();
        remarksField.setFont(new Font("Arial", Font.PLAIN, 14));
        remarksField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0,0,0), 1),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));

        JLabel dateTimeLabel = new JLabel("Date & Time:");
        dateTimeLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String currentDateTime = formatter.format(new Date());
        JTextField dateTimeField = new JTextField(currentDateTime);
        dateTimeField.setFont(new Font("Arial", Font.PLAIN, 14));
        dateTimeField.setEditable(false);

        JButton saveButton = new JButton("Save");
        saveButton.setFont(new Font("Arial", Font.BOLD, 16));
        saveButton.setBackground(new Color(0, 153, 76));
        saveButton.setForeground(Color.WHITE);
        saveButton.setFocusPainted(false);
        saveButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        nameField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    priceField.requestFocus();
                }
            }
        });

        priceField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    remarksField.requestFocus();
                }
            }
        });

        remarksField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    saveButton.requestFocus();
                }
            }
        });
        saveButton.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    saveButton.doClick();
                }
            }
        });

        saveButton.addActionListener(e -> {
            String name = nameField.getText();
            String remarks = remarksField.getText();
            String priceText = priceField.getText();
            String dateTime = dateTimeField.getText();


            try {
                int price = Integer.parseInt(priceText);
                String url = "jdbc:mysql://localhost:3306/marbel_factory";
                String user = "root";
                String password = "1234";

                try (Connection conn = DriverManager.getConnection(url, user, password)) {
                    String query = "INSERT INTO expenses (name, price, remarks, date_time) VALUES (?, ?, ?, ?)";
                    try (PreparedStatement stmt = conn.prepareStatement(query)) {
                        stmt.setString(1, name);
                        stmt.setInt(2, price);
                        stmt.setString(3, remarks);
                        stmt.setString(4, dateTime);
                        stmt.executeUpdate();
                    }
                    JOptionPane.showMessageDialog(addExpenseFrame, "Expense saved successfully!");
                    addExpenseFrame.dispose();
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(addExpenseFrame, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(addExpenseFrame, "Please enter a valid Price.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        formPanel.add(nameLabel);
        formPanel.add(nameField);
        formPanel.add(priceLabel);
        formPanel.add(priceField);
        formPanel.add(remarksLabel);
        formPanel.add(remarksField);
        formPanel.add(dateTimeLabel);
        formPanel.add(dateTimeField);
        formPanel.add(new JLabel());
        formPanel.add(saveButton);

        addExpenseFrame.add(formPanel, BorderLayout.CENTER);
        addExpenseFrame.setVisible(true);
    }



    public void ShowExpense() {
        JFrame showExpenseFrame = new JFrame("Show Expense");
        showExpenseFrame.setSize(450, 350);
        showExpenseFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        showExpenseFrame.setLayout(new BorderLayout());
        showExpenseFrame.setLocationRelativeTo(null);

        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(54,69,79));
        headerPanel.setPreferredSize(new Dimension(showExpenseFrame.getWidth(), 50));
        JLabel headerLabel = new JLabel("Show Expenses", JLabel.CENTER);
        headerLabel.setFont(new Font("Arial", Font.BOLD, 24));
        headerLabel.setForeground(Color.WHITE);
        headerPanel.setLayout(new BorderLayout());
        headerPanel.add(headerLabel, BorderLayout.CENTER);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        mainPanel.setBackground(Color.WHITE);


        JPanel datePanel = new JPanel(new GridBagLayout());
        datePanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        JLabel fromLabel = new JLabel("From Date:");
        fromLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        JDateChooser fromDateChooser = new JDateChooser();
        fromDateChooser.setDateFormatString("yyyy-MM-dd");
        fromDateChooser.setPreferredSize(new Dimension(140, 30));

        JLabel toLabel = new JLabel("To Date:");
        toLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        JDateChooser toDateChooser = new JDateChooser();
        toDateChooser.setDateFormatString("yyyy-MM-dd");
        toDateChooser.setPreferredSize(new Dimension(140, 30));
        gbc.gridx = 0; gbc.gridy = 0;
        datePanel.add(fromLabel, gbc);
        gbc.gridx = 1;
        datePanel.add(fromDateChooser, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        datePanel.add(toLabel, gbc);
        gbc.gridx = 1;
        datePanel.add(toDateChooser, gbc);

        JButton showButton = new JButton("Show Expenses");
        showButton.setFont(new Font("Arial", Font.BOLD, 16));
        showButton.setBackground(new Color(39, 174, 96));
        showButton.setForeground(Color.WHITE);
        showButton.setFocusPainted(false);
        showButton.setBorderPainted(false);
        showButton.setPreferredSize(new Dimension(200, 40));

        showButton.addActionListener(e -> {
            showExpenseFrame.dispose();
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            String fromDate = fromDateChooser.getDate() != null ? dateFormat.format(fromDateChooser.getDate()) : "";
            String toDate = toDateChooser.getDate() != null ? dateFormat.format(toDateChooser.getDate()) : "";


            if (!fromDate.isEmpty() && !toDate.isEmpty()) {
                JFrame detailsFrame = new JFrame("Expense Details");
                detailsFrame.setExtendedState(detailsFrame.MAXIMIZED_BOTH);
                detailsFrame.setLayout(new BorderLayout());
                detailsFrame.setLocationRelativeTo(null);



                String[] columnNames = {"ID", "Name", "Price", "Remarks", "Date & Time"};
                DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0);
                JTable table = new JTable(tableModel);

                table.setFont(new Font("Arial", Font.PLAIN, 14));
                table.setRowHeight(30);
                table.setShowVerticalLines(true);
                table.setRowHeight(30);
                table.setGridColor(new Color(240, 240, 240));
                JTableHeader tableHeader = table.getTableHeader();
                tableHeader.setFont(new Font("Arial", Font.BOLD, 14));
                tableHeader.setBackground(new Color(255,165,0));
                tableHeader.setForeground(Color.BLACK);

                try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/marbel_factory", "root", "1234")) {
                    String query = "SELECT * FROM expenses WHERE date_time BETWEEN ? AND ? ORDER BY date_time ASC";
                    try (PreparedStatement stmt = conn.prepareStatement(query)) {
                        stmt.setString(1, fromDate + " 00:00:00");
                        stmt.setString(2, toDate + " 23:59:59");

                        ResultSet rs = stmt.executeQuery();
                        int totalPrice = 0;
                        while (rs.next()) {
                            int price = rs.getInt("price");
                            totalPrice += price;
                            tableModel.addRow(new Object[]{
                                    rs.getInt("id"),
                                    rs.getString("name"),
                                    price,
                                    rs.getString("remarks"),
                                    rs.getString("date_time")
                            });
                        }
                        tableModel.addRow(new Object[]{"", "Total", totalPrice, "", ""});
                    }
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(detailsFrame, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }

                JScrollPane scrollPane = new JScrollPane(table);
                JButton exportButton = new JButton("Export as Excel");
                exportButton.setBackground((new Color(39,174,96)));
                exportButton.setForeground(Color.WHITE);
                exportButton.setFont(new Font("Arial", Font.BOLD, 14));
                exportButton.addActionListener(evt -> exportToExcel(tableModel));

                detailsFrame.add(scrollPane, BorderLayout.CENTER);
                detailsFrame.add(exportButton, BorderLayout.SOUTH);
                detailsFrame.setVisible(true);
            } else {
                JOptionPane.showMessageDialog(showExpenseFrame, "Please select valid dates.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        mainPanel.add(datePanel);
        mainPanel.add(Box.createVerticalStrut(20));
        mainPanel.add(showButton);

        // Add header and main panel to frame
        showExpenseFrame.add(headerPanel, BorderLayout.NORTH);
        showExpenseFrame.add(mainPanel, BorderLayout.CENTER);
        showExpenseFrame.setVisible(true);
    }

    private String selectDate() {
        JCalendar calendar = new JCalendar();
        int result = JOptionPane.showConfirmDialog(null, calendar, "Select Date", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            Date selectedDate = calendar.getDate();
            return new SimpleDateFormat("yyyy-MM-dd").format(selectedDate);
        }
        return null;
    }



    private void exportToExcel(DefaultTableModel tableModel) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Excel File");
        fileChooser.setSelectedFile(new File("expenses.xls"));
        int userSelection = fileChooser.showSaveDialog(null);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();

            try {
                WritableWorkbook workbook = Workbook.createWorkbook(file);
                WritableSheet sheet = workbook.createSheet("Expenses", 0);
                for (int i = 0; i < tableModel.getColumnCount(); i++) {
                    Label label = new Label(i, 0, tableModel.getColumnName(i));
                    sheet.addCell(label);
                }
                for (int row = 0; row < tableModel.getRowCount(); row++) {
                    for (int col = 0; col < tableModel.getColumnCount(); col++) {
                        Label label = new Label(col, row + 1, String.valueOf(tableModel.getValueAt(row, col)));
                        sheet.addCell(label);
                    }
                }
                workbook.write();
                workbook.close();

                JOptionPane.showMessageDialog(null, "Data exported to " + file.getAbsolutePath());
            } catch (WriteException | IOException ex) {
                JOptionPane.showMessageDialog(null, "Error exporting data: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

}
