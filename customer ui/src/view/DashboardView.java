package view;

import model.*;
import view.ActionPanelRenderer;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.util.List;

public class DashboardView extends JFrame {
    private CardLayout cardLayout = new CardLayout();
    private JPanel contentPanel = new JPanel(cardLayout);
    private JLabel welcomeLabel;

    private JPanel sidebarPanel;

    private JLabel statsKendaraan, statsTotalServis;
    private JTable historyTable;
    private DefaultTableModel historyTableModel;

    private JTextField profileNameField, profileEmailField, profilePhoneField, profileTypeField;
    private JButton profileEditButton, profileSaveButton, profileCancelButton;

    private JPanel vehicleCardsPanel;
    private JButton addVehicleButton;

    private JComboBox<Vehicle> bookingVehicleComboBox;
    private JComboBox<Service> bookingServiceCategoryComboBox, bookingServiceComboBox;
    private JComboBox<Part> bookingPartCategoryComboBox, bookingPartComboBox;
    private JButton bookingAddServiceButton, bookingAddPartButton, bookingSubmitButton, bookingClearButton;
    private JTable bookingItemsTable;
    private DefaultTableModel bookingItemsTableModel;
    private JLabel bookingTotalLabel;
    private JTextArea bookingComplaintTextArea;

    private JButton testReminderNotificationButton;
    private JButton testCompletionNotificationButton;

