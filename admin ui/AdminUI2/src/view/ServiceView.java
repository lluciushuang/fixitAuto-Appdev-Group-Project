package view;

import view.components.RoundedPanel;
import view.components.ViewHeaderPanel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ServiceView extends JPanel {

    // Deklarasikan semua komponen yang butuh diakses dari luar sebagai field
    private final DefaultTableModel tableModel;
    private final JTable serviceTable;
    private final JTextField searchField;
    private final JButton searchButton;
    private final JButton addButton;
    private final JButton editButton;
    private final JButton deleteButton;

    public ServiceView() {
        setLayout(new BorderLayout(10, 15));
        setOpaque(false);
        setBorder(new EmptyBorder(10, 10, 10, 10));

        // Gunakan ViewHeaderPanel yang sudah reusable
        add(new ViewHeaderPanel("Manajemen Layanan"), BorderLayout.NORTH);

        // Panel Konten Utama
        RoundedPanel mainContent = new RoundedPanel(15, Color.WHITE);
        mainContent.setLayout(new BorderLayout(10, 10));
        mainContent.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Panel Kontrol Atas (Pencarian dan Tombol Aksi)
        JPanel topControls = new JPanel(new BorderLayout(10, 0));
        topControls.setOpaque(false);

        // --- BAGIAN KIRI: PANEL PENCARIAN (INI PERBAIKANNYA) ---
        JPanel searchPanel = new JPanel(new BorderLayout(5, 0));
        searchPanel.setOpaque(false);
        searchField = new JTextField(25);
        searchField.putClientProperty("JTextField.placeholderText", "Cari layanan berdasarkan nama...");
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchButton = new JButton("Search");
        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchButton, BorderLayout.EAST);

        // --- BAGIAN KANAN: PANEL TOMBOL AKSI ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);
        addButton = new JButton("Tambah Layanan");
        editButton = new JButton("Edit Terpilih");
        deleteButton = new JButton("Hapus Terpilih");
        styleActionButton(addButton, new Color(39, 174, 96));
        styleActionButton(editButton, new Color(243, 156, 18));
        styleActionButton(deleteButton, new Color(231, 76, 60));
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);

        // Gabungkan panel pencarian dan panel tombol ke topControls
        topControls.add(searchPanel, BorderLayout.CENTER); // Tambahkan searchPanel, bukan searchField
        topControls.add(buttonPanel, BorderLayout.EAST);

        mainContent.add(topControls, BorderLayout.NORTH);

        // Tabel untuk Menampilkan Data Layanan
        String[] columnNames = {"ID Layanan", "Nama Layanan", "Kategori", "Harga Dasar (Rp)"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        serviceTable = new JTable(tableModel);
        serviceTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        serviceTable.setRowHeight(30);
        serviceTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        serviceTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        mainContent.add(new JScrollPane(serviceTable), BorderLayout.CENTER);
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

    // ==========================================================
    // GETTERS UNTUK SEMUA KOMPONEN INTERAKTIF
    // ==========================================================
    public JTable getServiceTable() { return serviceTable; }
    public JTextField getSearchField() { return searchField; }
    public JButton getSearchButton() { return searchButton; }
    public JButton getAddButton() { return addButton; }
    public JButton getEditButton() { return editButton; }
    public JButton getDeleteButton() { return deleteButton; }
}