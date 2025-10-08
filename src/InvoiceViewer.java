import net.sourceforge.jdatepicker.impl.JDatePanelImpl;
import net.sourceforge.jdatepicker.impl.JDatePickerImpl;
import net.sourceforge.jdatepicker.impl.UtilDateModel;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;
import java.util.Properties;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import javax.swing.JFormattedTextField.AbstractFormatter;
import com.toedter.calendar.JDateChooser;


public class InvoiceViewer {
     JDateChooser fromDateChooser, toDateChooser;

    // Database connection details
    final static String URL = "jdbc:mysql://localhost:3306/marbel_factory";
    final static String USER = "root";
    final static String PASSWORD = "1234";

//    public static void main(String[] args) {
//        try {
//            // Establish database connection
//            Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
//            System.out.println("Database connection successful!");
//
//            // Launch the Invoice Viewer
//            viewInvoices(connection);
//
//        } catch (SQLException ex) {
//            JOptionPane.showMessageDialog(null, "Database connection failed: " + ex.getMessage());
//            ex.printStackTrace();
//        }
//    }

    public static void viewInvoices(Connection connection) {
        // Main frame
        JFrame Frame = new JFrame("Invoice Viewer");
        Frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        Frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        Frame.setLayout(new BorderLayout());

        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(255,165,0));
        headerPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JLabel titleLabel = new JLabel("Invoices");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial",Font.BOLD,26));
        headerPanel.add(titleLabel);