    public DashboardView(Customer customer) {
        initializeComponents();
        setupLayout();
        welcomeLabel.setText("Selamat Datang, " + customer.name);
        setTitle("FixIt Auto - Customer Dashboard");
        setSize(1366, 768);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    private void initializeComponents() {
        profileNameField = new JTextField(25);
        profileEmailField = new JTextField(25);
        profilePhoneField = new JTextField(25);
        profileTypeField = new JTextField(25);
        profileEditButton = new JButton("Edit Profil");
        profileSaveButton = new JButton("Simpan Perubahan");
        profileCancelButton = new JButton("Batal");

        String[] historyColumns = {"ID Servis", "No. Polisi", "Tanggal", "Status", "Aksi"};
        historyTableModel = new DefaultTableModel(historyColumns, 0){
            @Override public boolean isCellEditable(int row, int column) {
                return column == 4;
            }
        };
        historyTable = new JTable(historyTableModel);
        historyTable.setForeground(Color.BLACK);

        bookingVehicleComboBox = new JComboBox<>();
        bookingServiceCategoryComboBox = new JComboBox<>();
        bookingServiceComboBox = new JComboBox<>();
        bookingPartCategoryComboBox = new JComboBox<>();
        bookingPartComboBox = new JComboBox<>();
        bookingAddServiceButton = new JButton("Tambah Jasa");
        bookingAddPartButton = new JButton("Tambah Suku Cadang");
        bookingComplaintTextArea = new JTextArea(3, 20);
        String[] bookingColumns = {"Item", "Harga", "Jml", "Subtotal"};
        bookingItemsTableModel = new DefaultTableModel(bookingColumns, 0){
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        bookingItemsTable = new JTable(bookingItemsTableModel);
        bookingTotalLabel = new JLabel("Total Estimasi: Rp 0");
        bookingSubmitButton = new JButton("Buat Jadwal Booking");
        bookingClearButton = new JButton("Reset");

        testReminderNotificationButton = new JButton("Tes Notifikasi Servis 6 Bulan");
        testCompletionNotificationButton = new JButton("Tes Notifikasi Servis Selesai");
    }

    private void setupLayout() {
        this.sidebarPanel = createSidebarPanel();
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(createHeaderPanel(), BorderLayout.NORTH);
        mainPanel.add(this.sidebarPanel, BorderLayout.WEST);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        setupContentPanels();
        add(mainPanel);
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(41, 128, 185));
        header.setBorder(new EmptyBorder(15, 20, 15, 20));
        welcomeLabel = new JLabel(); // Initialized here
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        welcomeLabel.setForeground(Color.WHITE);
        TimestampClockPanel clockPanel = new TimestampClockPanel();
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightPanel.setOpaque(false);
        rightPanel.add(welcomeLabel);
        rightPanel.add(Box.createHorizontalStrut(20));
        rightPanel.add(clockPanel);
        header.add(rightPanel, BorderLayout.EAST);
        return header;
    }

    private JPanel createSidebarPanel() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(52, 73, 94));
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBorder(new EmptyBorder(20, 0, 20, 0));
        sidebar.add(createSidebarButton("🏠 Dashboard", "dashboard"));
        sidebar.add(createSidebarButton("🚗 Kendaraan Saya", "vehicles"));
        sidebar.add(createSidebarButton("📋 Riwayat Servis", "history"));
        sidebar.add(createSidebarButton("👤 Profil Saya", "profile"));
        sidebar.add(createSidebarButton("📅 Booking Servis", "booking"));
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(createSidebarButton("🚪 Logout", "logout"));
        return sidebar;
    }

    private JButton createSidebarButton(String text, String cardName) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setForeground(new Color(236, 240, 241));
        btn.setBackground(new Color(52, 73, 94));
        btn.setBorder(new EmptyBorder(15, 25, 15, 25));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setActionCommand(cardName);
        btn.setForeground(Color.BLACK);
        btn.addActionListener(e -> {
            if (!"logout".equals(cardName)) {
                cardLayout.show(contentPanel, cardName);
            }
        });
        return btn;
    }

    private void setupContentPanels() {
        contentPanel.add(createDashboardPanel(), "dashboard");
        contentPanel.add(createVehiclesPanel(), "vehicles");
        contentPanel.add(createHistoryPanel(), "history");
        contentPanel.add(createProfilePanel(), "profile");
        contentPanel.add(createBookingPanel(), "booking");
    }

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBorder(new EmptyBorder(20,20,20,20));
        panel.setBackground(new Color(236, 240, 241));

        JPanel statsGrid = new JPanel(new GridLayout(1, 2, 20, 0));
        statsGrid.setOpaque(false);
        statsKendaraan = new JLabel("0", SwingConstants.CENTER);
        statsTotalServis = new JLabel("0", SwingConstants.CENTER);
        statsGrid.add(createStatsCard("🚗", statsKendaraan, "Kendaraan Terdaftar", new Color(41, 128, 185)));
        statsGrid.add(createStatsCard("🔧", statsTotalServis, "Total Riwayat Servis", new Color(39, 174, 96)));

        JPanel shortcutPanel = new JPanel(new BorderLayout());
        shortcutPanel.setOpaque(false);
        JLabel shortcutTitle = new JLabel("Akses Cepat");
        shortcutTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        shortcutTitle.setBorder(new EmptyBorder(10,0,10,0));
        shortcutPanel.add(shortcutTitle, BorderLayout.NORTH);

        JPanel buttonGrid = new JPanel(new GridLayout(1, 3, 15, 15));
        buttonGrid.setOpaque(false);
        JButton bookingBtn = new JButton("<html><center>Booking<br>Servis</center></html>");
        JButton vehicleBtn = new JButton("<html><center>Kendaraan<br>Saya</center></html>");
        JButton historyBtn = new JButton("<html><center>Riwayat<br>Servis</center></html>");

        bookingBtn.addActionListener(e -> cardLayout.show(contentPanel, "booking"));
        vehicleBtn.addActionListener(e -> cardLayout.show(contentPanel, "vehicles"));
        historyBtn.addActionListener(e -> cardLayout.show(contentPanel, "history"));

        buttonGrid.add(bookingBtn);
        buttonGrid.add(historyBtn);
        buttonGrid.add(vehicleBtn);
        shortcutPanel.add(buttonGrid, BorderLayout.CENTER);

        JPanel testingPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        testingPanel.setOpaque(false);
        TitledBorder titledBorder = BorderFactory.createTitledBorder("Fitur Pengujian Notifikasi");
        titledBorder.setTitleFont(new Font("Segoe UI", Font.BOLD, 12));
        testingPanel.setBorder(titledBorder);
        testingPanel.add(testReminderNotificationButton);
        testingPanel.add(testCompletionNotificationButton);

        JPanel bottomContainer = new JPanel(new BorderLayout());
        bottomContainer.setOpaque(false);
        bottomContainer.add(shortcutPanel, BorderLayout.CENTER);
        bottomContainer.add(testingPanel, BorderLayout.SOUTH);

        panel.add(statsGrid, BorderLayout.NORTH);
        panel.add(bottomContainer, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createStatsCard(String icon, JLabel valueLabel, String text, Color color) {
        JPanel card = new JPanel(new BorderLayout(15, 0));
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(20,20,20,20));
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        iconLabel.setForeground(color);
        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        valueLabel.setForeground(new Color(52, 73, 94));
        JLabel textLabel = new JLabel(text);
        textLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        textLabel.setForeground(new Color(127, 140, 141));
        textPanel.add(valueLabel);
        textPanel.add(textLabel);
        card.add(iconLabel, BorderLayout.WEST);
        card.add(textPanel, BorderLayout.CENTER);
        return card;
    }

    private JPanel createVehiclesPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(new EmptyBorder(20,20,20,20));
        panel.setBackground(new Color(236, 240, 241));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        JLabel title = new JLabel("Kendaraan Saya");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        addVehicleButton = new JButton("   + Tambah Kendaraan   ");
        addVehicleButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        headerPanel.add(title, BorderLayout.WEST);
        headerPanel.add(addVehicleButton, BorderLayout.EAST);

        vehicleCardsPanel = new JPanel(new GridLayout(0, 3, 15, 15));
        vehicleCardsPanel.setBackground(new Color(236, 240, 241));

        JScrollPane scrollPane = new JScrollPane(vehicleCardsPanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(new Color(236, 240, 241));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBorder(new EmptyBorder(20,20,20,20));
        panel.setBackground(new Color(236, 240, 241));
        JLabel title = new JLabel("Riwayat Servis Kendaraan");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));


        styleTable(historyTable);

        panel.add(title, BorderLayout.NORTH);
        panel.add(new JScrollPane(historyTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createProfilePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBorder(new EmptyBorder(20,20,20,20));
        panel.setBackground(new Color(236, 240, 241));
        JLabel title = new JLabel("Profil Akun Saya");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        addField(formPanel, gbc, 0, "Nama:", profileNameField);
        addField(formPanel, gbc, 1, "Email:", profileEmailField);
        addField(formPanel, gbc, 2, "Telepon:", profilePhoneField);
        addField(formPanel, gbc, 3, "Tipe Pelanggan:", profileTypeField);

        profileNameField.setEditable(false);
        profileTypeField.setEditable(false);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.setOpaque(false);
        buttonPanel.add(profileEditButton);
        buttonPanel.add(profileSaveButton);
        buttonPanel.add(profileCancelButton);
        gbc.gridy = 4; gbc.gridx = 1; gbc.anchor = GridBagConstraints.LINE_START;
        formPanel.add(buttonPanel, gbc);

        setProfileFieldsEditable(false);

        panel.add(title, BorderLayout.NORTH);
        panel.add(formPanel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createBookingPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.setBackground(new Color(236, 240, 241));
        JLabel title = new JLabel("Booking Servis & Simulasi Biaya");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        panel.add(title, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5); gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; formPanel.add(new JLabel("1. Pilih Kendaraan:"), gbc);
        gbc.gridy++; formPanel.add(bookingVehicleComboBox, gbc);

        gbc.gridy++; gbc.insets.top = 15; formPanel.add(new JSeparator(), gbc);
        gbc.insets.top = 5;
        gbc.gridy++; gbc.gridwidth = 2; formPanel.add(new JLabel("2. Pilih Jasa (Opsional):"), gbc);
        gbc.gridy++; gbc.gridwidth = 1; formPanel.add(bookingServiceCategoryComboBox, gbc);
        gbc.gridx = 1; formPanel.add(bookingServiceComboBox, gbc);
        gbc.gridy++; gbc.gridx = 0; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.EAST;
        formPanel.add(bookingAddServiceButton, gbc);
        gbc.fill = GridBagConstraints.HORIZONTAL; gbc.anchor = GridBagConstraints.WEST;

        gbc.gridy++; gbc.insets.top = 15; gbc.gridx = 0; gbc.gridwidth = 2; formPanel.add(new JSeparator(), gbc);
        gbc.insets.top = 5;
        gbc.gridy++; gbc.gridwidth = 2; formPanel.add(new JLabel("3. Pilih Suku Cadang (Opsional):"), gbc);
        gbc.gridy++; gbc.gridwidth = 1; formPanel.add(bookingPartCategoryComboBox, gbc);
        gbc.gridx = 1; formPanel.add(bookingPartComboBox, gbc);
        gbc.gridy++; gbc.gridx = 0; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.EAST;
        formPanel.add(bookingAddPartButton, gbc);
        gbc.fill = GridBagConstraints.HORIZONTAL; gbc.anchor = GridBagConstraints.WEST;

        gbc.gridy++; gbc.insets.top = 15; gbc.gridwidth = 2; gbc.gridx = 0; formPanel.add(new JSeparator(), gbc);
        gbc.insets.top = 5;
        gbc.gridy++; gbc.gridwidth = 2; formPanel.add(new JLabel("4. Jelaskan Keluhan Utama Anda:"), gbc);
        gbc.gridy++; gbc.gridwidth = 2;
        JScrollPane complaintScrollPane = new JScrollPane(bookingComplaintTextArea);
        complaintScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        formPanel.add(complaintScrollPane, gbc);

        JPanel detailsPanel = new JPanel(new BorderLayout(10, 10));
        detailsPanel.setBorder(new EmptyBorder(0, 20, 0, 0));
        detailsPanel.setOpaque(false);

        styleTable(bookingItemsTable);
        detailsPanel.add(new JScrollPane(bookingItemsTable), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setOpaque(false);
        bookingTotalLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        JPanel buttonGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonGroup.setOpaque(false);
        buttonGroup.add(bookingClearButton);
        buttonGroup.add(bookingSubmitButton);

        bottomPanel.add(bookingTotalLabel, BorderLayout.WEST);
        bottomPanel.add(buttonGroup, BorderLayout.EAST);
        detailsPanel.add(bottomPanel, BorderLayout.SOUTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, formPanel, detailsPanel);
        splitPane.setDividerLocation(450);
        splitPane.setOpaque(false);
        panel.add(splitPane, BorderLayout.CENTER);

        return panel;
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int y, String label, JComponent component) {
        gbc.gridx = 0; gbc.gridy = y; gbc.weightx = 0.1; gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel(label) {{ setFont(new Font("Segoe UI", Font.BOLD, 14)); }}, gbc);
        gbc.gridx = 1; gbc.gridy = y; gbc.weightx = 0.9; gbc.fill = GridBagConstraints.HORIZONTAL;
        component.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(component, gbc);
    }

    private void styleTable(JTable table) {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(36);
        table.setFillsViewportHeight(true);
        table.setSelectionBackground(new Color(52, 152, 219));
        table.setSelectionForeground(Color.BLACK);

        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(header.getWidth(), 35));
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBackground(new Color(52, 73, 94));
        header.setForeground(Color.BLACK);
        ((DefaultTableCellRenderer) header.getDefaultRenderer()).setHorizontalAlignment(JLabel.LEFT);
    }

    public void updateDashboardData(int vehicleCount, int serviceCount) {
        if (vehicleCount != -1) {
            statsKendaraan.setText(String.valueOf(vehicleCount));
        }
        if (serviceCount != -1) {
            statsTotalServis.setText(String.valueOf(serviceCount));
        }
    }

    public void displayVehicles(List<Vehicle> vehicles) {
        vehicleCardsPanel.removeAll();
        for (Vehicle v : vehicles) {
            vehicleCardsPanel.add(new VehicleCardPanel(v));
        }
        vehicleCardsPanel.revalidate();
        vehicleCardsPanel.repaint();
    }

    public void displayHistory(List<WorkOrder> workOrders) {
        historyTableModel.setRowCount(0);
        for (WorkOrder wo : workOrders) {
            historyTableModel.addRow(new Object[]{
                    wo.id,
                    wo.vehiclePlateNumber,
                    wo.orderDate.substring(0,10),
                    wo.status,
                    wo
            });
        }
    }

    public void displayProfile(Customer customer) {
        profileNameField.setText(customer.name);
        profileEmailField.setText(customer.email);
        profilePhoneField.setText(customer.phone);
        profileTypeField.setText(customer.type);
    }

    public void setProfileFieldsEditable(boolean editable) {
        profileEmailField.setEditable(editable);
        profilePhoneField.setEditable(editable);
        profileEmailField.setBackground(editable ? Color.WHITE : new Color(240,240,240));
        profilePhoneField.setBackground(editable ? Color.WHITE : new Color(240,240,240));

        profileEditButton.setVisible(!editable);
        profileSaveButton.setVisible(editable);
        profileCancelButton.setVisible(editable);
    }

    public String getProfileEmail() { return profileEmailField.getText(); }
    public String getProfilePhone() { return profilePhoneField.getText(); }
    public JTable getHistoryTable() { return historyTable; }

    public void addSidebarButtonListener(ActionListener listener) {
        if (sidebarPanel != null) {
            for (Component comp : sidebarPanel.getComponents()) {
                if (comp instanceof JButton) {
                    ((JButton) comp).addActionListener(listener);
                }
            }
        }
    }
    public void addProfileEditListener(ActionListener listener) { profileEditButton.addActionListener(listener); }
    public void addProfileSaveListener(ActionListener listener) { profileSaveButton.addActionListener(listener); }
    public void addProfileCancelListener(ActionListener listener) { profileCancelButton.addActionListener(listener); }
    public void addAddVehicleListener(ActionListener listener) { addVehicleButton.addActionListener(listener); }

    public void addTestReminderNotificationListener(ActionListener listener) { testReminderNotificationButton.addActionListener(listener); }
    public void addTestCompletionNotificationListener(ActionListener listener) { testCompletionNotificationButton.addActionListener(listener); }

    public JComboBox<Vehicle> getBookingVehicleComboBox() { return bookingVehicleComboBox; }
    public JComboBox<Service> getBookingServiceCategoryComboBox() { return bookingServiceCategoryComboBox; }
    public JComboBox<Service> getBookingServiceComboBox() { return bookingServiceComboBox; }
    public JComboBox<Part> getBookingPartCategoryComboBox() { return bookingPartCategoryComboBox; }
    public JComboBox<Part> getBookingPartComboBox() { return bookingPartComboBox; }
    public JButton getBookingAddServiceButton() { return bookingAddServiceButton; }
    public JButton getBookingAddPartButton() { return bookingAddPartButton; }
    public JButton getBookingSubmitButton() { return bookingSubmitButton; }
    public JButton getBookingClearButton() { return bookingClearButton; }
    public DefaultTableModel getBookingItemsTableModel() { return bookingItemsTableModel; }
    public JLabel getBookingTotalLabel() { return bookingTotalLabel; }
    public String getBookingComplaint() { return bookingComplaintTextArea.getText(); }
    public void clearBookingForm() {
        bookingItemsTableModel.setRowCount(0);
        bookingTotalLabel.setText("Total Estimasi: Rp 0");
        bookingComplaintTextArea.setText("");
        if(bookingVehicleComboBox.getItemCount() > 0) bookingVehicleComboBox.setSelectedIndex(0);
        if(bookingServiceCategoryComboBox.getItemCount() > 0) bookingServiceCategoryComboBox.setSelectedIndex(0);
        if(bookingPartCategoryComboBox.getItemCount() > 0) bookingPartCategoryComboBox.setSelectedIndex(0);
    }
}
