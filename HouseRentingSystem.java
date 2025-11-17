import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.Date;
import java.util.List;

public class HouseRentingSystem extends JFrame {
    // max activity entries (not currently used)
    // private static final int MAX_ACTIVITIES = 100;
    
    // Data Access Objects
    private final HouseDAO houseDAO = new HouseDAO();
    private final TenantDAO tenantDAO = new TenantDAO();

    // Main UI Components
    private JPanel mainPanel;
    private CardLayout cardLayout;
    private JTextField searchField;
    private JLabel statusLabel;

    // Table Components
    private JTable houseTable;
    private JTable tenantTable;
    private DefaultTableModel houseModel;
    private DefaultTableModel tenantModel;

    // Dashboard Components
    private JPanel dashboardPanel;
    private JLabel totalHousesLabel;
    private JLabel availableHousesLabel;
    private JLabel totalTenantsLabel;
    private JLabel totalRevenueLabel;
    
    // Activity Tracking
    private DefaultListModel<String> activityModel = new DefaultListModel<>();
    private java.time.LocalDate lastRefreshDate;

    // Theme Colors
    private Color primaryColor = new Color(0, 0, 0);  // Black color
    private Color secondaryColor = new Color(220, 220, 220);  // Light gray for subtle effects

    public HouseRentingSystem() {
        super("House Renting System");
        initUI();
        setSize(1200, 800);  // Increased window size for better layout
        setMinimumSize(new Dimension(1000, 700));  // Set minimum size to prevent layout issues
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Set modern look and feel
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
        }
    }

    private void initUI() {
        // Setup main layout
        setLayout(new BorderLayout(10, 10));
        
        // Create top panel with gradient
        JPanel topPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, primaryColor, 0, getHeight(), secondaryColor);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                g2d.dispose();
            }
        };
        topPanel.setPreferredSize(new Dimension(1024, 60));
        topPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        
        // Create navigation panel with consistent spacing
        JPanel nav = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        nav.setOpaque(false);
        
        // Create navigation buttons with consistent spacing
        JButton housesBtn = createStyledButton("Houses", "🏠");
        JButton tenantsBtn = createStyledButton("Tenants", "👥");
        nav.add(housesBtn);
        nav.add(Box.createHorizontalStrut(5));  // Add spacing between buttons
        nav.add(tenantsBtn);
        
        // Create search panel with improved alignment
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 5));
        searchPanel.setOpaque(false);
        
        // Configure search field with consistent size and style
        searchField = new JTextField(20);
        searchField.setPreferredSize(new Dimension(250, 32));
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        
        JButton searchBtn = createStyledButton("Search", "🔍");
        searchPanel.add(searchField);
        searchPanel.add(Box.createHorizontalStrut(10));  // Add spacing
        searchPanel.add(searchBtn);
        
        // Add panels to top panel with proper alignment
        topPanel.add(nav, BorderLayout.WEST);
        topPanel.add(searchPanel, BorderLayout.EAST);
        
        // Create main panel with consistent spacing
        mainPanel = new JPanel(new CardLayout(15, 15));
        cardLayout = (CardLayout) mainPanel.getLayout();
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Create status bar
        statusLabel = new JLabel("Ready");
        statusLabel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, Color.GRAY),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        
        add(topPanel, BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);
        
        dashboardPanel = createDashboardPanel();
        mainPanel.add(dashboardPanel, "DASHBOARD");
        mainPanel.add(createHousesPanel(), "HOUSES");
        mainPanel.add(createTenantsPanel(), "TENANTS");
        
        // Create dashboard button
        JButton dashboardBtn = createStyledButton("Dashboard", "📊");
        nav.add(dashboardBtn, 0); // Add at the beginning
        
        dashboardBtn.addActionListener(e -> {
            cardLayout.show(mainPanel, "DASHBOARD");
            updateDashboardStats();
            updateStatus("Viewing Dashboard");
        });
        
        housesBtn.addActionListener(e -> {
            cardLayout.show(mainPanel, "HOUSES");
            updateStatus("Viewing Houses");
        });
        tenantsBtn.addActionListener(e -> {
            cardLayout.show(mainPanel, "TENANTS");
            updateStatus("Viewing Tenants");
        });
        
        // Show dashboard by default
        cardLayout.show(mainPanel, "DASHBOARD");
        updateDashboardStats();
        
        searchBtn.addActionListener(e -> performSearch());
        searchField.addActionListener(e -> performSearch());
        
        refreshTables();
    }

    private JPanel createHousesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Create table model with custom renderer
        houseModel = new DefaultTableModel(
            new Object[]{"ID", "Address", "Rent", "Beds", "Baths", "Area (sq ft)", "Available", "Owner", "Contact"}, 0
        ) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
            @Override public Class<?> getColumnClass(int col) {
                if (col == 2) return Double.class;
                if (col == 3 || col == 4 || col == 5) return Integer.class;
                if (col == 6) return Boolean.class;
                return String.class;
            }
        };

        houseTable = new JTable(houseModel);
        houseTable.setRowHeight(25);
        houseTable.getTableHeader().setBackground(Color.WHITE);
        houseTable.getTableHeader().setForeground(Color.BLACK);
        houseTable.setSelectionBackground(new Color(135, 206, 235, 100));
        houseTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        houseTable.setAutoCreateRowSorter(true);
        
        // Set column preferred widths
        int[] columnWidths = {50, 200, 80, 60, 60, 80, 80, 150, 120};
        for (int i = 0; i < columnWidths.length; i++) {
            houseTable.getColumnModel().getColumn(i).setPreferredWidth(columnWidths[i]);
        }

        // Create scroll pane with custom border
        JScrollPane scrollPane = new JScrollPane(houseTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        panel.add(scrollPane, BorderLayout.CENTER);

        // Create button panel with gradient
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(240, 240, 240), 0, getHeight(), Color.WHITE);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                g2d.dispose();
            }
        };
        btns.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JButton add = createActionButton("Add House", "➕");
        JButton view = createActionButton("View Details", "👁");
        JButton del = createActionButton("Delete", "🗑");
        
        btns.add(add);
        btns.add(view);
        btns.add(del);
        panel.add(btns, BorderLayout.SOUTH);

        add.addActionListener(this::onAddHouse);
        view.addActionListener(this::onViewHouse);
        del.addActionListener(this::onDeleteHouse);

        return panel;
    }

    private JPanel createTenantsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        tenantModel = new DefaultTableModel(
            new Object[]{"ID", "Name", "Email", "Phone", "House ID", "Lease Start", "Lease End"}, 0
        ) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
            @Override public Class<?> getColumnClass(int col) {
                if (col == 0 || col == 4) return Integer.class;
                if (col == 5 || col == 6) return Date.class;
                return String.class;
            }
        };

        tenantTable = new JTable(tenantModel);
        tenantTable.setRowHeight(25);
        tenantTable.getTableHeader().setBackground(Color.WHITE);
        tenantTable.getTableHeader().setForeground(Color.BLACK);
        tenantTable.setSelectionBackground(new Color(135, 206, 235, 100));
        tenantTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tenantTable.setAutoCreateRowSorter(true);

        // Set column preferred widths
        int[] columnWidths = {50, 150, 200, 120, 80, 100, 100};
        for (int i = 0; i < columnWidths.length; i++) {
            tenantTable.getColumnModel().getColumn(i).setPreferredWidth(columnWidths[i]);
        }

        JScrollPane scrollPane = new JScrollPane(tenantTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(240, 240, 240), 0, getHeight(), Color.WHITE);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                g2d.dispose();
            }
        };
        btns.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JButton add = createActionButton("Add Tenant", "➕");
        JButton view = createActionButton("View Details", "👁");
        JButton del = createActionButton("Delete", "🗑");

        btns.add(add);
        btns.add(view);
        btns.add(del);
        panel.add(btns, BorderLayout.SOUTH);

        add.addActionListener(this::onAddTenant);
        view.addActionListener(this::onViewTenant);
        del.addActionListener(this::onDeleteTenant);

        return panel;
    }

    private JButton createActionButton(String text, String icon) {
        JButton button = new JButton(icon + " " + text);
        button.setFont(button.getFont().deriveFont(12f));
        button.setBackground(Color.WHITE);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.BLACK, 1),
            BorderFactory.createEmptyBorder(8, 15, 8, 15)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(240, 240, 240));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(Color.WHITE);
            }
        });
        
        return button;
    }

    private void onAddHouse(ActionEvent ev) {
        JDialog dialog = new JDialog(this, "Add New House", true);
        dialog.setLayout(new BorderLayout(10, 10));
        
        // Create form panel
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Create form fields
        JTextField addressField = new JTextField(30);
        JTextField rentField = new JTextField(10);
        JSpinner bedsSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));
        JSpinner bathsSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 10, 0.5));
        JTextField areaField = new JTextField(10);
        JTextField ownerField = new JTextField(20);
        JTextField contactField = new JTextField(15);
        JCheckBox availableCheck = new JCheckBox("Available", true);
        
        // Add components to form
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 1;
        form.add(new JLabel("Address:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3;
        form.add(addressField, gbc);
        
        gbc.gridy++; gbc.gridx = 0; gbc.gridwidth = 1;
        form.add(new JLabel("Rent Amount:"), gbc);
        gbc.gridx = 1;
        form.add(rentField, gbc);
        
        gbc.gridy++; gbc.gridx = 0;
        form.add(new JLabel("Bedrooms:"), gbc);
        gbc.gridx = 1;
        form.add(bedsSpinner, gbc);
        gbc.gridx = 2;
        form.add(new JLabel("Bathrooms:"), gbc);
        gbc.gridx = 3;
        form.add(bathsSpinner, gbc);
        
        gbc.gridy++; gbc.gridx = 0;
        form.add(new JLabel("Area (sq ft):"), gbc);
        gbc.gridx = 1;
        form.add(areaField, gbc);
        gbc.gridx = 2;
        form.add(availableCheck, gbc);
        
        gbc.gridy++; gbc.gridx = 0;
        form.add(new JLabel("Owner Name:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3;
        form.add(ownerField, gbc);
        
        gbc.gridy++; gbc.gridx = 0; gbc.gridwidth = 1;
        form.add(new JLabel("Contact:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3;
        form.add(contactField, gbc);
        
        // Create buttons panel
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveBtn = createActionButton("Save", "💾");
        JButton cancelBtn = createActionButton("Cancel", "❌");
        buttons.add(saveBtn);
        buttons.add(cancelBtn);
        
        dialog.add(form, BorderLayout.CENTER);
        dialog.add(buttons, BorderLayout.SOUTH);
        
        // Add button actions
        saveBtn.addActionListener(e -> {
            try {
                House h = new House();
                h.setAddress(addressField.getText().trim());
                h.setRentAmount(Double.parseDouble(rentField.getText().trim()));
                h.setBedrooms((Integer)bedsSpinner.getValue());
                h.setBathrooms(((Double)bathsSpinner.getValue()).intValue());
                h.setAreaSqft(Integer.parseInt(areaField.getText().trim()));
                h.setAvailable(availableCheck.isSelected());
                h.setOwnerName(ownerField.getText().trim());
                h.setContactNumber(contactField.getText().trim());
                
                if (validateHouseInput(h)) {
                    if (houseDAO.addHouse(h)) {
                        refreshTables();
                        updateStatus("House added successfully");
                        dialog.dispose();
                    } else {
                        JOptionPane.showMessageDialog(dialog,
                            "Failed to add house to database.",
                            "Database Error",
                            JOptionPane.ERROR_MESSAGE);
                    }
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog,
                    "Please enter valid numbers for rent and area.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog,
                    "Error: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        });
        
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        // Show dialog
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
    
    private boolean validateHouseInput(House house) {
        StringBuilder errors = new StringBuilder();
        
        if (house.getAddress().isEmpty()) errors.append("Address is required\n");
        if (house.getRentAmount() <= 0) errors.append("Rent amount must be greater than 0\n");
        if (house.getAreaSqft() <= 0) errors.append("Area must be greater than 0\n");
        if (house.getOwnerName().isEmpty()) errors.append("Owner name is required\n");
        if (house.getContactNumber().isEmpty()) errors.append("Contact number is required\n");
        
        if (errors.length() > 0) {
            JOptionPane.showMessageDialog(this,
                "Please correct the following errors:\n" + errors.toString(),
                "Validation Error",
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        return true;
    }

    private void onViewHouse(ActionEvent ev) {
        int r = houseTable.getSelectedRow(); if (r<0) { JOptionPane.showMessageDialog(this, "Select a house first"); return; }
        StringBuilder sb = new StringBuilder(); for (int i=0;i<houseModel.getColumnCount();i++) sb.append(houseModel.getColumnName(i)).append(": ").append(houseModel.getValueAt(r,i)).append('\n');
        JOptionPane.showMessageDialog(this, sb.toString(), "House Details", JOptionPane.INFORMATION_MESSAGE);
    }

    private void onDeleteHouse(ActionEvent ev) {
        int r = houseTable.getSelectedRow(); if (r<0) { JOptionPane.showMessageDialog(this, "Select a house first"); return; }
        int id = Integer.parseInt(houseModel.getValueAt(r,0).toString());
        if (JOptionPane.showConfirmDialog(this, "Delete this house?","Confirm",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION) {
            try { if (houseDAO.deleteHouse(id)) { refreshTables(); JOptionPane.showMessageDialog(this, "Deleted"); } else JOptionPane.showMessageDialog(this, "Delete failed", "Error", JOptionPane.ERROR_MESSAGE); }
            catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); }
        }
    }

    private void onAddTenant(ActionEvent ev) {
        JDialog dialog = new JDialog(this, "Add New Tenant", true);
        dialog.setLayout(new BorderLayout(10, 10));
        
        // Create form panel
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Create form fields
        JTextField nameField = new JTextField(30);
        JTextField emailField = new JTextField(30);
        JTextField phoneField = new JTextField(15);
        
        // Create house selection combo box
        DefaultComboBoxModel<String> houseModel = new DefaultComboBoxModel<>();
        JComboBox<String> houseCombo = new JComboBox<>(houseModel);
        try {
            List<House> houses = houseDAO.getAllHouses();
            for (House h : houses) {
                if (h.isAvailable()) {
                    houseModel.addElement(h.getId() + " - " + h.getAddress());
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Error loading houses: " + ex.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
        }
        
        // Create date spinners
        SpinnerDateModel startModel = new SpinnerDateModel();
        SpinnerDateModel endModel = new SpinnerDateModel();
        JSpinner startSpinner = new JSpinner(startModel);
        JSpinner endSpinner = new JSpinner(endModel);
        JSpinner.DateEditor startEditor = new JSpinner.DateEditor(startSpinner, "yyyy-MM-dd");
        JSpinner.DateEditor endEditor = new JSpinner.DateEditor(endSpinner, "yyyy-MM-dd");
        startSpinner.setEditor(startEditor);
        endSpinner.setEditor(endEditor);
        
        // Add components to form
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 1;
        form.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3;
        form.add(nameField, gbc);
        
        gbc.gridy++; gbc.gridx = 0; gbc.gridwidth = 1;
        form.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3;
        form.add(emailField, gbc);
        
        gbc.gridy++; gbc.gridx = 0;
        form.add(new JLabel("Phone:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3;
        form.add(phoneField, gbc);
        
        gbc.gridy++; gbc.gridx = 0;
        form.add(new JLabel("House:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3;
        form.add(houseCombo, gbc);
        
        gbc.gridy++; gbc.gridx = 0; gbc.gridwidth = 1;
        form.add(new JLabel("Lease Start:"), gbc);
        gbc.gridx = 1;
        form.add(startSpinner, gbc);
        gbc.gridx = 2;
        form.add(new JLabel("Lease End:"), gbc);
        gbc.gridx = 3;
        form.add(endSpinner, gbc);
        
        // Create buttons panel
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveBtn = createActionButton("Save", "💾");
        JButton cancelBtn = createActionButton("Cancel", "❌");
        buttons.add(saveBtn);
        buttons.add(cancelBtn);
        
        dialog.add(form, BorderLayout.CENTER);
        dialog.add(buttons, BorderLayout.SOUTH);
        
        // Add button actions
        saveBtn.addActionListener(e -> {
            try {
                Tenant t = new Tenant();
                t.setName(nameField.getText().trim());
                t.setEmail(emailField.getText().trim());
                t.setPhone(phoneField.getText().trim());
                
                String houseSelection = (String)houseCombo.getSelectedItem();
                if (houseSelection != null) {
                    int houseId = Integer.parseInt(houseSelection.split(" - ")[0]);
                    t.setHouseId(houseId);
                }
                
                java.util.Date startDate = (java.util.Date)startSpinner.getValue();
                java.util.Date endDate = (java.util.Date)endSpinner.getValue();
                t.setLeaseStart(new Date(startDate.getTime()));
                t.setLeaseEnd(new Date(endDate.getTime()));
                
                if (validateTenantInput(t)) {
                    if (tenantDAO.addTenant(t)) {
                        refreshTables();
                        updateStatus("Tenant added successfully");
                        dialog.dispose();
                    } else {
                        JOptionPane.showMessageDialog(dialog,
                            "Failed to add tenant to database.",
                            "Database Error",
                            JOptionPane.ERROR_MESSAGE);
                    }
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog,
                    "Error: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        });
        
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        // Show dialog
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
    
    private boolean validateTenantInput(Tenant tenant) {
        StringBuilder errors = new StringBuilder();
        
        if (tenant.getName().isEmpty()) errors.append("Name is required\n");
        if (tenant.getEmail().isEmpty()) errors.append("Email is required\n");
        if (!tenant.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) errors.append("Invalid email format\n");
        if (tenant.getPhone().isEmpty()) errors.append("Phone number is required\n");
        if (tenant.getLeaseStart() == null) errors.append("Lease start date is required\n");
        if (tenant.getLeaseEnd() == null) errors.append("Lease end date is required\n");
        if (tenant.getLeaseStart() != null && tenant.getLeaseEnd() != null &&
            tenant.getLeaseEnd().before(tenant.getLeaseStart())) {
            errors.append("Lease end date must be after start date\n");
        }
        
        if (errors.length() > 0) {
            JOptionPane.showMessageDialog(this,
                "Please correct the following errors:\n" + errors.toString(),
                "Validation Error",
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        return true;
    }

    private void onViewTenant(ActionEvent ev) {
        int r = tenantTable.getSelectedRow(); if (r<0) { JOptionPane.showMessageDialog(this, "Select a tenant first"); return; }
        StringBuilder sb = new StringBuilder(); for (int i=0;i<tenantModel.getColumnCount();i++) sb.append(tenantModel.getColumnName(i)).append(": ").append(tenantModel.getValueAt(r,i)).append('\n');
        JOptionPane.showMessageDialog(this, sb.toString(), "Tenant Details", JOptionPane.INFORMATION_MESSAGE);
    }

    private void onDeleteTenant(ActionEvent ev) {
        int r = tenantTable.getSelectedRow();
        if (r < 0) {
            JOptionPane.showMessageDialog(this, "Select a tenant first");
            return;
        }

        String tenantName = tenantModel.getValueAt(r, 1).toString();
        int id = Integer.parseInt(tenantModel.getValueAt(r, 0).toString());

        if (JOptionPane.showConfirmDialog(this, "Delete this tenant?", "Confirm",
            JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try {
                if (tenantDAO.deleteTenant(id)) {
                    refreshTables();
                    logActivity("Tenant deleted: " + tenantName, "🗑️");
                    JOptionPane.showMessageDialog(this, "Deleted");
                } else {
                    JOptionPane.showMessageDialog(this, "Delete failed", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void refreshTables() {
        if (houseModel!=null) houseModel.setRowCount(0);
        try {
            List<House> houses = houseDAO.getAllHouses();
            for (House h : houses) {
                houseModel.addRow(new Object[]{ 
                    h.getId(), h.getAddress(), h.getRentAmount(), 
                    h.getBedrooms(), h.getBathrooms(), h.getAreaSqft(), 
                    h.isAvailable(), h.getOwnerName(), h.getContactNumber() 
                });
            }
        } catch (Exception ex) { 
            logActivity("Error loading houses: " + ex.getMessage(), "⚠️");
            JOptionPane.showMessageDialog(this, "Error loading houses: " + ex.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE); 
        }

        if (tenantModel!=null) tenantModel.setRowCount(0);
        try {
            List<Tenant> tenants = tenantDAO.getAllTenants();
            for (Tenant t : tenants) {
                tenantModel.addRow(new Object[]{ 
                    t.getId(), t.getName(), t.getEmail(), t.getPhone(), 
                    t.getHouseId(), t.getLeaseStart(), t.getLeaseEnd() 
                });
            }
        } catch (Exception ex) { 
            logActivity("Error loading tenants: " + ex.getMessage(), "⚠️");
            JOptionPane.showMessageDialog(this, "Error loading tenants: " + ex.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE); 
        }
        
        // Update dashboard statistics
        updateDashboardStats();
        
        // Log daily summary if it's the first refresh of the day
        java.time.LocalDate today = java.time.LocalDate.now();
        if (lastRefreshDate == null || !lastRefreshDate.equals(today)) {
            try {
                int totalHouses = houseDAO.getAllHouses().size();
                int availableHouses = (int) houseDAO.getAllHouses().stream().filter(House::isAvailable).count();
                int totalTenants = tenantDAO.getAllTenants().size();
                double totalRevenue = houseDAO.getAllHouses().stream()
                    .filter(h -> !h.isAvailable())
                    .mapToDouble(House::getRentAmount)
                    .sum();
                
                logActivity(String.format("Daily Summary: %d houses (%d available), %d tenants, ₹%.2f monthly revenue", 
                    totalHouses, availableHouses, totalTenants, totalRevenue), "📊");
            } catch (Exception ex) {
                // Ignore summary errors
            }
            lastRefreshDate = today;
        }
    }

    private JButton createStyledButton(String text, String icon) {
        JButton button = new JButton(icon + " " + text);
        button.setFont(button.getFont().deriveFont(Font.BOLD));
        button.setForeground(Color.BLACK);
        button.setBackground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(240, 240, 240));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(Color.WHITE);
            }
        });
        return button;
    }

    private void updateStatus(String message) {
        statusLabel.setText(message);
    }

    private void performSearch() {
        String query = searchField.getText().toLowerCase().trim();
        if (query.isEmpty()) {
            refreshTables();
            return;
        }

        // Clear current tables
        houseModel.setRowCount(0);
        tenantModel.setRowCount(0);

        try {
            // Search houses
            List<House> houses = houseDAO.getAllHouses();
            for (House h : houses) {
                if (matchesHouseSearch(h, query)) {
                    houseModel.addRow(new Object[]{
                        h.getId(), h.getAddress(), h.getRentAmount(),
                        h.getBedrooms(), h.getBathrooms(), h.getAreaSqft(),
                        h.isAvailable() ? "Yes" : "No", h.getOwnerName(),
                        h.getContactNumber()
                    });
                }
            }

            // Search tenants
            List<Tenant> tenants = tenantDAO.getAllTenants();
            for (Tenant t : tenants) {
                if (matchesTenantSearch(t, query)) {
                    tenantModel.addRow(new Object[]{
                        t.getId(), t.getName(), t.getEmail(), t.getPhone(),
                        t.getHouseId(), t.getLeaseStart(), t.getLeaseEnd()
                    });
                }
            }

            updateStatus("Search completed. Found " + houseModel.getRowCount() + " houses and " + tenantModel.getRowCount() + " tenants");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error performing search: " + ex.getMessage(),
                "Search Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean matchesHouseSearch(House house, String query) {
        return String.valueOf(house.getId()).contains(query) ||
               house.getAddress().toLowerCase().contains(query) ||
               house.getOwnerName().toLowerCase().contains(query) ||
               house.getContactNumber().contains(query);
    }

    private boolean matchesTenantSearch(Tenant tenant, String query) {
        return String.valueOf(tenant.getId()).contains(query) ||
               tenant.getName().toLowerCase().contains(query) ||
               tenant.getEmail().toLowerCase().contains(query) ||
               tenant.getPhone().contains(query);
    }

    // Initialize activityModel
    {
        activityModel = new DefaultListModel<>();
        activityModel.addElement("• System started - Welcome to House Renting System 📋");
        activityModel.addElement("• Ready to manage properties 🏘️");
    }
    
    private void logActivity(String message, String icon) {
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        String timestamp = now.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"));
        activityModel.add(0, String.format("%s %s - %s", icon, timestamp, message));
        
        // Keep only last 100 activities
        while (activityModel.size() > 100) {
            activityModel.remove(activityModel.size() - 1);
        }
    }

    private JPanel createDashboardPanel() {
        // Simplified dashboard: only show stat cards in a centered grid
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(248, 249, 250));
        panel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        JPanel statsPanel = new JPanel(new GridLayout(2, 2, 30, 30));
        statsPanel.setBackground(new Color(248, 249, 250));

        // Set a reasonable preferred size
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int preferredWidth = Math.min(1000, (int)(screenSize.width * 0.8));
        statsPanel.setPreferredSize(new Dimension(preferredWidth, (int)(preferredWidth * 0.4)));

        // Create stat cards
        totalHousesLabel = createStatCard("Total Houses", "0", "🏠");
        availableHousesLabel = createStatCard("Available Houses", "0", "🔑");
        totalTenantsLabel = createStatCard("Total Tenants", "0", "👥");
        totalRevenueLabel = createStatCard("Total Revenue", "₹0", "💰");

        statsPanel.add(totalHousesLabel);
        statsPanel.add(availableHousesLabel);
        statsPanel.add(totalTenantsLabel);
        statsPanel.add(totalRevenueLabel);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(statsPanel, gbc);

        return panel;
    }
    
    private JLabel createStatCard(String title, String value, String icon) {
        JLabel card = new JLabel("<html><div style='text-align: center; width: 100%;'>" +
            "<div style='font-size: 20px; color: #555; margin-bottom: 15px;'>" + icon + " " + title + "</div>" +
            "<div style='font-size: 36px; font-weight: bold; color: #2c3e50; margin: 12px 0;'>" + value + "</div>" +
            "</div></html>");
        card.setHorizontalAlignment(SwingConstants.CENTER);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
            BorderFactory.createEmptyBorder(25, 30, 25, 30)
        ));
        card.setBackground(Color.WHITE);
        card.setOpaque(true);
        
        // Add hover effect
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                    BorderFactory.createEmptyBorder(25, 30, 25, 30)
                ));
            }
            
            public void mouseExited(java.awt.event.MouseEvent evt) {
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
                    BorderFactory.createEmptyBorder(25, 30, 25, 30)
                ));
            }
        });
        
        return card;
    }
    
    private void updateDashboardStats() {
        try {
            // Update house statistics
            List<House> houses = houseDAO.getAllHouses();
            int totalHouses = houses.size();
            int availableHouses = (int) houses.stream().filter(House::isAvailable).count();
            totalHousesLabel.setText(createStatHtml("Total Houses", String.valueOf(totalHouses), "🏠"));
            availableHousesLabel.setText(createStatHtml("Available Houses", String.valueOf(availableHouses), "🔑"));
            
            // Update tenant statistics
            List<Tenant> tenants = tenantDAO.getAllTenants();
            totalTenantsLabel.setText(createStatHtml("Total Tenants", String.valueOf(tenants.size()), "👥"));
            
            // Calculate total revenue (monthly rent for all rented houses)
            double totalRevenue = houses.stream()
                .filter(h -> !h.isAvailable())
                .mapToDouble(House::getRentAmount)
                .sum();
            totalRevenueLabel.setText(createStatHtml("Monthly Revenue", String.format("₹%.2f", totalRevenue), "💰"));
            
            updateStatus("Dashboard updated successfully");
        } catch (Exception ex) {
            updateStatus("Error updating dashboard: " + ex.getMessage());
        }
    }
    
    private String createStatHtml(String title, String value, String icon) {
        return "<html><div style='text-align: center;'>" +
            "<h2 style='font-size: 24px; margin: 0;'>" + icon + " " + title + "</h2>" +
            "<p style='font-size: 36px; margin: 10px 0;'>" + value + "</p>" +
            "</div></html>";
    }

    // (Activity list renderer removed — not used)

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new HouseRentingSystem().setVisible(true);
        });
    }
}