import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.ArrayList;
import java.awt.Font;
import jxl.Workbook;
import jxl.write.*;
import jxl.write.Label;
import jxl.write.Number;
import javax.swing.table.TableModel;
import java.io.File;



public class Customer {
    protected String name;
    protected String contactNumber;
    protected String address;

    public Customer() {
        System.out.println("Customer object created");
    }

    public Customer(String name, String contactNumber, String address) {
        this.name = name;
        this.contactNumber = contactNumber;
        this.address = address;
    }
    // Add Customer
    public void showCustomerAddGUI() {
        JFrame frame = new JFrame("Customer Information");
        frame.setSize(500, 300);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout(10, 10));

        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(255,165,0));
        headerPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 10));

        JLabel titleLabel = new JLabel("Add New Customer");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        headerPanel.add(titleLabel);

        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBackground(new Color(240, 240, 240));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel nameLabel = new JLabel("Customer Name:");
        nameLabel.setFont(new Font("Arial", Font.BOLD, 16));
        JTextField nameField = new JTextField();
        nameField.setFont(new Font("Arial", Font.PLAIN, 15));
        nameField.setPreferredSize(new Dimension(200, 30));

        JLabel addressLabel = new JLabel("Customer Address:");
        addressLabel.setFont(new Font("Arial", Font.BOLD, 16));
        JTextField addressField = new JTextField();
        addressField.setFont(new Font("Arial", Font.PLAIN, 15));
        addressField.setPreferredSize(new Dimension(200, 30));

        JLabel phoneLabel = new JLabel("Phone Number:");
        phoneLabel.setFont(new Font("Arial", Font.BOLD, 16));
        JTextField phoneField = new JTextField();
        phoneField.setFont(new Font("Arial", Font.PLAIN, 15));
        phoneField.setPreferredSize(new Dimension(200, 30));

        nameField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    addressField.requestFocus();
                }
            }
        });

        addressField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    phoneField.requestFocus();
                }
            }
        });



        // Adding components to input panel using GridBagConstraints
        gbc.gridx = 0;
        gbc.gridy = 0;
        inputPanel.add(nameLabel, gbc);
        gbc.gridx = 1;
        inputPanel.add(nameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        inputPanel.add(addressLabel, gbc);
        gbc.gridx = 1;
        inputPanel.add(addressField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        inputPanel.add(phoneLabel, gbc);
        gbc.gridx = 1;
        inputPanel.add(phoneField, gbc);


        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(new Color(240, 240, 240));

        JButton submitButton = new JButton("Submit");
        submitButton.setBackground(new Color(39, 174, 96));
        submitButton.setForeground(Color.WHITE);
        submitButton.setFont(new Font("Arial", Font.BOLD, 14));

        submitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String name = nameField.getText();
                String address = addressField.getText();
                String phone = phoneField.getText();

                if (name.isEmpty() || phone.isEmpty() || address.isEmpty()) {
                    JOptionPane.showMessageDialog(frame, "Please fill in all customer details before checkout.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }


                  saveCustomerToDatabase(name, phone, address);
                JOptionPane.showMessageDialog(frame,
                        "Customer successfully added!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                frame.dispose();

            }
        });
        phoneField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    submitButton.doClick();
                }
            }
        });

        buttonPanel.add(submitButton);

        frame.add(headerPanel, BorderLayout.NORTH);
        frame.add(inputPanel, BorderLayout.CENTER);
        frame.add(buttonPanel, BorderLayout.SOUTH);
        frame.setVisible(true);


    }


    private void saveCustomerToDatabase(String name, String contactNumber, String address) {
        String url = "jdbc:mysql://localhost:3306/marbel_factory";
        String user = "root";
        String password = "1234";

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            String insertQuery = "INSERT INTO customers (name, contact_number, address) " +
                    "SELECT ?, ?, ? FROM DUAL WHERE NOT EXISTS (" +
                    "    SELECT 1 FROM customers " +
                    "    WHERE name = ? AND contact_number = ? AND address = ?" +
                    ")";
            try (PreparedStatement pstmt = conn.prepareStatement(insertQuery)) {
                pstmt.setString(1, name);
                pstmt.setString(2, contactNumber);
                pstmt.setString(3, address);
                pstmt.setString(4, name);
                pstmt.setString(5, contactNumber);
                pstmt.setString(6, address);

                int rowsAffected = pstmt.executeUpdate();
                if (rowsAffected > 0) {
                    System.out.println("Inserted " + rowsAffected + " row(s) into the database.");
                } else {
                    System.out.println("Customer already exists in the database.");
                }
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public void showCustomerDetails() {
        JFrame detailFrame = new JFrame("Customer Details");
        detailFrame.setSize(300, 200);
        detailFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(3, 1));
        panel.add(new JLabel("Name: " + this.name));
        panel.add(new JLabel("Contact Number: " + this.contactNumber));
        panel.add(new JLabel("Address: " + this.address));

        detailFrame.add(panel);
        detailFrame.setLocationRelativeTo(null);
        detailFrame.setVisible(true);
    }


    public static JTable getCustomerTable() {
        final String URL = "jdbc:mysql://localhost:3306/marbel_factory";
        final String USER = "root";
        final String PASSWORD = "1234";
        String[] columnNames = {"Customer Name", "Contact Number", "Address"};
        ArrayList<Object[]> data = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String query = "SELECT name, contact_number, address FROM customers";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {
                String name = rs.getString("name");
                String contactNumber = rs.getString("contact_number");
                String address = rs.getString("address");
                data.add(new Object[]{name, contactNumber, address});
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        Object[][] tableData = data.toArray(new Object[0][]);

        DefaultTableModel tableModel = new DefaultTableModel(tableData, columnNames) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(tableModel);
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int selectedRow = table.getSelectedRow();
                    if (selectedRow != -1) {
                        String name = (String) table.getValueAt(selectedRow, 0);
                        String contactNumber = (String) table.getValueAt(selectedRow, 1);
                        String address = (String) table.getValueAt(selectedRow, 2);

                        Customer selectedCustomer = new Customer(name, contactNumber, address);
                        selectedCustomer.showCustomerDetails();
                    }
                }
            }
        });

        return table;
    }

    public static void customerToExcel(JTable table) {
        // Create a file chooser to select the location and name of the Excel file
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Excel File");
        int userSelection = fileChooser.showSaveDialog(null);

        // If user selects a file, proceed with export
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();

            // Ensure the file has the .xls extension
            if (!fileToSave.getName().endsWith(".xls")) {
                fileToSave = new File(fileToSave.getParent(), fileToSave.getName() + ".xls");
            }

            try {
                // Create a WritableWorkbook to write to the Excel file
                WritableWorkbook workbook = Workbook.createWorkbook(fileToSave);
                WritableSheet sheet = workbook.createSheet("Customers", 0);

                // Get the table model to extract the column names and data
                TableModel model = table.getModel();

                // Write the column headers to the first row
                for (int col = 0; col < model.getColumnCount(); col++) {
                    sheet.addCell(new Label(col, 0, model.getColumnName(col)));
                }

                // Write the table data to the Excel sheet
                for (int row = 0; row < model.getRowCount(); row++) {
                    for (int col = 0; col < model.getColumnCount(); col++) {
                        Object value = model.getValueAt(row, col);
                        // If the value is numeric, write it as a Number
                        if (value instanceof Number) {
                            sheet.addCell(new Number(col, row + 1, ((Number) value).getValue()));
                        } else {
                            sheet.addCell(new Label(col, row + 1, value.toString()));
                        }
                    }
                }

                // Write the data to the Excel file
                workbook.write();
                workbook.close();

                // Notify the user
                JOptionPane.showMessageDialog(null, "Customer data exported successfully to Excel!");
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "Error exporting data: " + e.getMessage());
            }
        }
    }
}
