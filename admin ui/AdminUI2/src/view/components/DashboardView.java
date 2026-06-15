package view.components;

import view.components.RoundedPanel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class DashboardView extends JPanel {

    private JLabel ongoingJobsValue;
    private JLabel newOrdersValue;
    private JLabel lowStockValue;
    private JLabel dailyRevenueValue;

    private DefaultTableModel ongoingJobsModel;
    private DefaultTableModel lowStockModel;

    private static Color COLOR_SECONDARY_TEXT = new Color(120, 120, 120);
    private static Color COLOR_PRIMARY_TEXT = new Color(37, 43, 53);
    private static Color COLOR_BLUE_ACCENT = new Color(52, 152, 219);
    private static Color COLOR_GREEN_ACCENT = new Color(39, 174, 96);
    private static Color COLOR_ORANGE_ACCENT = new Color(243, 156, 18);
    private static Color COLOR_RED_ACCENT = new Color(231, 76, 60);

    public DashboardView() {

        setLayout(new BorderLayout(10, 20));
        setOpaque(false);

        JPanel viewHeaderPanel = new JPanel(new BorderLayout());
        viewHeaderPanel.setOpaque(false);


        JLabel titleLabel = new JLabel("Dashboard Overview");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(COLOR_PRIMARY_TEXT);

        HeaderInfoPanel headerInfoPanel = new HeaderInfoPanel();
        viewHeaderPanel.add(titleLabel, BorderLayout.WEST);
        viewHeaderPanel.add(headerInfoPanel, BorderLayout.EAST);

        add(viewHeaderPanel, BorderLayout.NORTH);


        JPanel mainContentPanel = new JPanel(new BorderLayout(10, 15));
        mainContentPanel.setOpaque(false);


        mainContentPanel.add(createStatsPanel(), BorderLayout.NORTH);

        mainContentPanel.add(createDetailsPanel(), BorderLayout.CENTER);

        add(mainContentPanel, BorderLayout.CENTER);
    }

    private JPanel createStatsPanel() {
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 8, 10)); // 1 baris, 4 kolom, gap 15px
        statsPanel.setOpaque(false);

        ongoingJobsValue = new JLabel("0");
        newOrdersValue = new JLabel("0");
        lowStockValue = new JLabel("0");
        dailyRevenueValue = new JLabel("Rp 0");

        statsPanel.add(createStatCard("🛠️", ongoingJobsValue, "Pekerjaan Berlangsung", COLOR_BLUE_ACCENT));
        statsPanel.add(createStatCard("✨", newOrdersValue, "Order Baru Hari Ini", COLOR_ORANGE_ACCENT));
        statsPanel.add(createStatCard("📦", lowStockValue, "Stok Menipis", COLOR_RED_ACCENT));
        statsPanel.add(createStatCard("💰", dailyRevenueValue, "Pendapatan Hari Ini", COLOR_GREEN_ACCENT));

        return statsPanel;
    }

    private JPanel createDetailsPanel() {
        JPanel detailsPanel = new JPanel(new GridLayout(1, 2, 10, 15)); // 1 baris, 2 kolom
        detailsPanel.setOpaque(false);

        String[] jobsColumns = {"ID Work Order", "Pelanggan", "Kendaraan", "Teknisi"};
        ongoingJobsModel = new DefaultTableModel(jobsColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        detailsPanel.add(createTablePanel("Pekerjaan Sedang Berlangsung", ongoingJobsModel));

        String[] stockColumns = {"ID Suku Cadang", "Nama Barang", "Sisa Stok"};
        lowStockModel = new DefaultTableModel(stockColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        detailsPanel.add(createTablePanel("Stok Suku Cadang Menipis (<10)", lowStockModel));

        return detailsPanel;
    }

    private JPanel createStatCard(String icon, JLabel valueLabel, String textLabel, Color accentColor) {

        RoundedPanel card = new RoundedPanel(15, Color.WHITE);
        card.setLayout(new BorderLayout(10, 0));
        card.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
        card.add(iconLabel, BorderLayout.WEST);

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLabel.setForeground(COLOR_PRIMARY_TEXT);

        JLabel descLabel = new JLabel(textLabel);
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        descLabel.setForeground(COLOR_SECONDARY_TEXT);

        textPanel.add(valueLabel);
        textPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        textPanel.add(descLabel);
        card.add(textPanel, BorderLayout.CENTER);

        JPanel accentPanel = new JPanel();
        accentPanel.setBackground(accentColor);
        accentPanel.setPreferredSize(new Dimension(5, 0));
        card.add(accentPanel, BorderLayout.WEST);

        return card;
    }

    private JPanel createTablePanel(String title, DefaultTableModel model) {

        RoundedPanel panel = new RoundedPanel(15, Color.WHITE);
        panel.setLayout(new BorderLayout(0, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(COLOR_PRIMARY_TEXT);
        titleLabel.setBorder(new EmptyBorder(0, 5, 0, 0));
        panel.add(titleLabel, BorderLayout.NORTH);

        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(30);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.setFillsViewportHeight(true);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 225, 230)));
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }


    public void updateOngoingJobs(String count) {
        ongoingJobsValue.setText(count);
    }

    public void updateNewOrders(String count) {
        newOrdersValue.setText(count);
    }

    public void updateLowStock(String count) {
        lowStockValue.setText(count);
    }

    public void updateDailyRevenue(String amount) {
        dailyRevenueValue.setText(amount);
    }

    public void setOngoingJobsTableData(Object[][] data) {
        ongoingJobsModel.setRowCount(0);
        for (Object[] row : data) {
            ongoingJobsModel.addRow(row);
        }
    }

    public void setLowStockTableData(Object[][] data) {
        lowStockModel.setRowCount(0);
        for (Object[] row : data) {
            lowStockModel.addRow(row);
        }
    }
}