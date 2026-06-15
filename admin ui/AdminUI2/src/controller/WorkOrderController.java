package controller;

import model.dao.*;
import model.WorkOrder;
import model.WorkOrderItem;
import view.MainFrame;
import view.dialog.WorkOrderDialog;
import view.WorkOrderView;

import javax.swing.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class WorkOrderController {
    private final WorkOrderView view;
    private final MainFrame mainFrame;

    private final WorkOrderDAO workOrderDAO;
    private final CustomerDAO customerDAO;
    private final TechnicianDAO technicianDAO;
    private final ServiceCategoryDAO serviceCategoryDAO;
    private final PartCategoryDAO partCategoryDAO;
    private final VehicleDAO vehicleDAO;

    public WorkOrderController(MainFrame mainFrame) {

        this.mainFrame = mainFrame;
        this.view = mainFrame.getWorkOrderView();


        this.workOrderDAO = new WorkOrderDAO();
        this.customerDAO = new CustomerDAO();
        this.technicianDAO = new TechnicianDAO();
        this.serviceCategoryDAO = new ServiceCategoryDAO();
        this.partCategoryDAO = new PartCategoryDAO();
        this.vehicleDAO = new VehicleDAO();


        initActionListeners();
        loadInitialData();
    }


    private void loadInitialData() {

        List<WorkOrder> initialWorkOrders = workOrderDAO.getWorkOrders("", "All");
        updateTableData(initialWorkOrders);

    }

    private void updateTableData(List<WorkOrder> workOrders) {
        Object[][] data = new Object[workOrders.size()][8];
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm");
        SimpleDateFormat sdfEdited = new SimpleDateFormat("dd/MM/yy HH:mm");
        for (int i = 0; i < workOrders.size(); i++) {
            WorkOrder wo = workOrders.get(i);
            data[i][0] = wo.getWorkOrderId();
            data[i][1] = sdf.format(wo.getOrderDate());
            data[i][2] = wo.getCustomerName();
            data[i][3] = wo.getPlateNumber();
            data[i][4] = wo.getTechnicianName();
            data[i][5] = wo.getStatus();
            data[i][6] = wo.getTotalAmount();
            data[i][7] = wo.getLastEdited() != null ? sdfEdited.format(wo.getLastEdited()) : "-";
        }
        view.setTableData(data);
    }

    private void initActionListeners() {
        view.getSearchButton().addActionListener(e -> performSearchAndFilter());
        view.getFilterComboBox().addActionListener(e -> performSearchAndFilter());
        view.getAddButton().addActionListener(e -> showAddDialog());
        view.getEditButton().addActionListener(e -> showEditDialog());
        view.getDeleteButton().addActionListener(e -> deleteSelectedWorkOrder());

    }

    private void performSearchAndFilter() {
        String searchTerm = view.getSearchField().getText().trim();
        String statusFilter = (String) view.getFilterComboBox().getSelectedItem();


        List<WorkOrder> result = workOrderDAO.getWorkOrders(searchTerm, statusFilter);
        updateTableData(result);

    }

    private void showAddDialog() {
        Map<String, String> customers = customerDAO.getAllCustomersAsMap();
        Map<String, String> technicians = technicianDAO.getAllTechniciansAsMap();
        Map<String, String> serviceCategories = serviceCategoryDAO.getAllCategoriesAsMap();
        Map<String, String> partCategories = partCategoryDAO.getAllCategoriesAsMap();
        if (customers.isEmpty() || technicians.isEmpty()) {
            JOptionPane.showMessageDialog(mainFrame, "Data Pelanggan atau Teknisi kosong. Harap isi terlebih dahulu.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        WorkOrderDialog dialog = new WorkOrderDialog(mainFrame, "Create New Work Order", null, new ArrayList<>(), customers, technicians, serviceCategories, partCategories);
        dialog.setWorkOrderId(generateWorkOrderId());
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            WorkOrder newWorkOrder = dialog.getWorkOrderData();
            List<WorkOrderItem> items = dialog.getWorkOrderItems();
            if(newWorkOrder.getCustomerId() == null || newWorkOrder.getVehicleId() == null || newWorkOrder.getTechnicianId() == null) {
                JOptionPane.showMessageDialog(mainFrame, "Data tidak lengkap. Pastikan pelanggan, kendaraan, dan teknisi sudah dipilih.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            boolean success = workOrderDAO.saveWorkOrderDetails(newWorkOrder, items, new ArrayList<>(), true);
            if (success) {
                JOptionPane.showMessageDialog(mainFrame, "Work Order baru berhasil dibuat!");
            } else {
                JOptionPane.showMessageDialog(mainFrame, "Gagal membuat Work Order.", "Database Error", JOptionPane.ERROR_MESSAGE);
            }
            performSearchAndFilter();
        }
    }

    private void showEditDialog() {

        int selectedRow = view.getWorkOrderTable().getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(mainFrame, "Pilih Work Order yang ingin diubah.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String status = (String) view.getWorkOrderTable().getValueAt(selectedRow, 5);
        if ("Completed".equalsIgnoreCase(status)) {
            JOptionPane.showMessageDialog(mainFrame, "Work Order yang sudah 'Completed' tidak dapat diubah.", "Aksi Ditolak", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String woId = (String) view.getWorkOrderTable().getValueAt(selectedRow, 0);
        WorkOrder woToEdit = workOrderDAO.getWorkOrderById(woId);

        List<WorkOrderItem> originalItems = new ArrayList<>();
        originalItems.addAll(workOrderDAO.getServicesForWorkOrder(woId));
        originalItems.addAll(workOrderDAO.getPartsForWorkOrder(woId));

        Map<String, String> customers = customerDAO.getAllCustomersAsMap();
        Map<String, String> technicians = technicianDAO.getAllTechniciansAsMap();
        Map<String, String> serviceCategories = serviceCategoryDAO.getAllCategoriesAsMap();
        Map<String, String> partCategories = partCategoryDAO.getAllCategoriesAsMap();

        WorkOrderDialog dialog = new WorkOrderDialog(mainFrame, "Edit Work Order", woToEdit, originalItems, customers, technicians, serviceCategories, partCategories);
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            WorkOrder updatedWorkOrder = dialog.getWorkOrderData();
            List<WorkOrderItem> newItems = dialog.getWorkOrderItems();
            boolean success = workOrderDAO.saveWorkOrderDetails(updatedWorkOrder, newItems, originalItems, false);
            if (success) {
                JOptionPane.showMessageDialog(mainFrame, "Work Order berhasil diupdate!");
            } else {
                JOptionPane.showMessageDialog(mainFrame, "Gagal mengupdate Work Order.", "Database Error", JOptionPane.ERROR_MESSAGE);
            }
            performSearchAndFilter();
        }
    }

    private void deleteSelectedWorkOrder() {

        int selectedRow = view.getWorkOrderTable().getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(mainFrame, "Pilih Work Order yang ingin dihapus.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String status = (String) view.getWorkOrderTable().getValueAt(selectedRow, 5);
        if ("Completed".equalsIgnoreCase(status)) {
            JOptionPane.showMessageDialog(mainFrame, "Work Order yang sudah 'Completed' tidak dapat dihapus.", "Aksi Ditolak", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String woId = (String) view.getWorkOrderTable().getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(
                mainFrame,
                "Yakin ingin Menghapus Work Order ini ?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {

            boolean success = workOrderDAO.deleteWorkOrderAndReturnStock(woId);

            if (success) {
                JOptionPane.showMessageDialog(mainFrame, "Work Order berhasil dihapus.");
            } else {
                JOptionPane.showMessageDialog(mainFrame, "Gagal menghapus Work Order.", "Error", JOptionPane.ERROR_MESSAGE);
            }
            performSearchAndFilter();
        }
    }


    private String generateWorkOrderId() {
        return "WO-" + new SimpleDateFormat("yyMMdd-HHmmss").format(new Date());
    }
}