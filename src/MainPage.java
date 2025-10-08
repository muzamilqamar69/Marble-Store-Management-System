import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;


public class MainPage extends JFrame {
    private Connection dbConnection;
    public MainPage() {
        System.out.println("MainPage constructor started");
        try {
            dbConnection = DatabaseConnection.getConnection();
            System.out.println("Database connection in MainPage: " + (dbConnection != null));
            setTitle("Main Page");
            setExtendedState(JFrame.MAXIMIZED_BOTH);
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setLocationRelativeTo(null);
            setLayout(new BorderLayout());

            JPanel sidebarPanel = new JPanel();
            sidebarPanel.setLayout(new BoxLayout(sidebarPanel, BoxLayout.Y_AXIS));
            sidebarPanel.setBackground(new Color(112,128,144));
            sidebarPanel.setPreferredSize(new Dimension(250, getHeight()));


            // Side Buttons
            JButton mainDashboardButton = createSidebarButton("Main Dashboard");
            mainDashboardButton.addActionListener(e -> openMainDashboard());

            JButton addProductButton = createSidebarButton("Add Product");
            addProductButton.addActionListener(e -> addProduct());

            JButton editProductButton = createSidebarButton("Modify Product");
            editProductButton.addActionListener(e -> editProduct());

            JButton productsListButton = createSidebarButton("Products List");
            productsListButton.addActionListener(e -> showProductsList());

            JButton addCustomerButton = createSidebarButton("Add Customer");
            addCustomerButton.addActionListener(e -> addCustomer());

            JButton customerListButton = createSidebarButton("Customer List");
            customerListButton.addActionListener(e -> showCustomerList());

            JButton salesHistoryButton = createSidebarButton("Sales History");
            salesHistoryButton.addActionListener(e -> showSalesHistory());

            JButton ordersButton = createSidebarButton("Orders");
            ordersButton.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    try {
                        showOrders(dbConnection);
                    } catch (SQLException ex) {
                        throw new RuntimeException(ex);
                    }
                }
            });
            JButton invoiceButton = createSidebarButton("Invoices");
            invoiceButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    try {
                        if (dbConnection != null && !dbConnection.isClosed()) {
                            InvoiceViewer.viewInvoices(dbConnection);
                        } else {
                            JOptionPane.showMessageDialog(null, "Database connection failed.");
                        }
                    } catch (SQLException ex) {
                        JOptionPane.showMessageDialog(null, "Database connection failed: " + ex.getMessage());
                        ex.printStackTrace();
                    }
                }
            });


            JButton employeesButton = createSidebarButton("Employees");
            employeesButton.addActionListener(e -> showEmployees());

            JButton dailyExpensesButton = createSidebarButton("Daily Expenses");
            dailyExpensesButton.addActionListener(e ->  showDailyExpenses());

            JButton logoutButton = createSidebarButton("Logout");
            logoutButton.addActionListener(e -> {
                int confirm = JOptionPane.showConfirmDialog(MainPage.this, "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    dispose();
                    SwingUtilities.invokeLater(() -> Main.main(new String[]{})); // FIXED: static call
                    }
            });

            sidebarPanel.add(Box.createVerticalStrut(10));
            sidebarPanel.add(mainDashboardButton);
            sidebarPanel.add(Box.createVerticalStrut(10));
            sidebarPanel.add(addProductButton);
            sidebarPanel.add(Box.createVerticalStrut(10));
            sidebarPanel.add(editProductButton);
            sidebarPanel.add(Box.createVerticalStrut(10));
            sidebarPanel.add(productsListButton);
            sidebarPanel.add(Box.createVerticalStrut(10));
            sidebarPanel.add(addCustomerButton);
            sidebarPanel.add(Box.createVerticalStrut(10));
            sidebarPanel.add(customerListButton);
            sidebarPanel.add(Box.createVerticalStrut(10));
            sidebarPanel.add(salesHistoryButton);
            sidebarPanel.add(Box.createVerticalStrut(10));
            sidebarPanel.add(ordersButton);
            sidebarPanel.add(Box.createVerticalStrut(10));
            sidebarPanel.add(invoiceButton);
            sidebarPanel.add(Box.createVerticalStrut(10));
            sidebarPanel.add(employeesButton);
            sidebarPanel.add(Box.createVerticalStrut(10));
            sidebarPanel.add(dailyExpensesButton);
            sidebarPanel.add(Box.createVerticalStrut(10));
            sidebarPanel.add(logoutButton);


            JPanel contentPanel = new JPanel();
            contentPanel.setLayout(new BorderLayout());
            contentPanel.setBackground(new Color(245, 245, 245));

            JPanel northContainer = new JPanel();
            northContainer.setLayout(new BorderLayout());

            JPanel headerPanel = new JPanel(new BorderLayout());
            headerPanel.setBackground(new Color(54,69,79));
            headerPanel.setPreferredSize(new Dimension(getWidth(), 60));

            JPanel coloredLinePanel = new JPanel();
            coloredLinePanel.setPreferredSize(new Dimension(0, 10));
            coloredLinePanel.setBackground(new Color(255,165,0));
            northContainer.add(headerPanel, BorderLayout.CENTER);
            northContainer.add(coloredLinePanel, BorderLayout.SOUTH);

            JLabel headerLabel = new JLabel("  Decent Marble and Granite", SwingConstants.LEFT);
            headerLabel.setForeground(Color.WHITE);
            headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
            headerPanel.add(headerLabel, BorderLayout.CENTER);



            JPanel southContainer = new JPanel(new BorderLayout());
            southContainer.setBackground(new Color(54, 69, 79));
            southContainer.setPreferredSize(new Dimension(getWidth(), 70));

            // Orange line above the bottom panel
            JPanel coloredLineBottom = new JPanel();
            coloredLineBottom.setPreferredSize(new Dimension(0, 5)); // Height of orange line
            coloredLineBottom.setBackground(new Color(255, 165, 0));

            // Centered bottom label
            JLabel bottomLabel = new JLabel("COMSATS Univeristy near Pir Murad Vehari");
            bottomLabel.setHorizontalAlignment(SwingConstants.CENTER);
            bottomLabel.setForeground(Color.WHITE);
            bottomLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));

            southContainer.add(coloredLineBottom, BorderLayout.NORTH); // Orange line
            southContainer.add(bottomLabel, BorderLayout.CENTER);


            ImageIcon originalIcon = new ImageIcon("src/img.jpg");
            Image scaledImage = originalIcon.getImage().getScaledInstance(1400, 750, Image.SCALE_SMOOTH);
            ImageIcon scaledIcon = new ImageIcon(scaledImage);
            JLabel imageLabel = new JLabel(scaledIcon);
            imageLabel.setHorizontalAlignment(SwingConstants.CENTER); // Center the image horizontally
            imageLabel.setVerticalAlignment(SwingConstants.CENTER);   // Center the image vertically

            // Add the image label to the center of the BorderLayout
            contentPanel.add(imageLabel, BorderLayout.CENTER);

            contentPanel.add(northContainer, BorderLayout.NORTH);
            contentPanel.add(southContainer, BorderLayout.SOUTH);


            // Divider
            JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, sidebarPanel, contentPanel);
            splitPane.setDividerSize(0);
            splitPane.setEnabled(false);
            splitPane.setDividerLocation(200);
            add(splitPane, BorderLayout.CENTER);
            setVisible(true);
            System.out.println("MainPage setVisible called");
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error in MainPage: " + ex.getMessage());
        }
    }
    private JButton createSidebarButton(String label) {
        JButton button = new JButton(label);
        button.setMaximumSize(new Dimension(200, 40));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setBackground(new Color(130,148,164));
        button.setForeground(Color.WHITE);
        Font f = new Font("Arial",Font.BOLD,14);
        button.setFont(f);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }
    private void editProduct() {
        System.out.println("Edit Product button clicked");
        Product p2 = new Product();
        p2.DialogBox();
    }

    private void addProduct() {
        System.out.println("Add Product button clicked");
        Product p1 = new Product();
        p1.addProductGUI();
    }

    private void addCustomer() {
        System.out.println("Add Customer button clicked");
        Customer c1 = new Customer();
        c1.showCustomerAddGUI();
    }

    private void openMainDashboard() {
        System.out.println("Main Dashboard button clicked");
        Dashboard d1 = new Dashboard();
    }

    private void showCustomerList() {
        JTable customerTable = Customer.getCustomerTable(); // FIXED: static call
        JFrame frame = new JFrame("Customer List");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setLayout(new BorderLayout(10, 10));
        frame.setLocationRelativeTo(null);

        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(255,165,0));
        headerPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 10));

        JLabel titleLabel = new JLabel("Customer List");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        headerPanel.add(titleLabel);

        JPanel tablePanel = new JPanel(new BorderLayout());
        customerTable.setFont(new Font("Arial", Font.PLAIN, 14));
        customerTable.setRowHeight(25);
        customerTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        customerTable.getTableHeader().setBackground(new Color(54, 69, 79));
        customerTable.getTableHeader().setReorderingAllowed(false);
        customerTable.getTableHeader().setForeground(Color.white);
        JScrollPane tableScrollPane = new JScrollPane(customerTable);
        tablePanel.add(tableScrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(new Color(240, 240, 240));

        JButton exportButton = new JButton("Export as Excel");
        exportButton.setBackground(new Color(39, 174, 96)); // Green background
        exportButton.setForeground(Color.WHITE);            // White text
        exportButton.setFont(new Font("Arial", Font.BOLD, 14));
        exportButton.addActionListener(e -> {
            Customer.customerToExcel(customerTable); // FIXED: static call
            JOptionPane.showMessageDialog(frame, "Data successfully exported!", "Export Complete", JOptionPane.INFORMATION_MESSAGE);
        });

        buttonPanel.add(exportButton);

        frame.add(headerPanel, BorderLayout.NORTH);
        frame.add(tablePanel, BorderLayout.CENTER);
        frame.add(buttonPanel, BorderLayout.SOUTH);

        frame.setVisible(true);
    }



    private void showSalesHistory() {
        SalesHistory sh1= new SalesHistory();
        sh1.salesHistory();
    }


    private void showProductsList() {
        Product t1 = new Product();
        t1.displayProductTable();
    }


    private void showOrders(Connection connection) throws SQLException {
        System.out.println("Orders button clicked");
        SwingUtilities.invokeLater(() -> {
            try {
                new Order().managePendingOrders(); // FIXED: removed connection argument
            } catch (SQLException e) {
                e.printStackTrace();
            }
        });
    }


    private void showEmployees() {
        System.out.println("Employees button clicked");
        Employee e1 =new Employee();
        e1.showEmployees();
    }

    private void showDailyExpenses() {
        System.out.println("Daily Expenses button clicked");
    Expenses e1 = new Expenses();

    }
}
