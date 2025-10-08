import com.toedter.calendar.JDateChooser;
import jxl.Workbook;
import jxl.write.*;
import jxl.write.Label;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.Font;
import java.io.File;
import java.sql.*;


public class SalesHistory {

    private JFrame frame;
    private JTable table;
    private DefaultTableModel tableModel;
    private JDateChooser fromDateChooser, toDateChooser;
    private JLabel totalLabel;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SalesHistory().salesHistory());
    }

    public void salesHistory() {
        frame = new JFrame("Sales History Viewer");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setLocation(200,100);
        frame.setLayout(new BorderLayout(10, 10));

        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(54,69,79));
        headerPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 20));
        JLabel titleLabel = new JLabel("Sales History");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial",Font.BOLD,26));
        headerPanel.add(titleLabel);

        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 15, 30));
       inputPanel.setBorder(BorderFactory.createTitledBorder("Details"));
        inputPanel.setBackground(new Color(245, 245, 245));
        JLabel fromLabel = new JLabel("From:");
        fromDateChooser = new JDateChooser();
        fromDateChooser.setPreferredSize(new Dimension(150, 25));

        JLabel toLabel = new JLabel("To:");
        toDateChooser = new JDateChooser();
        toDateChooser.setPreferredSize(new Dimension(150, 25));

        JButton fetchButton = new JButton("Fetch Sales History");
        fetchButton.setBackground(new Color(255,165,0));
        fetchButton.setForeground(Color.WHITE);
        fetchButton.setFont(new Font("Arial", Font.BOLD, 14));
        fetchButton.addActionListener(e -> fetchSalesHistory());

        JButton exportButton = new JButton("Export as Excel");
        exportButton.setBackground(new Color(46, 204, 113));
        exportButton.setForeground(Color.WHITE);
        exportButton.setFont(new Font("Arial", Font.BOLD, 14));
        exportButton.addActionListener(e -> exportAsExcel());

        totalLabel = new JLabel("Total Sales: Rs 0.00");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 16));
        totalLabel.setForeground(new Color(75, 75, 75));

        inputPanel.add(fromLabel);
        inputPanel.add(fromDateChooser);
        inputPanel.add(toLabel);
        inputPanel.add(toDateChooser);
        inputPanel.add(fetchButton);
        inputPanel.add(exportButton);
        inputPanel.add(totalLabel);


        tableModel = new DefaultTableModel();
        tableModel.addColumn("Invoice ID");
        tableModel.addColumn("Product Name");
        tableModel.addColumn("Delivered Quantity");
        tableModel.addColumn("Delivery Date");
        tableModel.addColumn("Customer Name");
        tableModel.addColumn("Customer Address");
        tableModel.addColumn("Customer Contact");
        tableModel.addColumn("Total Price");

        table = new JTable(tableModel);
        JScrollPane tableScrollPane = new JScrollPane(table);
        tableScrollPane.setBorder(BorderFactory.createTitledBorder("Sales Data"));


        frame.add(headerPanel, BorderLayout.NORTH);
        frame.add(inputPanel, BorderLayout.CENTER);
        frame.add(tableScrollPane, BorderLayout.SOUTH);

        frame.setVisible(true);
    }

    // Function to fetch sales history
    private void fetchSalesHistory() {
        java.util.Date fromDateUtil = fromDateChooser.getDate();
        java.util.Date toDateUtil = toDateChooser.getDate();

        if (fromDateUtil == null || toDateUtil == null) {
            JOptionPane.showMessageDialog(frame, "Please select both 'From' and 'To' dates.");
            return;
        }

        java.sql.Date fromDate = new java.sql.Date(fromDateUtil.getTime());
        java.sql.Date toDate = new java.sql.Date(toDateUtil.getTime());

        String query = """
            SELECT invoice_id, product_name, delivered_quantity, delivery_date, customer_name, customer_address, customer_contact, total_price
            FROM delivery_history
            WHERE delivery_date BETWEEN ? AND ?
        """;

        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/marbel_factory", "root", "1234")) {
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setDate(1, fromDate);
            stmt.setDate(2, toDate);

            ResultSet rs = stmt.executeQuery();

            tableModel.setRowCount(0);
            double totalSales = 0.0;

            while (rs.next()) {
                int invoiceId = rs.getInt("invoice_id");
                String productName = rs.getString("product_name");
                int deliveredQuantity = rs.getInt("delivered_quantity");
                Date deliveryDate = rs.getDate("delivery_date");
                String customerName = rs.getString("customer_name");
                String customerAddress = rs.getString("customer_address");
                String customerContact = rs.getString("customer_contact");
                double totalPrice = rs.getDouble("total_price");

                tableModel.addRow(new Object[]{
                        invoiceId, productName, deliveredQuantity, deliveryDate, customerName, customerAddress, customerContact, totalPrice
                });

                totalSales += totalPrice;
            }

            totalLabel.setText("Total Sales: Rs " + totalSales);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(frame, "Error fetching sales history: " + e.getMessage());
        }
    }

    // Function to export the table data to Excel
    private void exportAsExcel() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save as Excel");
        int userSelection = fileChooser.showSaveDialog(frame);

        if (userSelection != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File fileToSave = fileChooser.getSelectedFile();
        if (!fileToSave.getName().endsWith(".xls")) {
            fileToSave = new File(fileToSave.getAbsolutePath() + ".xls");
        }

        try {
            WritableWorkbook workbook = Workbook.createWorkbook(fileToSave);
            WritableSheet sheet = workbook.createSheet("Sales History", 0);

            for (int i = 0; i < tableModel.getColumnCount(); i++) {
                sheet.addCell(new Label(i, 0, tableModel.getColumnName(i)));
            }

            double totalSales = 0.0;
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                for (int j = 0; j < tableModel.getColumnCount(); j++) {
                    Object value = tableModel.getValueAt(i, j);
                    if (value != null) {
                        sheet.addCell(new Label(j, i + 1, value.toString()));
                    } else {
                        sheet.addCell(new Label(j, i + 1, ""));
                    }
                }
                totalSales += (double) tableModel.getValueAt(i, 7);
            }

            sheet.addCell(new Label(6, tableModel.getRowCount() + 1, "Total Sales: Rs"));
            sheet.addCell(new Label(7, tableModel.getRowCount() + 1, String.valueOf(totalSales)));

            workbook.write();
            workbook.close();

            JOptionPane.showMessageDialog(frame, "Exported successfully to: " + fileToSave.getAbsolutePath());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(frame, "Error exporting to Excel: " + e.getMessage());
        }
    }
}
