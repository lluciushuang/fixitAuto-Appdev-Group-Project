package view;

import model.DatabaseConnection;
import view.components.DashboardView;
import view.components.RoundedPanel;
import com.formdev.flatlaf.themes.FlatMacLightLaf;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class MainFrame extends JFrame {

    private CardLayout cardLayout;
    private JPanel contentPanel;

    private DashboardView dashboardView;
    private CustomerView customerView;
    private VehicleView vehicleView;
    private TechnicianView technicianView;
    private PartView partView;
    private ServiceView serviceView;
    private WorkOrderView workOrderView;

    private static final Color SIDEBAR_COLOR = new Color(37, 43, 53);
    private static final Color CONTENT_BG_COLOR = new Color(242, 245, 249);
    private static final Color SELECTION_COLOR = new Color(80, 140, 255);

    public MainFrame() {

        setTitle("FixIt Auto - Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1400, 800);
        setLocationRelativeTo(null);
        FlatMacLightLaf.setup(); // Terapkan tema modern macOS Light

        // Main Panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(CONTENT_BG_COLOR);

        // --- Sidebar ---
        mainPanel.add(createSidebar(), BorderLayout.WEST);

        // --- Content Area ---
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setOpaque(false);
        contentPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // === PERUBAHAN 2: Inisialisasi field dan tambahkan ke panel ===
        // BENAR
        dashboardView = new DashboardView();
        customerView = new CustomerView();
        vehicleView = new VehicleView();
        technicianView = new TechnicianView();
        partView = new PartView();
        serviceView = new ServiceView();
        workOrderView = new WorkOrderView();
        vehicleView = new VehicleView();

        contentPanel.add(dashboardView, "DASHBOARD");
        contentPanel.add(customerView, "CUSTOMERS");
        contentPanel.add(vehicleView, "VEHICLES");
        contentPanel.add(technicianView, "TECHNICIANS");
        contentPanel.add(partView, "PARTS");
         contentPanel.add(serviceView, "SERVICES");
        contentPanel.add(workOrderView, "WORK_ORDERS");

        mainPanel.add(contentPanel, BorderLayout.CENTER);
        add(mainPanel);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                DatabaseConnection.close();
                super.windowClosing(e);
            }
        });
    }

    private JPanel createSidebar() {

        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(SIDEBAR_COLOR);
        sidebar.setPreferredSize(new Dimension(200, 0));
        sidebar.setBorder(new EmptyBorder(10, 0, 10, 0));

        JLabel logo = new JLabel("FixIt Auto", SwingConstants.CENTER);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        logo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        sidebar.add(logo);
        sidebar.add(Box.createRigidArea(new Dimension(0, 20)));

        // Menu Items
        addSidebarButton("Dashboard", "DASHBOARD", sidebar);
        addSidebarButton("Pelanggan", "CUSTOMERS", sidebar);
        addSidebarButton("Kendaraan", "VEHICLES", sidebar);
        addSidebarButton("Teknisi", "TECHNICIANS", sidebar);
        addSidebarButton("Layanan", "SERVICES", sidebar);
        addSidebarButton("Suku Cadang", "PARTS", sidebar);
        addSidebarButton("Work Orders", "WORK_ORDERS", sidebar);

        return sidebar;
    }

    private void addSidebarButton(String text, String cardName, JPanel panel) {

        JButton button = new JButton(text);
        button.setForeground(new Color(200, 200, 200));
        button.setBackground(SIDEBAR_COLOR);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBorder(new EmptyBorder(10, 10, 10, 10));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

        button.addActionListener(e -> {
            // Logika untuk beralih view ada di Controller
            // Di sini kita hanya men-trigger event
            firePropertyChange("viewChange", null, cardName);
        });

        panel.add(button);
    }

    // Metode ini dipanggil oleh Controller
    public void switchToView(String cardName) {
        cardLayout.show(contentPanel, cardName);
    }

    public CustomerView getCustomerView() {
        return this.customerView;
    }
    public VehicleView getVehicleView() { return this.vehicleView; }
    public TechnicianView getTechnicianView() { return this.technicianView; }
    public PartView getPartView() { return this.partView; }
    public ServiceView getServiceView() { return this.serviceView; }
    public WorkOrderView getWorkOrderView() { return this.workOrderView; }

    public DashboardView getDashboardView() {
        return this.dashboardView;
    }
}
