import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.ArrayList;
import com.toedter.calendar.JDateChooser;

public class Dashboard {
    private JFrame frame;
    private JPanel customerPanel, categoryPanel, bottomPanel;

    private JTable productTable;
    private DefaultTableModel productTableModel;
    private JTable cartTable;
    private DefaultTableModel cartTableModel;
    private JLabel totalLabel;
    private double totalPrice = 0;
    private JTextField contactField, nameField, addressField, remarksField, dateChooser;

    private ArrayList<Product> allProducts = new ArrayList<>();

    public Dashboard() {
        setupDashboard();
    }

    // GUI for Dashboard
    private void setupDashboard() {
        frame = new JFrame("Dashboard");
        frame.setLayout(new BorderLayout());
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        loadAllProducts();

        JPanel headerAndCustomerPanel = new JPanel(new BorderLayout());
        setupHeaderPanel(headerAndCustomerPanel);
        setupCustomerPanel(headerAndCustomerPanel);
        frame.add(headerAndCustomerPanel, BorderLayout.NORTH);

        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BorderLayout());
        leftPanel.setPreferredSize(new Dimension(300, frame.getHeight()));

        categoryPanel = new JPanel(new GridLayout(0, 1, 5, 5));
        categoryPanel.setBackground(new Color(255,255,255));
        categoryPanel.setBorder(BorderFactory.createTitledBorder("Categories"));

        populateCategories();
        JScrollPane categoryScrollPane = new JScrollPane(categoryPanel);
        categoryScrollPane.setPreferredSize(new Dimension(250, 300));
        leftPanel.add(categoryScrollPane, BorderLayout.NORTH);

        productTable = getProductTable();
        productTable.setFillsViewportHeight(true);
        productTable.setFont(new Font("Arial", Font.PLAIN, 14));
        productTable.setRowHeight(25);
        productTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        productTable.getTableHeader().setBackground(new Color(255,165,0));
        productTable.getTableHeader().setForeground(Color.BLACK);
        JScrollPane productScrollPane = new JScrollPane(productTable);
        productScrollPane.setBorder(BorderFactory.createTitledBorder("Products"));
        productScrollPane.setBackground(new Color(255,255,255));
        productScrollPane.setPreferredSize(new Dimension(250, 200));
        leftPanel.add(productScrollPane, BorderLayout.CENTER);

        frame.add(leftPanel, BorderLayout.WEST);

        cartTable = getCartTable();
        cartTable.setFillsViewportHeight(true);
        cartTable.setFont(new Font("Arial", Font.PLAIN, 14));
        cartTable.setRowHeight(25);
        cartTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        cartTable.getTableHeader().setBackground(new Color(255,165,0));
        cartTable.getTableHeader().setForeground(Color.BLACK);

        JScrollPane cartScrollPane = new JScrollPane(cartTable);
        cartScrollPane.setBorder(BorderFactory.createTitledBorder("Cart"));
        cartScrollPane.setBackground(new Color(255,255,255));
        frame.add(cartScrollPane, BorderLayout.CENTER);

        bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomPanel.setBackground(new Color(255,255,255));
        setupBottomPanel();
        frame.add(bottomPanel, BorderLayout.SOUTH);

