package view;

import view.components.RoundedPanel;
import view.components.ViewHeaderPanel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class VehicleView extends JPanel {

    private final DefaultTableModel tableModel;
    private final JTable vehicleTable;

    // Deklarasikan semua komponen yang perlu diakses Controller
    private final JTextField searchField;
    private final JButton searchButton;
    private final JButton addButton;
    private final JButton editButton;
    private final JButton deleteButton;

    public VehicleView() {
        setLayout(new BorderLayout(10, 15));
        setOpaque(false);
        setBorder(new EmptyBorder(10, 10, 10, 10));

        // Header View
        add(new ViewHeaderPanel("Manajemen Kendaraan"), BorderLayout.NORTH);

        // Panel Konten Utama
        RoundedPanel mainContent = new RoundedPanel(15, Color.WHITE);
        mainContent.setLayout(new BorderLayout(10, 10));
        mainContent.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel topControls = new JPanel(new BorderLayout(10, 0));
        topControls.setOpaque(false);

        // Bagian Kiri: Panel Pencarian
        JPanel searchPanel = new JPanel(new BorderLayout(5, 0));
        searchPanel.setOpaque(false);
        searchField = new JTextField(25);
        searchField.putClientProperty("","Cari kendaraan berdasarkan nomor polisi...");
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchButton = new JButton("Search");
        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchButton, BorderLayout.EAST);

        // Bagian Kanan: Panel Tombol Aksi
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);
        addButton = new JButton("Tambah Kendaraan");
        editButton = new JButton("Edit Terpilih");
        deleteButton = new JButton("Hapus Terpilih");
        styleActionButton(addButton, new Color(39, 174, 96));
        styleActionButton(editButton, new Color(243, 156, 18));
        styleActionButton(deleteButton, new Color(231, 76, 60));
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);

        // Gabungkan panel pencarian dan panel tombol ke topControls
        topControls.add(searchPanel, BorderLayout.CENTER);
        topControls.add(buttonPanel, BorderLayout.EAST);

        mainContent.add(topControls, BorderLayout.NORTH);

        // Tabel
        String[] columnNames = {"ID", "No. Polisi", "Pemilik", "Merek", "Model", "Tahun"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        vehicleTable = new JTable(tableModel); // Inisialisasi field JTable
        vehicleTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        vehicleTable.setRowHeight(30);
        vehicleTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        vehicleTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        mainContent.add(new JScrollPane(vehicleTable), BorderLayout.CENTER);
        add(mainContent, BorderLayout.CENTER);
    }

    private void styleActionButton(JButton button, Color color) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(8, 15, 8, 15));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    public void setTableData(Object[][] data) {
        tableModel.setRowCount(0);
        for (Object[] row : data) {
            tableModel.addRow(row);
        }
    }

    // Metode Getter untuk diakses oleh VehicleController
    public JTextField getSearchField() { return searchField; }
    public JButton getSearchButton() { return searchButton; }
    public JButton getAddButton() { return addButton; }
    public JButton getEditButton() { return editButton; }
    public JButton getDeleteButton() { return deleteButton; }
    public JTable getVehicleTable() { return vehicleTable; }
}