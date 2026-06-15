package view;

import view.components.RoundedPanel;
import view.components.ViewHeaderPanel;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class PartView extends JPanel {
    private final DefaultTableModel tableModel;
    private final JTable partTable;
    private final JTextField searchField;
    private final JButton searchButton, addButton, editButton, deleteButton;

    public PartView() {
        setLayout(new BorderLayout(10, 15));
        setOpaque(false);
        setBorder(new EmptyBorder(10, 10, 10, 10));

        add(new ViewHeaderPanel("Manajemen Suku Cadang"), BorderLayout.NORTH);

        RoundedPanel mainContent = new RoundedPanel(15, Color.WHITE);
        mainContent.setLayout(new BorderLayout(10, 10));
        mainContent.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel topControls = new JPanel(new BorderLayout(10, 0));
        topControls.setOpaque(false);

        JPanel searchPanel = new JPanel(new BorderLayout(5, 0));
        searchField = new JTextField(25);
        searchField.putClientProperty("JTextField.placeholderText", "Cari suku cadang berdasarkan nama...");
        searchButton = new JButton("Search");
        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchButton, BorderLayout.EAST);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        addButton = new JButton("Tambah Part");
        editButton = new JButton("Edit Terpilih");
        deleteButton = new JButton("Hapus Terpilih");
        styleActionButton(addButton, new Color(39, 174, 96));
        styleActionButton(editButton, new Color(243, 156, 18));
        styleActionButton(deleteButton, new Color(231, 76, 60));
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);

        topControls.add(searchPanel, BorderLayout.CENTER);
        topControls.add(buttonPanel, BorderLayout.EAST);
        mainContent.add(topControls, BorderLayout.NORTH);

        String[] columnNames = {"ID", "Nama Suku Cadang", "Kategori", "Harga (Rp)", "Stok"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        partTable = new JTable(tableModel);
        partTable.setRowHeight(30);
        mainContent.add(new JScrollPane(partTable), BorderLayout.CENTER);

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
        for (Object[] row : data) tableModel.addRow(row);
    }

    // Getters
    public JTable getPartTable() { return partTable; }
    public JTextField getSearchField() { return searchField; }
    public JButton getSearchButton() { return searchButton; }
    public JButton getAddButton() { return addButton; }
    public JButton getEditButton() { return editButton; }
    public JButton getDeleteButton() { return deleteButton; }
}