import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.nio.file.Files;
import java.sql.*;

public class Employee extends Customer {
    protected int id;
    protected double salary;
    protected String role;
    protected String remarks;
    public byte[] photoData;

    public Employee(int id, double salary, String role, String remarks, byte[] photoData) {
        this.id = id;
        this.salary = salary;
        this.role = role;
        this.remarks = remarks;
        this.photoData = photoData;
    }

    public Employee(String name, String contactNumber, String address, int id, double salary, String role, String remarks, byte[] photoData) {
        super(name, contactNumber, address);
        this.id = id;
        this.salary = salary;
        this.role = role;
        this.remarks = remarks;
        this.photoData = photoData;
    }

    public Employee() {
        System.out.println("Employee object created");
    }

    public void addEmployeetoDatabase() {
        String url = "jdbc:mysql://localhost:3306/marbel_factory";
        String user = "root";
        String password = "1234";

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            String insertQuery = "INSERT INTO employees (name, address, contact, role, remarks, salary, photo) VALUES (?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(insertQuery)) {
                pstmt.setString(1, super.name);
                pstmt.setString(2, super.address);
                pstmt.setString(3, super.contactNumber);
                pstmt.setString(4, role);
                pstmt.setString(5, remarks);
                pstmt.setDouble(6, salary);
                pstmt.setBytes(7, photoData);

                int rowsAffected = pstmt.executeUpdate();
                if (rowsAffected > 0) {
                    System.out.println("Inserted " + rowsAffected + " row(s) into the database.");
                } else {
                    System.out.println("Not inserted");
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }


        public void showEmployees() {
        JFrame mainFrame = new JFrame("Employee List");
        mainFrame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        mainFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        mainFrame.setLayout(new BorderLayout());


        DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Name", "Contact", "Address"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable employeeTable = new JTable(model);
            JPanel headerPanel = new JPanel();
            headerPanel.setBackground(new Color(255,165,0));
            headerPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 10));

            JLabel titleLabel = new JLabel("Employee");
            titleLabel.setForeground(Color.WHITE);
            titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
            headerPanel.add(titleLabel);

            JPanel tablePanel = new JPanel(new BorderLayout());
            employeeTable.setFont(new Font("Arial", Font.PLAIN, 14));
            employeeTable.setRowHeight(25);
            employeeTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
            employeeTable.getTableHeader().setBackground(new Color(54, 69, 79));
            employeeTable.getTableHeader().setReorderingAllowed(false);
            employeeTable.getTableHeader().setForeground(Color.white);
            JScrollPane tableScrollPane = new JScrollPane(employeeTable);
            tablePanel.add(tableScrollPane, BorderLayout.CENTER);

            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            buttonPanel.setBackground(new Color(240, 240, 240));

        JButton addEmployeeButton = new JButton("Add Employee");
            addEmployeeButton.setBackground(new Color(39, 174, 96));
            addEmployeeButton.setForeground(Color.WHITE);
            addEmployeeButton.setFont(new Font("Arial", Font.BOLD, 14));

            addEmployeeButton.addActionListener(e -> {
            addEmployeeForm();
        });
            buttonPanel.add(addEmployeeButton);
            mainFrame.add(headerPanel, BorderLayout.NORTH);
            mainFrame.add(tablePanel, BorderLayout.CENTER);
        mainFrame.add(buttonPanel, BorderLayout.SOUTH);

