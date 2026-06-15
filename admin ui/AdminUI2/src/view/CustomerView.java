package view;

import view.components.HeaderInfoPanel;
import view.components.RoundedPanel;
import view.components.ViewHeaderPanel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class CustomerView extends JPanel {

    private final DefaultTableModel tableModel;
    private final JTable customerTable;

    private final JButton addButton;
    private final JButton editButton;
    private final JButton deleteButton;

    private JTextField searchField;
    private JButton searchButton;

    public CustomerView() {
        setLayout(new BorderLayout(10, 15));
        setOpaque(false);
        setBorder(new EmptyBorder(10, 10, 10, 10));

        // Header View
        add(new ViewHeaderPanel("Manajemen Pelanggan"), BorderLayout.NORTH);

        // Panel Konten Utama
        RoundedPanel mainContent = new RoundedPanel(15, Color.WHITE);
        mainContent.setLayout(new BorderLayout(10, 10));
        mainContent.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Panel Kontrol Atas (Tombol dan Pencarian)
        JPanel topControls = new JPanel(new BorderLayout(10, 0));
        topControls.setOpaque(false);

        // --- BAGIAN KIRI: PANEL PENCARIAN ---
        JPanel searchPanel = new JPanel(new BorderLayout(5, 0));
        searchPanel.setOpaque(false);
        searchField = new JTextField(25);
        searchField.putClientProperty("JTextField.placeholderText", "Cari pelanggan berdasarkan nama...");
        searchButton = new JButton("Search");
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchButton, BorderLayout.EAST);

        // --- BAGIAN KANAN: PANEL TOMBOL AKSI ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);

        // Inisialisasi tombol
        addButton = new JButton("Tambah Pelanggan");
        editButton = new JButton("Edit Terpilih");
        deleteButton = new JButton("Hapus Terpilih");

        styleActionButton(addButton, new Color(39, 174, 96));
        styleActionButton(editButton, new Color(243, 156, 18));
        styleActionButton(deleteButton, new Color(231, 76, 60));

        // Masukkan semua tombol ke dalam buttonPanel
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);

        // BENAR
        topControls.add(searchPanel, BorderLayout.CENTER);
        // ==========================================================
        // PERBAIKAN DI SINI: Tambahkan buttonPanel, bukan addButton
        // ==========================================================
        topControls.add(buttonPanel, BorderLayout.EAST);

        mainContent.add(topControls, BorderLayout.NORTH);

        // Tabel
        String[] columnNames = {"ID", "Nama", "Telepon", "Email", "Tipe"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        customerTable = new JTable(tableModel);
        customerTable.setRowHeight(30);
        customerTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        customerTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        customerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        mainContent.add(new JScrollPane(customerTable), BorderLayout.CENTER);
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

    // Metode Getter
    public JButton getAddButton() { return addButton; }
    public JButton getEditButton() { return editButton; }
    public JButton getDeleteButton() { return deleteButton; }
    public JTable getCustomerTable() { return customerTable; }
    public JTextField getSearchField() { return searchField; }
    public JButton getSearchButton() { return searchButton; }
}