        Frame.add(headerPanel, BorderLayout.NORTH);
        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 30));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Details"));
        inputPanel.setBackground(new Color(245, 245, 245));
        JLabel fromLabel = new JLabel("From:");
        JDateChooser fromDateChooser = new JDateChooser();
        fromDateChooser.setPreferredSize(new Dimension(150, 25));

        JLabel toLabel = new JLabel("To:");
        JDateChooser toDateChooser = new JDateChooser();
        toDateChooser.setPreferredSize(new Dimension(150, 25));

        JButton okButton = new JButton("Fetch Invoices");
        okButton.setBackground(new Color(39, 174, 96));
        okButton.setForeground(Color.WHITE);
        okButton.setFont(new Font("Arial", Font.BOLD, 14));

        inputPanel.add(fromLabel);
        inputPanel.add(fromDateChooser);
        inputPanel.add(toLabel);
        inputPanel.add(toDateChooser);
        inputPanel.add(okButton);

        Frame.add(inputPanel, BorderLayout.CENTER);


        // Table for invoices
        JTable invoiceTable = new JTable() {
            public boolean isCellEditable(int row, int column) {
                return false; // Make JTable non-editable
            }
        };
        DefaultTableModel tableModel = new DefaultTableModel(new String[]{"Invoice ID", "Customer Name", "Total Amount"}, 0);
        invoiceTable.setModel(tableModel);
        invoiceTable.setFillsViewportHeight(true);
        invoiceTable.setFont(new Font("Arial", Font.PLAIN, 14));
        invoiceTable.setRowHeight(25);
        invoiceTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 16));
        invoiceTable.getTableHeader().setBackground(new Color(54,69,79));
        invoiceTable.getTableHeader().setForeground(Color.WHITE);
        JScrollPane scrollPane = new JScrollPane(invoiceTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Fetched Invoices"));

        // Add the table to the frame
        Frame.add(scrollPane, BorderLayout.SOUTH);

        // Panel for Date Selection

        // Fetch and display invoices when OK is clicked
        okButton.addActionListener(e -> {
            java.util.Date fromDate = fromDateChooser.getDate();
            java.util.Date toDate = toDateChooser.getDate();

            if (fromDate != null && toDate != null) {
                tableModel.setRowCount(0); // Clear table
                loadInvoices(connection, tableModel, fromDate, toDate);
            } else {
                JOptionPane.showMessageDialog(null, "Please select both FROM and TO dates.");
            }
        });

        // Add a click listener to show details
        invoiceTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent evt) {
                if (evt.getClickCount() == 1) {
                    int selectedRow = invoiceTable.getSelectedRow();
                    if (selectedRow >= 0) {
                        int invoiceId = (int) tableModel.getValueAt(selectedRow, 0);
                        showInvoiceDetails(connection, invoiceId);
                    }
                }
            }
        });

        Frame.setVisible(true);
    }

    private static void loadInvoices(Connection connection, DefaultTableModel tableModel, java.util.Date fromDate, java.util.Date toDate) {
        try {
            // SQL Query to fetch invoices between FROM and TO dates
            String query = "SELECT invoice_id, customer_name, total_amount FROM invoices WHERE DATE(invoice_date) BETWEEN ? AND ?";
            PreparedStatement stmt = connection.prepareStatement(query);

            // Convert java.util.Date to java.sql.Date
            stmt.setDate(1, new java.sql.Date(fromDate.getTime()));
            stmt.setDate(2, new java.sql.Date(toDate.getTime()));

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getInt("invoice_id"),
                        rs.getString("customer_name"),
                        rs.getBigDecimal("total_amount")
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Error fetching invoices: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private static void showInvoiceDetails(Connection connection, int invoiceId) {

        JFrame detailsFrame = new JFrame("Invoice Details");
        detailsFrame.setSize(700, 600);
        detailsFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        detailsFrame.setLayout(new BorderLayout());



        // Header Panel
        JPanel companyPanel = new JPanel();
        companyPanel.setLayout(new GridLayout(2, 1));
        companyPanel.setBackground(new Color(41, 76, 125));

        JLabel companyName = new JLabel("Sadar Marbles and Granites");
        companyName.setFont(new Font("Serif", Font.BOLD, 20));
        companyName.setForeground(Color.WHITE);
        companyName.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel companyAddress = new JLabel("Chiniot Road, Near Mian Filling Station, Jhumra City");
        companyAddress.setFont(new Font("Arial", Font.PLAIN, 14));
        companyAddress.setForeground(Color.WHITE);
        companyAddress.setHorizontalAlignment(SwingConstants.CENTER);

        companyPanel.add(companyName);
        companyPanel.add(companyAddress);
        // Content Panel for Invoice Details
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBorder(new EmptyBorder(10, 20, 10, 20));

        JTextArea receiptArea = new JTextArea();
        receiptArea.setEditable(false);
        receiptArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        receiptArea.setMargin(new Insets(10, 10, 10, 10));
        receiptArea.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
        receiptArea.setBackground(new Color(255,255,255)); // Light gray background

        try {
            // Query for invoice data
            PreparedStatement stmt = connection.prepareStatement("SELECT * FROM invoices WHERE invoice_id = ?");
            stmt.setInt(1, invoiceId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                StringBuilder receipt = new StringBuilder();
                receipt.append("Invoice ID: ").append(rs.getInt("invoice_id")).append("\n");
                receipt.append("Customer Name: ").append(rs.getString("customer_name")).append("\n");
                receipt.append("Contact: ").append(rs.getString("contact")).append("\n");
                receipt.append("Address: ").append(rs.getString("address")).append("\n");
                receipt.append("Invoice Date: ").append(rs.getTimestamp("invoice_date")).append("\n\n");

                receipt.append("Items:\n");
                receipt.append(String.format("%-20s %-20s %-10s %-15s %-10s%n", "Product Name", "Category","Quantity", "Unit Price", "Total Price"));
                receipt.append("-------------------------------------------------------------------------------\n");

                PreparedStatement itemsStmt = connection.prepareStatement("SELECT * FROM invoice_items WHERE invoice_id = ?");
                itemsStmt.setInt(1, invoiceId);
                ResultSet itemsRs = itemsStmt.executeQuery();

                while (itemsRs.next()) {
                    receipt.append(String.format("%-20s %-20s %-10d %-15s %-10s%n",
                            itemsRs.getString("product_name"),
                            itemsRs.getString("category"),
                            itemsRs.getInt("quantity"),
                            itemsRs.getBigDecimal("price_per_unit"),
                            itemsRs.getBigDecimal("total_price")));
                }
                receipt.append("--------------------------------------------------------------------------------\n");
                receipt.append("Total Amount: ").append(rs.getBigDecimal("total_amount")).append("\n");
                receiptArea.setText(receipt.toString());
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Error fetching invoice details: " + ex.getMessage());
            ex.printStackTrace();
        }

        JScrollPane scrollPane = new JScrollPane(receiptArea);

        // Footer Panel
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBackground(new Color(41, 76, 125));
        footerPanel.setBorder(new EmptyBorder(10, 20, 10, 20));

        JLabel footerLabel = new JLabel("Thank you for your business!", SwingConstants.CENTER);
        footerLabel.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        footerLabel.setForeground(Color.WHITE);
        footerPanel.add(footerLabel, BorderLayout.CENTER);

        // Assemble Frame
        detailsFrame.add(companyPanel, BorderLayout.NORTH);
        detailsFrame.add(scrollPane, BorderLayout.CENTER);
        detailsFrame.add(footerPanel, BorderLayout.SOUTH);

        detailsFrame.setVisible(true);
    }
}



class DateLabelFormatter extends AbstractFormatter {
    private String datePattern = "yyyy-MM-dd";
    private SimpleDateFormat dateFormatter = new SimpleDateFormat(datePattern);

    @Override
    public Object stringToValue(String text) throws ParseException {
        return dateFormatter.parse(text);
    }

    @Override
    public String valueToString(Object value) {
        if (value != null) {
            Calendar cal = (Calendar) value;
            return dateFormatter.format(cal.getTime());
        }
        return "";
    }
}