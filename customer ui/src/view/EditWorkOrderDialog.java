package view;

import model.DataAccessObject;
import model.Part;
import model.Service;
import model.WorkOrder;
import model.WorkOrderItem;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;



public class EditWorkOrderDialog extends JDialog {
    private JComboBox<Service> serviceCategoryComboBox, serviceComboBox;
    private JComboBox<Part> partCategoryComboBox, partComboBox;
    private JButton addServiceButton, addPartButton, saveChangesButton, cancelButton;
    private JTable itemsTable;
    private DefaultTableModel itemsTableModel;
    private JLabel totalLabel;
    private JTextArea complaintTextArea;

    private List<WorkOrderItem> currentItems;
    private final WorkOrder workOrderToEdit;
    private boolean isSaved = false;

    public EditWorkOrderDialog(JFrame owner, WorkOrder wo, List<WorkOrderItem> initialItems, DataAccessObject model) {
        super(owner, "Edit Work Order: " + wo.id, true);
        this.workOrderToEdit = wo;
        this.currentItems = new ArrayList<>(initialItems);

        initializeComponents(model);
        setupLayout();
        populateInitialData();

        setSize(900, 600);
        setLocationRelativeTo(owner);
    }

    private void initializeComponents(DataAccessObject model) {
        serviceCategoryComboBox = new JComboBox<>();
        serviceComboBox = new JComboBox<>();
        partCategoryComboBox = new JComboBox<>();
        partComboBox = new JComboBox<>();
        addServiceButton = new JButton("Tambah Jasa");
        addPartButton = new JButton("Tambah Suku Cadang");
        complaintTextArea = new JTextArea(3, 20);

        String[] columns = {"Item", "Harga", "Jml", "Subtotal", "Hapus"};
        itemsTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 4;
            }
        };
        itemsTable = new JTable(itemsTableModel);
        itemsTable.setRowHeight(30);

        itemsTable.getColumn("Hapus").setCellRenderer(new ButtonColumnRenderer("Hapus"));
        itemsTable.getColumn("Hapus").setCellEditor(new DeleteButtonEditor(this));

        totalLabel = new JLabel("Total Estimasi: Rp 0");
        saveChangesButton = new JButton("Simpan Perubahan");
        cancelButton = new JButton("Batal");

        model.getCategories("service_categories", Service.class).forEach(serviceCategoryComboBox::addItem);
        model.getCategories("part_categories", Part.class).forEach(partCategoryComboBox::addItem);
        serviceCategoryComboBox.addItemListener(e -> {
            if (e.getStateChange() == java.awt.event.ItemEvent.SELECTED) {
                Service category = (Service) e.getItem();
                serviceComboBox.removeAllItems();
                if (category != null && category.id != null) {
                    new SwingWorker<List<Service>, Void>() {
                        @Override
                        protected List<Service> doInBackground() {
                            return model.getServicesByCategoryId(category.id);
                        }
                        @Override
                        protected void done() {
                            try {
                                get().forEach(serviceComboBox::addItem);
                            } catch (Exception ex) {
                                ex.printStackTrace();
                            }
                        }
                    }.execute();
                }
            }
        });
        partCategoryComboBox.addItemListener(e -> {
            if (e.getStateChange() == java.awt.event.ItemEvent.SELECTED) {
                Part category = (Part) e.getItem();
                partComboBox.removeAllItems();
                if (category != null && category.id != null) {
                    new SwingWorker<List<Part>, Void>() {
                        @Override
                        protected List<Part> doInBackground() {
                            return model.getPartsByCategoryId(category.id);
                        }
                        @Override
                        protected void done() {
                            try {
                                get().forEach(partComboBox::addItem);
                            } catch (Exception ex) {
                                ex.printStackTrace();
                            }
                        }
                    }.execute();
                }
            }
        });

        addServiceButton.addActionListener(e -> addService());
        addPartButton.addActionListener(e -> addPart());

        saveChangesButton.addActionListener(e -> {
            isSaved = true;
            dispose();
        });
        cancelButton.addActionListener(e -> dispose());
    }

    private void setupLayout() {
        setLayout(new BorderLayout(10, 10));
        ((JPanel) getContentPane()).setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        formPanel.add(new JLabel("<html><b>Kendaraan:</b> " + workOrderToEdit.vehiclePlateNumber + "</html>"), gbc);

        gbc.gridy++;
        gbc.insets.top = 15;
        formPanel.add(new JSeparator(), gbc);
        gbc.insets.top = 5;

        gbc.gridy++;
        gbc.gridwidth = 2;
        formPanel.add(new JLabel("Tambah Jasa:"), gbc);
        gbc.gridy++;
        gbc.gridwidth = 1;
        formPanel.add(serviceCategoryComboBox, gbc);
        gbc.gridx = 1;
        formPanel.add(serviceComboBox, gbc);
        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.EAST;
        formPanel.add(addServiceButton, gbc);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridy++;
        gbc.insets.top = 15;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        formPanel.add(new JSeparator(), gbc);
        gbc.insets.top = 5;
        gbc.gridy++;
        gbc.gridwidth = 2;
        formPanel.add(new JLabel("Tambah Suku Cadang:"), gbc);
        gbc.gridy++;
        gbc.gridwidth = 1;
        formPanel.add(partCategoryComboBox, gbc);
        gbc.gridx = 1;
        formPanel.add(partComboBox, gbc);
        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.EAST;
        formPanel.add(addPartButton, gbc);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridy++;
        gbc.insets.top = 15;
        gbc.gridwidth = 2;
        gbc.gridx = 0;
        formPanel.add(new JSeparator(), gbc);
        gbc.insets.top = 5;
        gbc.gridy++;
        gbc.gridwidth = 2;
        formPanel.add(new JLabel("Keluhan Pelanggan:"), gbc);
        gbc.gridy++;
        gbc.gridwidth = 2;
        complaintTextArea.setLineWrap(true);
        complaintTextArea.setWrapStyleWord(true);
        formPanel.add(new JScrollPane(complaintTextArea), gbc);

        JPanel detailsPanel = new JPanel(new BorderLayout(10, 10));
        detailsPanel.add(new JScrollPane(itemsTable), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        bottomPanel.add(totalLabel, BorderLayout.CENTER);

        JPanel buttonGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonGroup.add(cancelButton);
        buttonGroup.add(saveChangesButton);
        bottomPanel.add(buttonGroup, BorderLayout.SOUTH);
        detailsPanel.add(bottomPanel, BorderLayout.SOUTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, formPanel, detailsPanel);
        splitPane.setDividerLocation(400);
        add(splitPane, BorderLayout.CENTER);
    }

    private void populateInitialData() {
        complaintTextArea.setText(workOrderToEdit.complaint);
        refreshTable();
    }

    private void addService() {
        Service service = (Service) serviceComboBox.getSelectedItem();
        if (service != null && service.id != null) {
            WorkOrderItem newItem = new WorkOrderItem(service.id, "Jasa: " + service.name, "service", 1, service.price);
            if (!currentItems.contains(newItem)) {
                currentItems.add(newItem);
                refreshTable();
            } else {
                JOptionPane.showMessageDialog(this, "Jasa ini sudah ditambahkan.", "Info", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    private void addPart() {
        Part part = (Part) partComboBox.getSelectedItem();
        if (part != null && part.id != null) {
            String qtyStr = JOptionPane.showInputDialog(this, "Masukkan jumlah untuk " + part.name + ":", "1");
            try {
                int qty = Integer.parseInt(qtyStr);
                if (qty > 0) {
                    currentItems.add(new WorkOrderItem(part.id, part.name, "part", qty, part.price));
                    refreshTable();
                }
            } catch (NumberFormatException ex) { /* Abaikan jika input tidak valid atau dibatalkan */
            }
        }
    }

    public void refreshTable() {
        itemsTableModel.setRowCount(0);
        double total = 0;
        for (WorkOrderItem item : currentItems) {
            double subtotal = item.price * item.quantity;
            itemsTableModel.addRow(new Object[]{item.name, String.format("%,.0f", item.price), item.quantity, String.format("%,.0f", subtotal), "Hapus"});
            total += subtotal;
        }
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        totalLabel.setText("Total Estimasi: " + currencyFormat.format(total));
    }

    public boolean isSaved() {
        return isSaved;
    }

    public String getComplaint() {
        return complaintTextArea.getText();
    }

    public List<WorkOrderItem> getUpdatedItems() {
        return currentItems;
    }

    public double getTotalAmount() {
        return currentItems.stream().mapToDouble(item -> item.price * item.quantity).sum();
    }
}
//ini kelas helper e buat manggil button ke atas side panel
class ButtonColumnRenderer extends JButton implements TableCellRenderer {
    public ButtonColumnRenderer(String text) {
        setText(text);
        setOpaque(true);
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        setForeground(Color.BLACK);
        setBackground(UIManager.getColor("Button.background"));
        return this;
    }
}


  // Kelas helper untuk menangani aksi klik pada tombol "Hapus" di dalam tabel.

class DeleteButtonEditor extends AbstractCellEditor implements TableCellEditor, ActionListener {
    private JButton button;
    private int editingRow;
    private JTable table;
    private EditWorkOrderDialog dialog;

    public DeleteButtonEditor(EditWorkOrderDialog dialog) {
        this.dialog = dialog;
        button = new JButton("Hapus");
        button.setOpaque(true);
        button.addActionListener(this);
        button.setForeground(Color.BLACK);
    }

    @Override
    public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
        this.table = table;
        this.editingRow = row;
        return button;
    }

    @Override
    public Object getCellEditorValue() {
        return "Hapus";
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        fireEditingStopped();
        dialog.getUpdatedItems().remove(editingRow);
        dialog.refreshTable();
    }
}