        // Load employee data into the table
        String url = "jdbc:mysql://localhost:3306/marbel_factory";
        String user = "root";
        String password = "1234";

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            String query = "SELECT id, name, contact, address FROM employees";
            try (PreparedStatement pstmt = conn.prepareStatement(query);
                 ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[]{
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("contact"),
                            rs.getString("address")
                    });
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(mainFrame, "Error loading employee data.", "Error", JOptionPane.ERROR_MESSAGE);
        }

        // Add listener for double-clicking a row
        employeeTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) { // Double-click
                    int selectedRow = employeeTable.getSelectedRow();
                    if (selectedRow != -1) {
                        int employeeId = (int) model.getValueAt(selectedRow, 0);
                        showEmployeeDetails(employeeId, model, selectedRow);
                    }
                }
            }
        });

        mainFrame.setVisible(true);
    }

    private void showEmployeeDetails(int employeeId, DefaultTableModel model, int rowIndex) {

        JFrame detailFrame = new JFrame("Employee Details");
        detailFrame.setSize(500, 680);
        detailFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        detailFrame.setLayout(new BorderLayout(10, 10));
        detailFrame.getContentPane().setBackground(new Color(245, 245, 245));

        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BorderLayout(30, 10));
        topPanel.setBackground(new Color(245, 245, 245));

        JLabel titleLabel = new JLabel("Employee Details");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(new Color(0,0,0));
        titleLabel.setHorizontalAlignment(SwingConstants.LEFT);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        topPanel.add(titleLabel, BorderLayout.WEST);

        JLabel pictureLabel = new JLabel();
        pictureLabel.setHorizontalAlignment(SwingConstants.CENTER);
        pictureLabel.setBorder(BorderFactory.createLineBorder(new Color(0,0,0), 2));
        pictureLabel.setPreferredSize(new Dimension(200, 200));
        topPanel.add(pictureLabel, BorderLayout.EAST);

        detailFrame.add(topPanel, BorderLayout.NORTH);


        JPanel detailPanel = new JPanel();
        detailPanel.setLayout(new GridLayout(7, 2, 10, 10));
        detailPanel.setBackground(new Color(245, 245, 245));
        detailPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        Font labelFont = new Font("Arial", Font.BOLD, 16);
        Font fieldFont = new Font("Arial", Font.PLAIN, 14);
        Color textColor = new Color(60, 60, 60);

        JTextField idField = createStyledTextField(fieldFont, textColor);
        JTextField nameField = createStyledTextField(fieldFont, textColor);
        JTextField contactField = createStyledTextField(fieldFont, textColor);
        JTextField addressField = createStyledTextField(fieldFont, textColor);
        JTextField roleField = createStyledTextField(fieldFont, textColor);
        JTextField remarksField = createStyledTextField(fieldFont, textColor);
        JTextField salaryField = createStyledTextField(fieldFont, textColor);

        detailPanel.add(createStyledLabel("ID:", labelFont, textColor));
        detailPanel.add(idField);
        detailPanel.add(createStyledLabel("Name:", labelFont, textColor));
        detailPanel.add(nameField);
        detailPanel.add(createStyledLabel("Contact:", labelFont, textColor));
        detailPanel.add(contactField);
        detailPanel.add(createStyledLabel("Address:", labelFont, textColor));
        detailPanel.add(addressField);
        detailPanel.add(createStyledLabel("Role:", labelFont, textColor));
        detailPanel.add(roleField);
        detailPanel.add(createStyledLabel("Remarks:", labelFont, textColor));
        detailPanel.add(remarksField);
        detailPanel.add(createStyledLabel("Salary:", labelFont, textColor));
        detailPanel.add(salaryField);

        detailFrame.add(detailPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBackground(new Color(245, 245, 245));

        JButton deleteButton = new JButton("Delete Employee");
        deleteButton.setBackground(new Color(220, 53, 69));
        deleteButton.setForeground(Color.WHITE);
        deleteButton.setFont(new Font("Arial", Font.BOLD, 14));
        deleteButton.setFocusPainted(false);
        deleteButton.setPreferredSize(new Dimension(180, 40));
        buttonPanel.add(deleteButton);

        detailFrame.add(buttonPanel, BorderLayout.SOUTH);

        // Database connection and employee details retrieval
        String url = "jdbc:mysql://localhost:3306/marbel_factory";
        String user = "root";
        String password = "1234";

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            String query = "SELECT * FROM employees WHERE id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setInt(1, employeeId);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        idField.setText(String.valueOf(rs.getInt("id")));
                        nameField.setText(rs.getString("name"));
                        contactField.setText(rs.getString("contact"));
                        addressField.setText(rs.getString("address"));
                        roleField.setText(rs.getString("role"));
                        remarksField.setText(rs.getString("remarks"));
                        salaryField.setText(String.valueOf(rs.getDouble("salary")));

                        Blob photoBlob = rs.getBlob("photo");
                        if (photoBlob != null) {
                            byte[] photoBytes = photoBlob.getBytes(1, (int) photoBlob.length());
                            ImageIcon icon = new ImageIcon(photoBytes);
                            Image img = icon.getImage().getScaledInstance(200, 200, Image.SCALE_SMOOTH);
                            pictureLabel.setIcon(new ImageIcon(img));
                        }
                    } else {
                        JOptionPane.showMessageDialog(detailFrame, "Employee not found!", "Error", JOptionPane.ERROR_MESSAGE);
                        detailFrame.dispose();
                    }
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(detailFrame, "Error loading employee details.", "Error", JOptionPane.ERROR_MESSAGE);
        }

        // Delete button functionality
        deleteButton.addActionListener(e -> {
            int confirmation = JOptionPane.showConfirmDialog(detailFrame, "Are you sure you want to delete this employee?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirmation == JOptionPane.YES_OPTION) {
                try (Connection conn = DriverManager.getConnection(url, user, password)) {
                    String deleteQuery = "DELETE FROM employees WHERE id = ?";
                    try (PreparedStatement pstmt = conn.prepareStatement(deleteQuery)) {
                        pstmt.setInt(1, employeeId);
                        pstmt.executeUpdate();
                        model.removeRow(rowIndex); // Remove from table model
                        JOptionPane.showMessageDialog(detailFrame, "Employee deleted successfully!");
                        detailFrame.dispose();
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(detailFrame, "Error deleting employee.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        detailFrame.setVisible(true);
    }

    private JLabel createStyledLabel(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    private JTextField createStyledTextField(Font font, Color color) {
        JTextField textField = new JTextField();
        textField.setFont(font);
        textField.setForeground(color);
        textField.setBackground(new Color(245, 245, 245));
        textField.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        textField.setEditable(false);
        return textField;
    }


    public void addEmployeeForm() {
        JFrame frame = new JFrame("Employee Data Entry");
        frame.setSize(600, 680);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLayout(new BorderLayout(10, 10));

        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(54, 69, 79));
        JLabel headerLabel = new JLabel("Add Employee");
        headerLabel.setFont(new Font("Arial", Font.BOLD, 24));
        headerLabel.setForeground(Color.WHITE);
        headerPanel.add(headerLabel);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;


        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setFont(new Font("Arial", Font.BOLD, 18));
        JTextField nameField = new JTextField();
       // nameField.setPreferredSize(new Dimension(200,30));
        nameField.setFont(new Font("Arial", Font.PLAIN, 16));

        JLabel contactLabel = new JLabel("Contact:");
        contactLabel.setFont(new Font("Arial", Font.BOLD, 18));
        JTextField contactField = new JTextField();
        contactField.setFont(new Font("Arial", Font.PLAIN, 16));

        JLabel addressLabel = new JLabel("Address:");
        addressLabel.setFont(new Font("Arial", Font.BOLD, 18));
        JTextField addressField = new JTextField();
        addressField.setFont(new Font("Arial", Font.PLAIN, 16));

        JLabel salaryLabel = new JLabel("Salary:");
        salaryLabel.setFont(new Font("Arial", Font.BOLD, 18));
        JTextField salaryField = new JTextField();
        salaryField.setFont(new Font("Arial", Font.PLAIN, 16));

        JLabel roleLabel = new JLabel("Role:");
        roleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        JTextField roleField = new JTextField();
        roleField.setFont(new Font("Arial", Font.PLAIN, 16));

        JLabel remarksLabel = new JLabel("Remarks:");
        remarksLabel.setFont(new Font("Arial", Font.BOLD, 18));
        JTextField remarksField = new JTextField();
        remarksField.setFont(new Font("Arial", Font.PLAIN, 16));

        JLabel photo = new JLabel("Photo:");
        photo.setFont(new Font("Arial", Font.BOLD, 18));

        JLabel photoLabel = new JLabel("No photo selected");
        photoLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        photoLabel.setForeground(new Color(128, 128, 128));

        JButton uploadButton = new JButton("Upload Photo");
        uploadButton.setFont(new Font("Arial", Font.BOLD, 16));
        uploadButton.setBackground(new Color(255,165,0));
        uploadButton.setForeground(Color.WHITE);

        JButton saveButton = new JButton("Save to Database");
        saveButton.setFont(new Font("Arial", Font.BOLD, 16));
        saveButton.setBackground(new Color(60, 179, 113));
        saveButton.setForeground(Color.WHITE);

        nameField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    contactField.requestFocus();
                }
            }
        });
        contactField.addKeyListener(new KeyAdapter() {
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
                    salaryField.requestFocus();
                }
            }
        });
        salaryField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    roleField.requestFocus();
                }
            }
        });
        roleField.addKeyListener(new KeyAdapter() {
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
                    uploadButton.requestFocus();
                }
            }
        });
        uploadButton.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    saveButton.doClick();
                }
            }
        });


        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(nameLabel, gbc);

        gbc.gridx = 1; gbc.gridy = 0;
        formPanel.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(contactLabel, gbc);

        gbc.gridx = 1; gbc.gridy = 1;
        formPanel.add(contactField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(addressLabel, gbc);

        gbc.gridx = 1; gbc.gridy = 2;
        formPanel.add(addressField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(salaryLabel, gbc);

        gbc.gridx = 1; gbc.gridy = 3;
        formPanel.add(salaryField, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(roleLabel, gbc);

        gbc.gridx = 1; gbc.gridy = 4;
        formPanel.add(roleField, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(remarksLabel, gbc);

        gbc.gridx = 1; gbc.gridy = 5;
        formPanel.add(remarksField, gbc);

        gbc.gridx = 0; gbc.gridy = 6;
        formPanel.add(photo, gbc);

        gbc.gridx = 1; gbc.gridy = 6;
        formPanel.add(photoLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 7;
        formPanel.add(uploadButton, gbc);

        gbc.gridx = 1; gbc.gridy = 7;
        formPanel.add(saveButton, gbc);

        uploadButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            int result = fileChooser.showOpenDialog(null);
            if (result == JFileChooser.APPROVE_OPTION) {
                try {
                    java.io.File file = fileChooser.getSelectedFile();
                    photoData = Files.readAllBytes(file.toPath()); // Read all bytes from the selected file
                    photoLabel.setText("Photo Selected: " + file.getName());
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(frame, "Error reading photo file: " + ex.getMessage());
                }
            }
        });

        // Save button functionality
        saveButton.addActionListener(e -> {
            try {
                String name = nameField.getText();
                String contact = contactField.getText();
                String address = addressField.getText();
                double salary = Double.parseDouble(salaryField.getText());
                String role = roleField.getText();
                String remarks = remarksField.getText();

                Employee employee = new Employee(name, contact, address, id, salary, role, remarks, photoData);
                employee.addEmployeetoDatabase();

                JOptionPane.showMessageDialog(frame, "Employee saved successfully!");
                frame.dispose(); // Close the form after saving
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(frame, "Error: " + ex.getMessage());
            }
        });


        frame.add(headerPanel, BorderLayout.NORTH);
        frame.add(formPanel, BorderLayout.CENTER);
        frame.setVisible(true);
    }


}





