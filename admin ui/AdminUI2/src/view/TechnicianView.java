package view;

import view.components.RoundedPanel;
import view.components.ViewHeaderPanel;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class TechnicianView extends JPanel {
    private final DefaultTableModel tableModel;
    private final JTable technicianTable;
    private final JTextField searchField;
    private final JButton searchButton, addButton, editButton, deleteButton;

    public TechnicianView() {
        setLayout(new BorderLayout(10, 15));
        setOpaque(false);
        setBorder(new EmptyBorder(10, 10, 10, 10));

        add(new ViewHeaderPanel("Manajemen Teknisi"), BorderLayout.NORTH);

        RoundedPanel mainContent = new RoundedPanel(15, Color.WHITE);
        mainContent.setLayout(new BorderLayout(10, 10));
        mainContent.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel topControls = new JPanel(new BorderLayout(10, 0));
        topControls.setOpaque(false);

        JPanel searchPanel = new JPanel(new BorderLayout(5, 0));
        searchPanel.setOpaque(false);
        searchField = new JTextField(25);
        searchField.putClientProperty("JTextField.placeholderText", "Cari teknisi berdasarkan nama...");
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchButton = new JButton("Search");
        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchButton, BorderLayout.EAST);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);

        addButton = new JButton("Tambah Teknisi");
        editButton = new JButton("Edit Terpilih");
        deleteButton = new JButton("Hapus Terpilih");

        // ==========================================================
        // PERUBAHAN DI SINI: Panggil metode styling untuk setiap tombol
        // ==========================================================
        styleActionButton(addButton, new Color(39, 174, 96));    // Hijau
        styleActionButton(editButton, new Color(243, 156, 18)); // Oranye
        styleActionButton(deleteButton, new Color(231, 76, 60));  // Merah

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);

        topControls.add(searchPanel, BorderLayout.CENTER);
        topControls.add(buttonPanel, BorderLayout.EAST);
        mainContent.add(topControls, BorderLayout.NORTH);

        String[] columnNames = {"ID", "Nama", "Spesialisasi"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        technicianTable = new JTable(tableModel);
        technicianTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        technicianTable.setRowHeight(30);
        technicianTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        technicianTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        mainContent.add(new JScrollPane(technicianTable), BorderLayout.CENTER);

        add(mainContent, BorderLayout.CENTER);
    }

    // ==========================================================
    // BAGIAN BARU: Metode helper untuk styling tombol
    // ==========================================================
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
        for (Object[] row : data) tableModel.addRow(row);
    }

    // Getters
    public JTable getTechnicianTable() { return technicianTable; }
    public JTextField getSearchField() { return searchField; }
    public JButton getSearchButton() { return searchButton; }
    public JButton getAddButton() { return addButton; }
    public JButton getEditButton() { return editButton; }
    public JButton getDeleteButton() { return deleteButton; }
}