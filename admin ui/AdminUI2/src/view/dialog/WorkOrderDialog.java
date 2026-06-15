package view.dialog;

import model.dao.*;
import model.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ItemEvent;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

public class WorkOrderDialog extends JDialog {

    // Komponen Form Utama
    private final JTextField idField;
    private final JComboBox<String> customerComboBox, vehicleComboBox, technicianComboBox, statusComboBox;
    private final JTextArea complaintArea;
    private final JLabel statusLabel;

    // Komponen Item
    private final JComboBox<String> serviceCategoryCombo, partCategoryCombo, serviceCombo, partCombo;
    private final JSpinner partQuantitySpinner;
    private final JButton addServiceButton, addPartButton, removeSelectedItemButton;
    private final JTable itemsTable;
    private final DefaultTableModel itemsTableModel;
    private final JLabel totalLabel;

    // Data & State
    private final Map<String, String> customerMap, technicianMap, serviceCategoryMap, partCategoryMap;
    private Map<String, Service> serviceMap;
    private Map<String, Part> partMap;
    private Map<String, String> vehicleMap;
    private final List<WorkOrderItem> workOrderItems = new ArrayList<>();

    // DAO
    private final VehicleDAO vehicleDAO;
    private final ServiceDAO serviceDAO;
    private final PartDAO partDAO;

    private boolean isSaved = false;

    public WorkOrderDialog(Frame owner, String title, WorkOrder woToEdit, List<WorkOrderItem> existingItems, Map<String, String> customers, Map<String, String> technicians, Map<String, String> serviceCategories, Map<String, String> partCategories) {
        super(owner, title, true);

        // Inisialisasi DAO & Data Map
        this.vehicleDAO = new VehicleDAO();
        this.serviceDAO = new ServiceDAO();
        this.partDAO = new PartDAO();
        this.customerMap = customers;
        this.technicianMap = technicians;
        this.serviceCategoryMap = serviceCategories;
        this.partCategoryMap = partCategories;

        // UI Setup
        setLayout(new BorderLayout(10, 10));

        // Inisialisasi semua komponen UI
        idField = new JTextField(20);
        customerComboBox = new JComboBox<>(customerMap.values().toArray(new String[0]));
        vehicleComboBox = new JComboBox<>();
        technicianComboBox = new JComboBox<>(technicianMap.values().toArray(new String[0]));
        statusComboBox = new JComboBox<>(new String[]{"Pending", "In Progress", "Completed"});
        complaintArea = new JTextArea(3, 20);
        statusLabel = new JLabel("Status:");
        serviceCategoryCombo = new JComboBox<>(serviceCategoryMap.values().toArray(new String[0]));
        partCategoryCombo = new JComboBox<>(partCategoryMap.values().toArray(new String[0]));
        serviceCombo = new JComboBox<>();
        partCombo = new JComboBox<>();
        partQuantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
        addServiceButton = new JButton("Tambah Jasa");
        addPartButton = new JButton("Tambah Part");
        String[] itemColumns = {"Nama Item", "Kuantitas", "Harga Satuan", "Subtotal"};
        itemsTableModel = new DefaultTableModel(itemColumns, 0) {
            @Override public boolean isCellEditable(int r, int c) {
                return false; }
        };
        itemsTable = new JTable(itemsTableModel);
        removeSelectedItemButton = new JButton("Hapus Item Terpilih");
        totalLabel = new JLabel();
        JButton saveButton = new JButton();
        JButton cancelButton = new JButton("Cancel");

        // Buat dan susun panel-panel
        JPanel topPanel = createTopPanel();
        JPanel centerPanel = createCenterPanel();
        JPanel bottomPanel = createBottomPanel(saveButton, cancelButton);

        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // Inisialisasi listener dan data
        initActionListeners(saveButton, cancelButton);

        if (woToEdit != null) {
            saveButton.setText("Update Work Order");
            statusLabel.setVisible(true);
            statusComboBox.setVisible(true);
            fillFormForEdit(woToEdit, existingItems);
        } else {
            saveButton.setText("Create Work Order");
            statusLabel.setVisible(false);
            statusComboBox.setVisible(false);
            updateVehicleComboBox();
        }

        updateServiceCombo();
        updatePartCombo();
        calculateTotal();

        pack();
        setSize(850, 700);
        setLocationRelativeTo(owner);
    }

    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Data Utama"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5,5,5,5); gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;

