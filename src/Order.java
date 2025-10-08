import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Order {
    // Method to create a new invoice and add products
    public void createNewInvoice() {
        JFrame frame = new JFrame("Create New Invoice");
        frame.setSize(500, 400);
        frame.setLayout(new GridLayout(0, 2, 10, 10));

        JTextField customerNameField = new JTextField();
        JTextField addressField = new JTextField();
        JTextField contactField = new JTextField();
        JTextField productNameField = new JTextField();
        JTextField quantityField = new JTextField();
        JTextField categoryField = new JTextField();

        frame.add(new JLabel("Customer Name:"));
        frame.add(customerNameField);
        frame.add(new JLabel("Address:"));
        frame.add(addressField);
        frame.add(new JLabel("Contact:"));
        frame.add(contactField);
        frame.add(new JLabel("Product Name:"));
        frame.add(productNameField);
        frame.add(new JLabel("Quantity:"));
        frame.add(quantityField);
        frame.add(new JLabel("Category:"));
        frame.add(categoryField);

        JButton saveButton = new JButton("Save Invoice");
        frame.add(new JLabel());
        frame.add(saveButton);

        saveButton.addActionListener(e -> {
            try {
                String customerName = customerNameField.getText();
                String address = addressField.getText();
                String contact = contactField.getText();
                String productName = productNameField.getText();
                int quantity = Integer.parseInt(quantityField.getText());
                String category = categoryField.getText();

                // Insert invoice
                String invoiceQuery = "INSERT INTO invoices (customer_name, address, contact) VALUES (?, ?, ?);";
                PreparedStatement invoiceStmt = conn.prepareStatement(invoiceQuery, Statement.RETURN_GENERATED_KEYS);
                invoiceStmt.setString(1, customerName);
                invoiceStmt.setString(2, address);
                invoiceStmt.setString(3, contact);
                invoiceStmt.executeUpdate();
                ResultSet rs = invoiceStmt.getGeneratedKeys();
                int invoiceId = -1;
                if (rs.next()) {
                    invoiceId = rs.getInt(1);
                }

                // Insert invoice item
                String itemQuery = "INSERT INTO invoice_items (invoice_id, product_name, quantity, delivered_quantity, category, status) VALUES (?, ?, ?, 0, ?, 'Pending');";
                PreparedStatement itemStmt = conn.prepareStatement(itemQuery);
                itemStmt.setInt(1, invoiceId);
                itemStmt.setString(2, productName);
                itemStmt.setInt(3, quantity);
                itemStmt.setString(4, category);
                itemStmt.executeUpdate();

                JOptionPane.showMessageDialog(frame, "Invoice created and product added!");
                frame.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Error: " + ex.getMessage());
            }
        });

        frame.setVisible(true);
    }
    private Connection conn;
    public Order() {
        final String URL = "jdbc:mysql://localhost:3306/marbel_factory";
        final String USER = "root";
        final String PASSWORD = "1234";
        try {
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Database connection failed!");
        }
    }
    public List<Object[]> getPendingInvoices() throws SQLException {
        String query = """
            SELECT DISTINCT i.invoice_id, i.customer_name, i.address, i.contact
            FROM invoices i
            JOIN invoice_items ii ON i.invoice_id = ii.invoice_id
            WHERE ii.status = 'Pending';
        """;

        PreparedStatement stmt = conn.prepareStatement(query);
        ResultSet rs = stmt.executeQuery();

        List<Object[]> pendingInvoices = new ArrayList<>();
        while (rs.next()) {
            pendingInvoices.add(new Object[]{
                    rs.getInt("invoice_id"),
                    rs.getString("customer_name"),
                    rs.getString("address"),
                    rs.getString("contact")
            });
        }
        return pendingInvoices;
    }


    public List<Object[]> getInvoiceItems(int invoiceId) throws SQLException {
        String query = """
        SELECT product_name, quantity, delivered_quantity, category
        FROM invoice_items
        WHERE invoice_id = ?;
    """;

        PreparedStatement stmt = conn.prepareStatement(query);
        stmt.setInt(1, invoiceId);
        ResultSet rs = stmt.executeQuery();

        List<Object[]> items = new ArrayList<>();
        while (rs.next()) {
            int quantity = rs.getInt("quantity");
            int deliveredQuantity = rs.getInt("delivered_quantity");
            String category = rs.getString("category");
            int remainingQuantity = quantity - deliveredQuantity;

            // Handle null category by assigning a fallback value
            if (category == null) {
                category = "N/A"; // Fallback value for null category
            }

            items.add(new Object[]{
                    rs.getString("product_name"),
                    quantity,
                    deliveredQuantity,
                    remainingQuantity,
                    category
            });
        }
        return items;
    }


    public void deliverProduct(int invoiceId, String productName, int deliverQuantity, Object[] customer) throws SQLException {
        conn.setAutoCommit(false); // Begin transaction
        try {
            String priceQuery = "SELECT price FROM products WHERE name = ?;";  // Assuming the 'products' table has a 'name' column
            PreparedStatement priceStmt = conn.prepareStatement(priceQuery);
            priceStmt.setString(1, productName);
            ResultSet priceResult = priceStmt.executeQuery();
            if (!priceResult.next()) {
                throw new SQLException("Price not found for product: " + productName);
            }
            double productPrice = priceResult.getDouble("price");
            double totalPrice = productPrice * deliverQuantity;
            String updateQuery = """
            UPDATE invoice_items
            SET delivered_quantity = delivered_quantity + ?,
                status = CASE
                            WHEN (delivered_quantity + ?) >= quantity THEN 'Delivered'
                            ELSE 'Pending'
                         END
            WHERE invoice_id = ? AND product_name = ?;  -- Ensure that product_name is specified from the invoice_items table
        """;

            PreparedStatement updateStmt = conn.prepareStatement(updateQuery);
            updateStmt.setInt(1, deliverQuantity);
            updateStmt.setInt(2, deliverQuantity);
            updateStmt.setInt(3, invoiceId);
            updateStmt.setString(4, productName);
            updateStmt.executeUpdate();
            String historyQuery = """
            INSERT INTO delivery_history
            (invoice_id, product_name, delivered_quantity, delivery_date, customer_name, customer_address, customer_contact, total_price)
            VALUES (?, ?, ?, CURRENT_DATE, ?, ?, ?, ?);  -- Ensure the product_name is clearly referenced here
        """;

            PreparedStatement historyStmt = conn.prepareStatement(historyQuery);
            historyStmt.setInt(1, invoiceId);
            historyStmt.setString(2, productName);
            historyStmt.setInt(3, deliverQuantity);
            historyStmt.setString(4, (String) customer[1]); // Customer name
            historyStmt.setString(5, (String) customer[2]); // Customer address
            historyStmt.setString(6, (String) customer[3]); // Customer contact
            historyStmt.setDouble(7, totalPrice);
            historyStmt.executeUpdate();

            conn.commit(); // Commit transaction
        } catch (SQLException ex) {
            conn.rollback(); // Rollback transaction on error
            throw ex;
        } finally {
            conn.setAutoCommit(true); // Reset auto-commit mode
        }
    }


    public void deleteProduct(int invoiceId, String productName) throws SQLException {
        String deleteQuery = "DELETE FROM invoice_items WHERE invoice_id = ? AND product_name = ?;";
        PreparedStatement stmt = conn.prepareStatement(deleteQuery);
        stmt.setInt(1, invoiceId);
        stmt.setString(2, productName);
        stmt.executeUpdate();
    }


    public void managePendingOrders() throws SQLException {
        JFrame frame = new JFrame("Manage Pending Orders");
        frame.setExtendedState(Frame.MAXIMIZED_BOTH);
        frame.setLayout(new BorderLayout());

        // Left panel for pending invoices
        JPanel pendingPanel = new JPanel();
        pendingPanel.setLayout(new BoxLayout(pendingPanel, BoxLayout.Y_AXIS));
        pendingPanel.setBackground(new Color(54,69,79));
        pendingPanel.setPreferredSize(new Dimension(250, frame.getHeight()));
        // Right panel for invoice details
        JPanel detailsPanel = new JPanel();
        detailsPanel.setLayout(new BorderLayout());

        // Add panels to frame
        frame.add(pendingPanel, BorderLayout.WEST);
        frame.add(detailsPanel, BorderLayout.CENTER);

        // Fetch pending invoices
        List<Object[]> pendingInvoices = getPendingInvoices();
        if (pendingInvoices.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "No pending invoices found!");
            return;
        }
        for (Object[] invoice : pendingInvoices) {
            int invoiceId = (int) invoice[0];
            JButton invoiceButton = new JButton("Invoice: " + invoiceId + " | " + invoice[1]);
            invoiceButton.setMaximumSize(new Dimension(250,40));
            invoiceButton.setFocusPainted(false);
            invoiceButton.setBorderPainted(false);
            invoiceButton.setBackground(new Color(74,89,99));
            invoiceButton.setForeground(Color.WHITE);
            Font f = new Font("Arial",Font.BOLD,14);
            invoiceButton.setFont(f);
            invoiceButton.setAlignmentX(Component.CENTER_ALIGNMENT);
            invoiceButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
            pendingPanel.add(Box.createVerticalStrut(10));
            pendingPanel.add(invoiceButton);

            // On clicking an invoice, display its products
            invoiceButton.addActionListener(e -> {
                try {
                    List<Object[]> items = getInvoiceItems(invoiceId);
                    displayInvoiceDetails(detailsPanel, items, invoice);
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(frame, "Error fetching invoice details: " + ex.getMessage());
                }
            });
        }

        frame.setVisible(true);
    }

    //GUI for Invoices
    private void displayInvoiceDetails(JPanel detailsPanel, List<Object[]> items, Object[] invoice) {
        detailsPanel.removeAll();
        detailsPanel.setLayout(new BorderLayout());

        JPanel productPanel = new JPanel();
        productPanel.setLayout(new GridLayout(0, 1, 10, 10));

        for (Object[] item : items) {
            JPanel row = new JPanel();
            row.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 10));

            String productNameValue = (String) item[0];
            int totalQuantityValue = (int) item[1];
            int deliveredQuantityValue = (int) item[2];
            int remainingQuantityValue = (int) item[3];
            String categoryValue = (String) item[4];

            JLabel productName = new JLabel(productNameValue);
            JLabel totalQuantity = new JLabel("Total: " + totalQuantityValue);
            JLabel deliveredQuantity = new JLabel("Delivered: " + deliveredQuantityValue);
            JLabel remainingQuantity = new JLabel("Remaining: " + remainingQuantityValue);
            JLabel category = new JLabel("Category: " + categoryValue);

            JTextField deliveryField = new JTextField(10);
            JButton deliverButton = new JButton("Deliver");
            deliverButton.setBackground(new Color(39, 174, 96));
            deliverButton.setForeground(Color.WHITE);
            deliverButton.setFont(new Font("Arial", Font.BOLD, 14));

            JButton deleteButton = new JButton("Delete");
            deleteButton.setBackground(new Color(255, 0, 0));
            deleteButton.setForeground(Color.WHITE);
            deleteButton.setFont(new Font("Arial", Font.BOLD, 14));

            productName.setFont(new Font("Arial", Font.BOLD, 16));
            totalQuantity.setFont(new Font("Arial", Font.PLAIN, 16));
            deliveredQuantity.setFont(new Font("Arial", Font.PLAIN, 16));
            remainingQuantity.setFont(new Font("Arial", Font.PLAIN, 16));
            category.setFont(new Font("Arial", Font.PLAIN, 16));

            row.add(productName);
            row.add(category);
            row.add(totalQuantity);
            row.add(deliveredQuantity);
            row.add(remainingQuantity);
            row.add(deliveryField);
            row.add(deliverButton);
            row.add(deleteButton);

            // Deliver button action
            deliverButton.addActionListener(e -> {
                try {
                    int deliverQuantity = Integer.parseInt(deliveryField.getText());
                    if (deliverQuantity > remainingQuantityValue) {
                        JOptionPane.showMessageDialog(null, "Delivery quantity exceeds remaining quantity!");
                    } else {
                        deliverProduct((int) invoice[0], productNameValue, deliverQuantity, invoice);
                        JOptionPane.showMessageDialog(null, "Product delivered successfully!");
                        refreshDetails(detailsPanel, invoice);
                    }
                } catch (NumberFormatException nfe) {
                    JOptionPane.showMessageDialog(null, "Invalid quantity!");
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(null, "Error delivering product: " + ex.getMessage());
                }
            });

            // Delete button action
            deleteButton.addActionListener(e -> {
                try {
                    deleteProduct((int) invoice[0], productNameValue);
                    JOptionPane.showMessageDialog(null, "Product deleted successfully!");
                    refreshDetails(detailsPanel, invoice);
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(null, "Error deleting product: " + ex.getMessage());
                }
            });

            productPanel.add(row);
        }

        JScrollPane scrollPane = new JScrollPane(productPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(255, 165, 0));
        headerPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 10));

        JLabel titleLabel = new JLabel("Invoice Details");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        headerPanel.add(titleLabel);

        detailsPanel.add(headerPanel, BorderLayout.NORTH);
        detailsPanel.add(scrollPane, BorderLayout.CENTER);
        detailsPanel.revalidate();
        detailsPanel.repaint();
    }


    private void refreshDetails(JPanel detailsPanel, Object[] invoice) throws SQLException {
        List<Object[]> updatedItems = getInvoiceItems((int) invoice[0]);
        displayInvoiceDetails(detailsPanel, updatedItems, invoice);
    }
}

