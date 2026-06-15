package view;

import view.components.RoundedPanel;
import view.components.ViewHeaderPanel;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class WorkOrderView extends JPanel {

    private final DefaultTableModel tableModel;
    private final JTable workOrderTable;
    private final JTextField searchField;
    private final JButton searchButton, addButton, editButton, deleteButton;
    private final JComboBox<String> filterComboBox;

    public WorkOrderView() {
        setLayout(new BorderLayout(10, 15));
        setOpaque(false);
        setBorder(new EmptyBorder(10, 10, 10, 10));

        add(new ViewHeaderPanel("Manajemen Work Order"), BorderLayout.NORTH);

        RoundedPanel mainContent = new RoundedPanel(15, Color.WHITE);
        mainContent.setLayout(new BorderLayout(10, 10));
        mainContent.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel topControls = new JPanel(new BorderLayout(10, 0));
        topControls.setOpaque(false);

        // Panel Pencarian dengan Filter
        JPanel searchPanel = new JPanel(new BorderLayout(5, 0));
        searchPanel.setOpaque(false);

        searchField = new JTextField(25);
        searchField.putClientProperty("JTextField.placeholderText", "Cari berdasarkan Nama Pelanggan...");
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchButton = new JButton("Search");

        JPanel filterWrapperPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterWrapperPanel.setOpaque(false);
        filterWrapperPanel.add(new JLabel("Filter Status:"));
        filterComboBox = new JComboBox<>(new String[]{"All", "Pending", "In Progress", "Completed"});
        filterWrapperPanel.add(filterComboBox);

        searchPanel.add(filterWrapperPanel, BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchButton, BorderLayout.EAST);

        // Panel Tombol Aksi
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);
        addButton = new JButton("Buat WO Baru");
        editButton = new JButton("Lihat/Update WO");
        deleteButton = new JButton("Hapus WO");
        styleActionButton(addButton, new Color(39, 174, 96));
        styleActionButton(editButton, new Color(243, 156, 18));
        styleActionButton(deleteButton, new Color(231, 76, 60));
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);

        topControls.add(searchPanel, BorderLayout.CENTER);
        topControls.add(buttonPanel, BorderLayout.EAST);
        mainContent.add(topControls, BorderLayout.NORTH);

        // Tabel
        String[] columnNames = {"ID WO", "Tanggal", "Pelanggan", "No. Polisi", "Teknisi", "Status", "Total (Rp)", "Last Edited"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        workOrderTable = new JTable(tableModel);
        workOrderTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        workOrderTable.setRowHeight(30);
        workOrderTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        workOrderTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        mainContent.add(new JScrollPane(workOrderTable), BorderLayout.CENTER);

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

    // ========================================================
    // METODE YANG HILANG - TAMBAHKAN INI
    // ========================================================
    /**
     * Metode publik yang dipanggil oleh Controller untuk mengisi data ke dalam tabel.
     * @param data Data work order dalam format array 2D.
     */
    public void setTableData(Object[][] data) {
        tableModel.setRowCount(0); // Hapus semua baris data lama
        for (Object[] row : data) {
            tableModel.addRow(row); // Tambahkan baris baru
        }
    }

    // --- GETTERS UNTUK SEMUA KOMPONEN ---
    public JTable getWorkOrderTable() { return workOrderTable; }
    public JTextField getSearchField() { return searchField; }
    public JButton getSearchButton() { return searchButton; }
    public JComboBox<String> getFilterComboBox() { return filterComboBox; }
    public JButton getAddButton() { return addButton; }
    public JButton getEditButton() { return editButton; }
    public JButton getDeleteButton() { return deleteButton; }
}