        idField.setEditable(false);
        complaintArea.setLineWrap(true);
        complaintArea.setWrapStyleWord(true);

        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.EAST; panel.add(new JLabel("Work Order ID:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST; panel.add(idField, gbc);
        gbc.gridx = 0; gbc.gridy++; panel.add(new JLabel("Pelanggan:"), gbc);
        gbc.gridx = 1; panel.add(customerComboBox, gbc);
        gbc.gridx = 0; gbc.gridy++; panel.add(new JLabel("Kendaraan:"), gbc);
        gbc.gridx = 1; panel.add(vehicleComboBox, gbc);
        gbc.gridx = 0; gbc.gridy++; panel.add(new JLabel("Teknisi:"), gbc);
        gbc.gridx = 1; panel.add(technicianComboBox, gbc);
        gbc.gridx = 0; gbc.gridy++; panel.add(statusLabel, gbc);
        gbc.gridx = 1; panel.add(statusComboBox, gbc);
        gbc.gridx = 0; gbc.gridy++; gbc.anchor = GridBagConstraints.NORTHEAST; panel.add(new JLabel("Keluhan:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST; gbc.weighty = 1.0; gbc.fill = GridBagConstraints.BOTH; panel.add(new JScrollPane(complaintArea), gbc);
        return panel;
    }

    private JPanel createCenterPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Rincian Jasa & Suku Cadang"));
        panel.add(createAddItemPanel(), BorderLayout.NORTH);
        panel.add(new JScrollPane(itemsTable), BorderLayout.CENTER);
        panel.add(removeSelectedItemButton, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createAddItemPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(2,5,2,5); gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.weightx = 0.3; gbc.gridx = 0; gbc.gridy = 0; panel.add(new JLabel("Kategori Jasa:"), gbc);
        gbc.weightx = 0.4; gbc.gridx = 1; panel.add(new JLabel("Jasa:"), gbc);
        gbc.weightx = 0.3; gbc.gridx = 2; gbc.gridwidth=2; panel.add(new JLabel(""), gbc); gbc.gridwidth=1;
        gbc.gridy = 1; gbc.gridx = 0; panel.add(serviceCategoryCombo, gbc);
        gbc.gridx = 1; panel.add(serviceCombo, gbc);
        gbc.gridx = 2; gbc.gridwidth=2; panel.add(addServiceButton, gbc); gbc.gridwidth=1;
        gbc.gridy = 2; gbc.gridx = 0; panel.add(new JLabel("Kategori Part:"), gbc);
        gbc.gridx = 1; panel.add(new JLabel("Suku Cadang:"), gbc);
        gbc.gridx = 2; panel.add(new JLabel("Qty:"), gbc);
        gbc.gridy = 3; gbc.gridx = 0; panel.add(partCategoryCombo, gbc);
        gbc.gridx = 1; panel.add(partCombo, gbc);
        gbc.gridx = 2; panel.add(partQuantitySpinner, gbc);
        gbc.gridx = 3; panel.add(addPartButton, gbc);
        return panel;
    }

    private JPanel createBottomPanel(JButton save, JButton cancel) {
        JPanel panel = new JPanel(new BorderLayout());
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        totalLabel.setBorder(new EmptyBorder(5, 10, 5, 10));
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(cancel);
        buttonPanel.add(save);
        panel.add(totalLabel, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.EAST);
        return panel;
    }

    private void initActionListeners(JButton save, JButton cancel) {
        customerComboBox.addItemListener(e -> { if (e.getStateChange() == ItemEvent.SELECTED) updateVehicleComboBox(); });
        serviceCategoryCombo.addItemListener(e -> { if (e.getStateChange() == ItemEvent.SELECTED) updateServiceCombo(); });
        partCategoryCombo.addItemListener(e -> { if (e.getStateChange() == ItemEvent.SELECTED) updatePartCombo(); });
        addServiceButton.addActionListener(e -> addServiceItem());
        addPartButton.addActionListener(e -> addPartItem());
        removeSelectedItemButton.addActionListener(e -> removeSelectedItem());
        save.addActionListener(e -> { isSaved = true; setVisible(false); });
        cancel.addActionListener(e -> setVisible(false));
    }

    private void updateVehicleComboBox() {
        String selectedCustomerName = (String) customerComboBox.getSelectedItem();
        String customerId = getKeyFromValue(customerMap, selectedCustomerName);
        vehicleComboBox.setModel(new DefaultComboBoxModel<>());
        if (customerId != null) {
            vehicleMap = vehicleDAO.getVehiclesByCustomerIdAsMap(customerId);
            if (vehicleMap != null) {
                vehicleComboBox.setModel(new DefaultComboBoxModel<>(vehicleMap.values().toArray(new String[0])));
            }
        }
    }

    private void updateServiceCombo() {
        String catName = (String) serviceCategoryCombo.getSelectedItem();
        String catId = getKeyFromValue(serviceCategoryMap, catName);
        serviceCombo.setModel(new DefaultComboBoxModel<>());
        if (catId != null) {
            serviceMap = serviceDAO.getServicesByCategoryIdAsMap(catId);
            if (serviceMap != null) {
                serviceCombo.setModel(new DefaultComboBoxModel<>(serviceMap.values().stream().map(Service::getName).toArray(String[]::new)));
            }
        }
    }

    private void updatePartCombo() {
        String catName = (String) partCategoryCombo.getSelectedItem();
        String catId = getKeyFromValue(partCategoryMap, catName);
        partCombo.setModel(new DefaultComboBoxModel<>());
        if (catId != null) {
            partMap = partDAO.getPartsByCategoryIdAsMap(catId);
            if (partMap != null) {
                partCombo.setModel(new DefaultComboBoxModel<>(partMap.values().stream().map(Part::getPartName).toArray(String[]::new)));
            }
        }
    }

    private void addServiceItem() {
        String serviceName = (String) serviceCombo.getSelectedItem();
        if (serviceName == null || serviceMap == null) return;

        Optional<Service> selectedOpt = serviceMap.values().stream().filter(s -> s.getName().equals(serviceName)).findFirst();
        if (selectedOpt.isEmpty()) return;
        Service selectedService = selectedOpt.get();

        boolean alreadyExists = workOrderItems.stream().anyMatch(item -> item.isService() && item.getItemId().equals(selectedService.getServiceId()));
        if (alreadyExists) {
            JOptionPane.showMessageDialog(this, "Jasa ini sudah ditambahkan.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        workOrderItems.add(new WorkOrderItem(selectedService.getServiceId(), selectedService.getName(), 1, selectedService.getBasePrice(), true));
        refreshItemsTable();
    }

    private void addPartItem() {
        String partName = (String) partCombo.getSelectedItem();
        if (partName == null || partMap == null) return;

        Optional<Part> selectedOpt = partMap.values().stream().filter(p -> p.getPartName().equals(partName)).findFirst();
        if (selectedOpt.isEmpty()) return;
        Part selectedPart = selectedOpt.get();
        int quantity = (int) partQuantitySpinner.getValue();

        // Cek jika part sudah ada, update kuantitasnya saja
        Optional<WorkOrderItem> existingItemOpt = workOrderItems.stream().filter(item -> !item.isService() && item.getItemId().equals(selectedPart.getPartId())).findFirst();
        if (existingItemOpt.isPresent()) {
            WorkOrderItem existingItem = existingItemOpt.get();
            existingItem.setQuantity(existingItem.getQuantity() + quantity);
        } else {
            workOrderItems.add(new WorkOrderItem(selectedPart.getPartId(), selectedPart.getPartName(), quantity, selectedPart.getPrice(), false));
        }
        refreshItemsTable();
    }

    private void removeSelectedItem() {
        int selectedRow = itemsTable.getSelectedRow();
        if (selectedRow != -1) {
            workOrderItems.remove(selectedRow);
            refreshItemsTable();
        } else {
            JOptionPane.showMessageDialog(this, "Pilih item dari tabel untuk dihapus.", "Info", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void refreshItemsTable() {
        itemsTableModel.setRowCount(0);
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        for (WorkOrderItem item : workOrderItems) {
            itemsTableModel.addRow(new Object[]{
                    item.getItemName(),
                    item.getQuantity(),
                    currencyFormat.format(item.getPrice()),
                    currencyFormat.format(item.getSubtotal())
            });
        }
        calculateTotal();
    }

    private void calculateTotal() {
        BigDecimal total = workOrderItems.stream().map(WorkOrderItem::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        totalLabel.setText("Total Estimasi: " + currencyFormat.format(total));
    }

    private void fillFormForEdit(WorkOrder wo, List<WorkOrderItem> items) {
        idField.setText(wo.getWorkOrderId());
        complaintArea.setText(wo.getCustomerComplaint());
        customerComboBox.setSelectedItem(customerMap.get(wo.getCustomerId()));
        technicianComboBox.setSelectedItem(technicianMap.get(wo.getTechnicianId()));
        statusComboBox.setSelectedItem(getDisplayStatusFromDb(wo.getStatus()));

        updateVehicleComboBox();
        vehicleComboBox.setSelectedItem(vehicleMap.get(wo.getVehicleId()));

        this.workOrderItems.addAll(items);
        refreshItemsTable();
    }

    public boolean isSaved() { return isSaved; }

    public WorkOrder getWorkOrderData() {
        WorkOrder wo = new WorkOrder();
        wo.setWorkOrderId(idField.getText());
        wo.setCustomerComplaint(complaintArea.getText());
        wo.setStatus(getDbStatusFromComboBox());
        wo.setCustomerId(getKeyFromValue(customerMap, (String) customerComboBox.getSelectedItem()));
        wo.setVehicleId(getKeyFromValue(vehicleMap, (String) vehicleComboBox.getSelectedItem()));
        wo.setTechnicianId(getKeyFromValue(technicianMap, (String) technicianComboBox.getSelectedItem()));
        wo.setTotalAmount(workOrderItems.stream().map(WorkOrderItem::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add));
        return wo;
    }

    private String getDbStatusFromComboBox() {
        String selectedStatus = (String) statusComboBox.getSelectedItem();
        if (statusComboBox.isVisible() && selectedStatus != null) {
            switch (selectedStatus) {
                case "In Progress": return "in_progress";
                case "Completed": return "completed";
                default: return "pending";
            }
        }
        return "pending"; // Default untuk WO baru
    }

    private String getDisplayStatusFromDb(String dbStatus) {
        if (dbStatus != null) {
            switch (dbStatus) {
                case "in_progress": return "In Progress";
                case "completed": return "Completed";
                default: return "Pending";
            }
        }
        return "Pending";
    }

    public List<WorkOrderItem> getWorkOrderItems() { return workOrderItems; }
    public void setWorkOrderId(String id) { idField.setText(id); }

    private String getKeyFromValue(Map<String, String> map, String value) {
        if (value == null || map == null) return null;
        for (Map.Entry<String, String> entry : map.entrySet()) {
            if (Objects.equals(value, entry.getValue())) {
                return entry.getKey();
            }
        }
        return null;
    }
}