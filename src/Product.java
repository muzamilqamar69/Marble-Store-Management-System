import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.ArrayList;

public class Product {
    private int id;
    private String name;
    private String category;
    private double price;

    private JTextField productNameField;
    private JTextField productPriceField;
    private JList<String> productCategoryList;
    private JButton addButton;

    public Product() {
        System.out.println("Product object created");
    }

    public Product(int id, String name, String category, double price) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
    }

    public Product(String name, double price) {
        this.name = name;
        this.price = price;
    }
    // Function for Product List
    public void displayProductTable() {
        JTable productTable = getProductTable();

        JFrame frame = new JFrame("Product List");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout(10, 10));


        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(54,69,79));
        headerPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 10));

        JLabel titleLabel = new JLabel("Product Table");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        headerPanel.add(titleLabel);


        productTable.setFillsViewportHeight(true);
        productTable.setFont(new Font("Arial", Font.PLAIN, 14));
        productTable.setRowHeight(25);
        productTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 18));
        productTable.getTableHeader().setBackground(new Color(255,165,0));
        productTable.getTableHeader().setForeground(Color.BLACK);

        JScrollPane tableScrollPane = new JScrollPane(productTable);
        tableScrollPane.setBorder(BorderFactory.createTitledBorder("Product List"));


        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(245, 245, 245));
        buttonPanel.setLayout(new FlowLayout(FlowLayout.RIGHT));

        frame.add(headerPanel, BorderLayout.NORTH);
        frame.add(tableScrollPane, BorderLayout.CENTER);
        frame.setVisible(true);
    }

    // Fetch Product Table
    public JTable getProductTable() {
        final String URL = "jdbc:mysql://localhost:3306/marbel_factory";
        final String USER = "root";
        final String PASSWORD = "1234";

        String[] columnNames = {"Product ID", "Product Name", "Category", "Price"};
        ArrayList<Object[]> data = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String query = "SELECT id, name, category, price FROM products ORDER BY name ASC";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                String category = rs.getString("category");
                double price = rs.getDouble("price");
                data.add(new Object[]{id, name, category, price});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error fetching data: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }

        Object[][] tableData = data.toArray(new Object[0][]);
        DefaultTableModel tableModel = new DefaultTableModel(tableData, columnNames) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        return new JTable(tableModel);
    }


    // Function for Add Product
    public void addProductGUI() {
        JFrame frame = new JFrame("Add Product");
        frame.setSize(500, 300);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout(10, 10));

        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(54,69,79));
        headerPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 10));

        JLabel titleLabel = new JLabel("Add New Product");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        headerPanel.add(titleLabel);

        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBackground(new Color(240, 240, 240));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel nameLabel = new JLabel("Product Name:");
        nameLabel.setFont(new Font("Arial", Font.BOLD, 16));
        productNameField = new JTextField();
        productNameField.setFont(new Font("Arial", Font.PLAIN, 15));
        productNameField.setPreferredSize(new Dimension(200,30));

        JLabel priceLabel = new JLabel("Product Price:");
        priceLabel.setFont(new Font("Arial", Font.BOLD, 16));
        productPriceField = new JTextField();
        productPriceField.setFont(new Font("Arial", Font.PLAIN, 15));
        productPriceField.setPreferredSize(new Dimension(200,30));

        JLabel categoryLabel = new JLabel("Select Category:");
        categoryLabel.setFont(new Font("Arial", Font.BOLD, 16));

        String[] categories = {"Marble", "Granite", "Kitchen", "Stairs", "Skirting", "Tuff Tile", "Border", "Others"};
        JComboBox<String> categoryDropdown = new JComboBox<>(categories);
        categoryDropdown.setFont(new Font("Arial", Font.PLAIN, 15));
        categoryDropdown.setBackground(Color.WHITE);

        productNameField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    productPriceField.requestFocus();
                }
            }
        });

        productPriceField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    categoryDropdown.requestFocus();
                }
            }
        });

        categoryDropdown.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    addButton.requestFocus();
                }
            }
        });

        // Arangement in Grids by Column & Rows
        gbc.gridx = 0;
        gbc.gridy = 0;
        inputPanel.add(nameLabel, gbc);
        gbc.gridx = 1;
        gbc.gridy = 0;
        inputPanel.add(productNameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        inputPanel.add(priceLabel, gbc);
        gbc.gridx = 1;
        gbc.gridy = 1;
        inputPanel.add(productPriceField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        inputPanel.add(categoryLabel, gbc);
        gbc.gridx = 1;
        gbc.gridy = 2;
        inputPanel.add(categoryDropdown, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(new Color(240, 240, 240));

        addButton = new JButton("Add Product");
        addButton.setBackground(new Color(39, 174, 96));
        addButton.setForeground(Color.WHITE);
        addButton.setFont(new Font("Arial", Font.BOLD, 14));
        addButton.addActionListener(e -> {
            String name = productNameField.getText();
            String category = (String) categoryDropdown.getSelectedItem();
            double price;

            try {
                price = Double.parseDouble(productPriceField.getText());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame,
                        "Please enter a valid number for the price",
                        "Input Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (name.isEmpty() || category == null) {
                JOptionPane.showMessageDialog(frame,
                        "Please fill in all fields and select a category",
                        "Input Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            saveProduct(name, price, category);
            frame.dispose();
        });

        addButton.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    addButton.doClick();
                }
            }
        });

        buttonPanel.add(addButton);
        frame.add(headerPanel, BorderLayout.NORTH);
        frame.add(inputPanel, BorderLayout.CENTER);
        frame.add(buttonPanel, BorderLayout.SOUTH);
        frame.setVisible(true);
    }

    //Validation for Text Fields and return values

    private class SubmitButtonListener implements ActionListener {
        private JFrame frame;

        public SubmitButtonListener(JFrame frame) {
            this.frame = frame;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            name = productNameField.getText();
            category = productCategoryList.getSelectedValue();
            try {
                price = Double.parseDouble(productPriceField.getText());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame,
                        "Please enter a valid number for the price",
                        "Input Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (name.isEmpty() || category == null) {
                JOptionPane.showMessageDialog(frame,
                        "Please fill in all fields and select a category",
                        "Input Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            saveProduct(name, price, category);
            frame.dispose();
        }
    }


    // Method to Save Product in Database
    private void saveProduct(String productName, double productPrice, String productCategory) {
        final String URL = "jdbc:mysql://localhost:3306/marbel_factory";
        final String USER = "root";
        final String PASSWORD = "1234";

        String query = "INSERT INTO products (name, category, price) VALUES (?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, productName);
            pstmt.setString(2, productCategory);
            pstmt.setDouble(3, productPrice);

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                JOptionPane.showMessageDialog(null,
                        "Product saved successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }



    // Edit / Remove Product Dialog
    public void DialogBox() {
        JDialog dialog = new JDialog();
        dialog.setTitle("Edit/Remove Product");
        dialog.setSize(300, 150);
        dialog.setLayout(new BorderLayout());
        dialog.setModal(true);
        dialog.setLocationRelativeTo(null);


        JLabel messageLabel = new JLabel("What would you like to do?", SwingConstants.CENTER);
        messageLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        dialog.add(messageLabel, BorderLayout.CENTER);

        // panel for buttons
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 10));

        // Edit Product button
        JButton editButton = new JButton("Edit Product");
        editButton.setBackground(new Color(34, 139, 34)); // Forest Green
        editButton.setForeground(Color.WHITE);
        editButton.setFocusPainted(false);
        editButton.setFont(new Font("Arial", Font.PLAIN, 12));
        editButton.addActionListener(e -> {
            dialog.dispose();
            new EditRemoveProduct(true); // Pass true for Edit mode
        });

        //Remove Product button
        JButton removeButton = new JButton("Remove Product");
        removeButton.setBackground(new Color(220, 20, 60)); // Crimson
        removeButton.setForeground(Color.WHITE);
        removeButton.setFocusPainted(false);
        removeButton.setFont(new Font("Arial", Font.PLAIN, 12));
        removeButton.addActionListener(e -> {
            dialog.dispose();
            new EditRemoveProduct(false); // Pass false for Remove mode
        });

        // Add buttons to the panel
        buttonPanel.add(editButton);
        buttonPanel.add(removeButton);

        // Add the button panel to the dialog
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    // Edit / Remove
    class EditRemoveProduct extends JFrame {
        private JTable productTable;
        private DefaultTableModel tableModel;

        public EditRemoveProduct(boolean isEdit) {
            setTitle(isEdit ? "Edit Product" : "Remove Product");
            setExtendedState(JFrame.MAXIMIZED_BOTH);
            setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            setLayout(new BorderLayout(10,10));
            setLocationRelativeTo(null);
            //Product Table for Both Edit Remove
            String[] columns = {"Product ID", "Name", "Category", "Price"};
            tableModel = new DefaultTableModel(columns, 0);
            productTable = getProductTable();
            populateTableModel();
            productTable = new JTable((tableModel));

            JPanel headerPanel = new JPanel();
            headerPanel.setBackground(new Color(54,69,79));
            headerPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 10));

            JLabel titleLabel = new JLabel("Product Table");
            titleLabel.setForeground(Color.WHITE);
            titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
            headerPanel.add(titleLabel);

            productTable.setFillsViewportHeight(true);
            productTable.setFont(new Font("Arial", Font.PLAIN, 14));
            productTable.setRowHeight(25);
            productTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 18));
            productTable.getTableHeader().setBackground(new Color(255,165,0));
            productTable.getTableHeader().setForeground(Color.white);

            JScrollPane tableScrollPane = new JScrollPane(productTable);
            tableScrollPane.setBorder(BorderFactory.createTitledBorder("Product List"));

            JPanel buttonPanel = new JPanel();
            buttonPanel.setBackground(new Color(245, 245, 245));
            buttonPanel.setLayout(new FlowLayout(FlowLayout.RIGHT));

            add(headerPanel, BorderLayout.NORTH);
            add(tableScrollPane, BorderLayout.CENTER);
            add(new JScrollPane(productTable), BorderLayout.CENTER);
            if (isEdit) {
                EditTab();
            } else {
                RemoveTab();
            }

            setVisible(true);
        }


        private void populateTableModel() {
            final String URL = "jdbc:mysql://localhost:3306/marbel_factory";
            final String USER = "root";
            final String PASSWORD = "1234";

            try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
                String query = "SELECT id, name, category, price FROM products ORDER BY name ASC";
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(query);
                while (rs.next()) {
                    int id = rs.getInt("id");
                    String name = rs.getString("name");
                    String category = rs.getString("category");
                    double price = rs.getDouble("price");
                    tableModel.addRow(new Object[]{id, name, category, price});
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        // For Edit Product
        private void EditTab() {

            JPanel formPanel = new JPanel(new GridLayout(6, 2, 50, 50)); // 4 rows, 2 columns with spacing
            formPanel.setBorder(BorderFactory.createTitledBorder("Edit Product"));
            formPanel.setBackground(Color.WHITE);

            JLabel nameLabel = new JLabel("New Name:");
            JLabel categoryLabel = new JLabel("New Category:");
            JLabel priceLabel = new JLabel("New Price:");

            JTextField nameField = new JTextField();
            JComboBox<String> categoryBox = new JComboBox<>(new String[]{
                    "Marble", "Granite", "Kitchen", "Stairs", "Skirting",
                    "Tuff Tile", "Border", "Others"
            });
            categoryBox.setFont(new Font("Arial", Font.PLAIN, 15));
            categoryBox.setBackground(Color.WHITE);
            JTextField priceField = new JTextField();

            JButton saveButton = new JButton("Save Changes");
            saveButton.setFont(new Font("Arial", Font.BOLD, 14));
            saveButton.setBackground(new Color(60, 179, 113));
            saveButton.setForeground(Color.WHITE);


            Font labelFont = new Font("Arial", Font.BOLD, 14);
            nameLabel.setFont(labelFont);
            categoryLabel.setFont(labelFont);
            priceLabel.setFont(labelFont);

            nameField.addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                        categoryBox.requestFocus();
                    }
                }
            });
            categoryBox.addKeyListener(new KeyAdapter() {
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

            formPanel.add(nameLabel);
            formPanel.add(nameField);
            formPanel.add(categoryLabel);
            formPanel.add(categoryBox);
            formPanel.add(priceLabel);
            formPanel.add(priceField);
            formPanel.add(new JLabel());
            formPanel.add(saveButton);

            // Add ActionListener for save button
            saveButton.addActionListener(e -> {
                int selectedRow = productTable.getSelectedRow();
                if (selectedRow == -1) {
                    JOptionPane.showMessageDialog(this, "Please select a product to edit.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                try {
                    String name = nameField.getText();
                    String category = (String) categoryBox.getSelectedItem();
                    double price = Double.parseDouble(priceField.getText());

                    int productId = (int) productTable.getValueAt(selectedRow, 0);
                    updateProductInDatabase(productId, name, category, price);

                    tableModel.setValueAt(name, selectedRow, 1);
                    tableModel.setValueAt(category, selectedRow, 2);
                    tableModel.setValueAt(price, selectedRow, 3);

                    JOptionPane.showMessageDialog(this, "Product updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Please enter valid data.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            });

            // Add a listener to the table to populate the fields
            productTable.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    int selectedRow = productTable.getSelectedRow();
                    if (selectedRow != -1) {
                        // Get the selected product details
                        String name = (String) productTable.getValueAt(selectedRow, 1);
                        String category = (String) productTable.getValueAt(selectedRow, 2);
                        double price = (double) productTable.getValueAt(selectedRow, 3);

                        // Populate the text fields and combo box
                        nameField.setText(name);
                        categoryBox.setSelectedItem(category);
                        priceField.setText(String.valueOf(price));
                    }
                }
            });

              add(formPanel, BorderLayout.EAST);
        }



       // Update product
        private void updateProductInDatabase(int productId, String name, String category, double price) {
            final String URL = "jdbc:mysql://localhost:3306/marbel_factory";
            final String USER = "root";
            final String PASSWORD = "1234";

            String query = "UPDATE products SET name = ?, category = ?, price = ? WHERE id = ?";
            try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
                 PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setString(1, name);
                pstmt.setString(2, category);
                pstmt.setDouble(3, price);
                pstmt.setInt(4, productId);
                pstmt.executeUpdate();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }


        // for Remove Tab
        private void RemoveTab() {
            JButton removeButton = new JButton("Remove Product");
            removeButton.setFont(new Font("Arial", Font.BOLD, 14));
            removeButton.setBackground(new Color(255,0,0));
            removeButton.setForeground(Color.WHITE);

            removeButton.addActionListener(e -> {
                int selectedRow = productTable.getSelectedRow();
                if (selectedRow == -1) {
                    JOptionPane.showMessageDialog(this, "Please select a product to remove.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                int productId = (int) productTable.getValueAt(selectedRow, 0);
                deleteProductFromDatabase(productId);
                tableModel.removeRow(selectedRow);

                JOptionPane.showMessageDialog(this, "Product removed successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            });

            add(removeButton, BorderLayout.SOUTH);
        }


        // Delete Product
        private void deleteProductFromDatabase(int productId) {
            final String URL = "jdbc:mysql://localhost:3306/marbel_factory";
            final String USER = "root";
            final String PASSWORD = "1234";

            String query = "DELETE FROM products WHERE id = ?";
            try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
                 PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setInt(1, productId);
                pstmt.executeUpdate();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }}