        frame.setVisible(true);
    }

    // Header Panel
    private void setupHeaderPanel(JPanel parentPanel) {
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        headerPanel.setBackground(new Color(54,69,79));
        JLabel titleLabel = new JLabel("Dashboard");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);
        parentPanel.add(headerPanel, BorderLayout.NORTH);
    }

    // Upper Customer Panel
    private void setupCustomerPanel(JPanel parentPanel) {
        customerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        customerPanel.setBackground(new Color(255, 255, 255));
        customerPanel.setBorder(BorderFactory.createTitledBorder("Customer Details"));

        Font labelFont = new Font("Arial", Font.BOLD, 14);

        JLabel contactLabel = new JLabel("Contact:");
        contactLabel.setFont(labelFont); // Set font size for the label
        customerPanel.add(contactLabel);
        contactField = new JTextField(15);
        customerPanel.add(contactField);

        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setFont(labelFont);
        customerPanel.add(nameLabel);
        nameField = new JTextField(15);
        customerPanel.add(nameField);

        JLabel addressLabel = new JLabel("Address:");
        addressLabel.setFont(labelFont);
        customerPanel.add(addressLabel);
        addressField = new JTextField(15);
        customerPanel.add(addressField);

        JLabel remarksLabel = new JLabel("Remarks:");
        remarksLabel.setFont(labelFont);
        customerPanel.add(remarksLabel);
        remarksField = new JTextField(15);
        customerPanel.add(remarksField);

        JLabel dateLabel = new JLabel("Date:");
        dateLabel.setFont(labelFont);
        customerPanel.add(dateLabel);
        JDateChooser dateChooser = new JDateChooser();
        dateChooser.setDateFormatString("yyyy-MM-dd");
        customerPanel.add(dateChooser);

        parentPanel.add(customerPanel, BorderLayout.CENTER);

        contactField.addActionListener(e -> checkCustomerData(contactField.getText())); // Phone No

        contactField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    nameField.requestFocus();
                }
            }
        });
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
                    remarksField.requestFocus();
                }
            }
        });
        remarksField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    dateChooser.requestFocus();
                }
            }
        });
    }


    // Load product for Category searching
    private void loadAllProducts() {
        final String URL = "jdbc:mysql://localhost:3306/marbel_factory";
        final String USER = "root";
        final String PASSWORD = "1234";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String query = "SELECT name, price, category FROM products";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {
                String name = rs.getString("name");
                double price = rs.getDouble("price");
                String category = rs.getString("category");
                allProducts.add(new Product(name, price, category));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    // Category searching Loop
    private void populateCategories() {
        allProducts.stream()
                .map(Product::getCategory)
                .distinct()
                .forEach(category -> {
                    JButton categoryButton = new JButton(category);
                    categoryButton.setBackground(new Color(130,148,164));
                    categoryButton.setForeground(Color.WHITE);
                    categoryButton.setFocusPainted(false);
                    categoryButton.setFont(new Font("Arial", Font.BOLD, 14));
                    categoryButton.addActionListener(e -> showProductsByCategory(category));
                    categoryPanel.add(categoryButton);
                });
    }



    private JTable getProductTable() {
        String[] columns = {"Product Name", "Price", "Category"};
        productTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table cells non-editable
            }
        };
        JTable table = new JTable(productTableModel);
        table.getColumnModel().getColumn(2).setMinWidth(0);
        table.getColumnModel().getColumn(2).setMaxWidth(0);
        table.getColumnModel().getColumn(2).setPreferredWidth(0);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                String productName = (String) table.getValueAt(row, 0);
                double productPrice = (double) table.getValueAt(row, 1);
                String category = (String) table.getValueAt(row, 2); // Get the category directly from the table

                JTextField quantityField = new JTextField(5);
                JTextField priceField = new JTextField(String.valueOf(productPrice), 5);
                JTextField MField = new JTextField(5);

                JPanel panel = new JPanel();
                panel.setBackground(new Color(255,255,255));
                panel.add(new JLabel("Product Name: " + productName));
                panel.add(new JLabel("Category: " + category));
                panel.add(new JLabel("Price:"));
                panel.add(priceField);
                panel.add(new JLabel("Quantity:"));
                panel.add(quantityField);
                panel.add(new JLabel("Measurement:"));
                panel.add(MField);

                int option = JOptionPane.showConfirmDialog(frame, panel, "Enter Quantity and Price", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

                if (option == JOptionPane.OK_OPTION) {
                    String quantityText = quantityField.getText();
                    String priceText = priceField.getText();
                    addToCart(productName, Double.parseDouble(priceText), Integer.parseInt(quantityText), MField.getText(), category);
                }
            }
        });

        return table;
    }


    // Main Cart
    private JTable getCartTable() {
        String[] columns = {"Product Name", "Category", "Quantity", "Measurement", "Price per Unit", "Total Price", "Remove"};
        cartTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6; // Only allow editing for the "Remove" column
            }
        };

        cartTable = new JTable(cartTableModel);

        // Set renderer and editor for the "Remove" column
        cartTable.getColumn("Remove").setCellRenderer(new ButtonRenderer());
        cartTable.getColumn("Remove").setCellEditor(new ButtonEditor(new JCheckBox()));

        JScrollPane cartScrollPane = new JScrollPane(cartTable);
        cartScrollPane.setPreferredSize(new Dimension(600, 400));
        frame.add(cartScrollPane, BorderLayout.CENTER);

        return cartTable; // Return the initialized table
    }


    private void showProductsByCategory(String category) {
        productTableModel.setRowCount(0); // Clear existing rows
        for (Product product : allProducts) {
            if (product.getCategory().equals(category)) {
                productTableModel.addRow(new Object[]{product.getName(), product.getPrice(), category});
            }
        }
    }

    private void addToCart(String productName, double price, int quantity, String M, String category) {
        double total = price * quantity;
        cartTableModel.addRow(new Object[]{productName,category, quantity, M, price, total, "Remove"});
        totalPrice += total;
        totalLabel.setText("Total: Rs " + totalPrice);
    }


    private void setupBottomPanel() {
        totalLabel = new JLabel("Total: Rs 0.00");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 16));
        totalLabel.setForeground(new Color(0,0,0));
        bottomPanel.add(totalLabel);

        JButton checkoutButton = new JButton("Checkout");
        checkoutButton.setBackground(new Color(39, 174, 96));
        checkoutButton.setForeground(Color.WHITE);
        checkoutButton.setFocusPainted(false);
        checkoutButton.setFont(new Font("Arial", Font.BOLD, 14));
        checkoutButton.addActionListener(e -> checkoutCart());
        bottomPanel.add(checkoutButton);
    }


    private void checkCustomerData(String contact) {
        final String URL = "jdbc:mysql://localhost:3306/marbel_factory";
        final String USER = "root";
        final String PASSWORD = "1234";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String query = "SELECT name, address FROM customers WHERE contact_number = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, contact);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                nameField.setText(rs.getString("name"));
                addressField.setText(rs.getString("address"));
            } else {
                nameField.setText("");
                addressField.setText("");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    private void saveCustomerToDatabase(String name, String contact, String address) {
        final String URL = "jdbc:mysql://localhost:3306/marbel_factory";
        final String USER = "root";
        final String PASSWORD = "1234";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String insertQuery = "INSERT INTO customers (name, contact_number, address) " +
                    "SELECT ?, ?, ? FROM DUAL WHERE NOT EXISTS (" +
                    "    SELECT 1 FROM customers WHERE contact_number = ?" +
                    ")";
            PreparedStatement pstmt = conn.prepareStatement(insertQuery);
            pstmt.setString(1, name);   // Name
            pstmt.setString(2, contact); // Contact
            pstmt.setString(3, address); // Address
            pstmt.setString(4, contact); // Bind contact for WHERE NOT EXISTS

            int rowsInserted = pstmt.executeUpdate();
            if (rowsInserted > 0) {
                System.out.println("New customer saved successfully.");
            } else {
                System.out.println("Customer already exists. No new entry added.");
            }
        } catch (SQLException ex) {
            ex.printStackTrace(); // Log the error
            JOptionPane.showMessageDialog(frame, "Error saving customer data: " + ex.getMessage());
        }
    }

    private void saveCartToDatabase(String customerName, String contact, String address, ArrayList<CartItem> cartItems, double totalPrice) {
        final String URL = "jdbc:mysql://localhost:3306/marbel_factory";
        final String USER = "root";
        final String PASSWORD = "1234";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            conn.setAutoCommit(false); // Start transaction

            // Step 1: Insert the invoice into the invoices table
            String insertInvoiceQuery = "INSERT INTO invoices (customer_name, contact, address, total_amount) VALUES (?, ?, ?, ?)";
            PreparedStatement invoiceStmt = conn.prepareStatement(insertInvoiceQuery, Statement.RETURN_GENERATED_KEYS);
            invoiceStmt.setString(1, customerName);
            invoiceStmt.setString(2, contact);
            invoiceStmt.setString(3, address);
            invoiceStmt.setDouble(4, totalPrice);
            invoiceStmt.executeUpdate();

            // Get the generated invoice_id
            ResultSet rs = invoiceStmt.getGeneratedKeys();
            int invoiceId = 0;
            if (rs.next()) {
                invoiceId = rs.getInt(1); // Retrieve the generated invoice ID
            }

            // Step 2: Insert the cart items into the invoice_items table
            String insertItemQuery = "INSERT INTO invoice_items (invoice_id, product_name, quantity, measurement, price_per_unit, total_price, status,category) VALUES (?, ?, ?, ?, ?, ?, ?,?)";
            PreparedStatement itemStmt = conn.prepareStatement(insertItemQuery);

            for (CartItem item : cartItems) {
                itemStmt.setInt(1, invoiceId);                // Invoice ID
                itemStmt.setString(2, item.getProductName()); // Product Name
                itemStmt.setInt(3, item.getQuantity());       // Quantity
                itemStmt.setString(4, item.getMeasurement()); // Measurement
                itemStmt.setDouble(5, item.getPricePerUnit());// Price Per Unit
                itemStmt.setDouble(6, item.getTotalPrice());  // Total Price
                itemStmt.setString(7, item.getStatus());      // Status (default: "Pending")
                itemStmt.setString(8, item.getCategory());
                itemStmt.addBatch();
            }

            // Execute the batch of item inserts
            itemStmt.executeBatch();
            conn.commit(); // Commit the transaction
            JOptionPane.showMessageDialog(frame, "Order placed successfully! Invoice ID: " + invoiceId);

        } catch (SQLException e) {
            e.printStackTrace();
            try {
                Connection conn = null;
                conn.rollback(); // Rollback the transaction if there's an error
            } catch (SQLException rollbackEx) {
                rollbackEx.printStackTrace();
            }
        }
    }

    private void checkoutCart() {
        // Validate customer details before proceeding
        String name = nameField.getText().trim();
        String contact = contactField.getText().trim();
        String address = addressField.getText().trim();

        if (name.isEmpty() || contact.isEmpty() || address.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Please fill in all customer details before checkout.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Confirm order
        int confirm = JOptionPane.showConfirmDialog(frame,
                "Confirm Order?\nTotal: Rs " + totalPrice,
                "Checkout Confirmation",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            ArrayList<CartItem> cartItems = new ArrayList<>();
            for (int i = 0; i < cartTableModel.getRowCount(); i++) {
                String productName = (String) cartTableModel.getValueAt(i, 0);
                String category = (String) cartTableModel.getValueAt(i,1);
                int quantity = (int) cartTableModel.getValueAt(i, 2);
                String measurement = (String) cartTableModel.getValueAt(i, 3);
                double pricePerUnit = (double) cartTableModel.getValueAt(i, 4);
                double total = (double) cartTableModel.getValueAt(i, 5);

                cartItems.add(new CartItem(productName, category,quantity, measurement, pricePerUnit, total));
            }

            // Save the customer to the database
            saveCustomerToDatabase(name, contact, address);

            // Save the cart to the invoices table
            saveCartToDatabase(name, contact, address, cartItems, totalPrice);

            // Clear the cart and reset total
            cartTableModel.setRowCount(0);
            totalPrice = 0;
            totalLabel.setText("Total: Rs 0.00");
            contactField.setText("");
            nameField.setText("");
            addressField.setText("");
            remarksField.setText("");
            dateChooser.setText("");


        } else {
            JOptionPane.showMessageDialog(frame, "Order not confirmed. Returning to cart.");
        }
    }

    class Product {
        private String name;
        private double price;
        private String category;

        public Product(String name, double price, String category) {
            this.name = name;
            this.price = price;
            this.category = category;
        }

        public String getName() {
            return name;
        }

        public double getPrice() {
            return price;
        }

        public String getCategory() {
            return category;
        }
    }



    private class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true); // Make the button render properly
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            setText("Remove"); // Set the button text for all rows
            if (isSelected) {
                setBackground(Color.RED);
            } else {
                setBackground(Color.LIGHT_GRAY);
            }
            return this;
        }
    }


    private class ButtonEditor extends DefaultCellEditor {
        private final JButton button;
        private int selectedRow;

        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton("Remove");
            button.addActionListener(e -> removeProductFromCart());
        }

        private void removeProductFromCart() {
            if (selectedRow >= 0 && selectedRow < cartTableModel.getRowCount()) {
                // Safely handle row removal
                double rowTotal = (double) cartTableModel.getValueAt(selectedRow, 5); // Get total price from row
                totalPrice -= rowTotal; // Subtract from total price
                totalLabel.setText("Total: Rs " + totalPrice); // Update total price label

                // Remove the row
                cartTableModel.removeRow(selectedRow);

                // Stop editing to avoid stale references
                fireEditingStopped();

                // Refresh the table
                cartTable.revalidate();
                cartTable.repaint();
            } else {
                // Handle invalid row access
                System.err.println("Attempted to remove an invalid row: " + selectedRow);
                fireEditingStopped(); // Always stop editing
            }
        }


        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            selectedRow = row; // Keep track of the row being edited
            return button;
        }
    }


    class CartItem {
        private String productName;
        private String category;
        private int quantity;
        private String measurement;
        private double pricePerUnit;
        private double totalPrice;
        private String status; // New field for status

        public CartItem(String productName,String category ,int quantity, String measurement, double pricePerUnit, double totalPrice) {
            this.productName = productName;
            this.category = category;
            this.quantity = quantity;
            this.measurement = measurement;
            this.pricePerUnit = pricePerUnit;
            this.totalPrice = totalPrice;
            this.status = "Pending"; // Default value when invoice is created
        }

        public String getProductName() {
            return productName;
        }
        public String getCategory() {
            return category;
        }

        public void setCategory(String category) {
            this.category = category;
        }

        public int getQuantity() {
            return quantity;
        }

        public String getMeasurement() {
            return measurement;
        }

        public double getPricePerUnit() {
            return pricePerUnit;
        }

        public double getTotalPrice() {
            return totalPrice;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }
    }
}


