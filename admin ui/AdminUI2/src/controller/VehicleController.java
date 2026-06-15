package controller;

import model.dao.CustomerDAO;
import model.dao.VehicleDAO;
import model.Vehicle;
import view.MainFrame;
import view.dialog.VehicleDialog;
import view.VehicleView;

import javax.swing.*;
import java.util.List;
import java.util.Map;

public class VehicleController {

    private final VehicleView view;
    private final VehicleDAO vehicleDAO;
    private final CustomerDAO customerDAO;
    private final MainFrame mainFrame;

    public VehicleController(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        this.view = mainFrame.getVehicleView();
        this.vehicleDAO = new VehicleDAO();
        this.customerDAO = new CustomerDAO();

        loadAllVehiclesToView();
        initActionListeners();
    }

    private void loadAllVehiclesToView() {
        updateTableData(vehicleDAO.getAllActiveVehicles());
    }

    private void updateTableData(List<Vehicle> vehicles) {
        Object[][] data = new Object[vehicles.size()][6];
        for (int i = 0; i < vehicles.size(); i++) {
            Vehicle v = vehicles.get(i);
            data[i][0] = v.getVehicleId();
            data[i][1] = v.getPlateNumber();
            data[i][2] = v.getCustomerName();
            data[i][3] = v.getBrand();
            data[i][4] = v.getModel();
            data[i][5] = v.getYear();
        }
        view.setTableData(data);
    }

    private void initActionListeners() {
        view.getSearchButton().addActionListener(e -> performSearch());
        view.getAddButton().addActionListener(e -> showAddDialog());
        view.getEditButton().addActionListener(e -> showEditDialog());
        view.getDeleteButton().addActionListener(e -> deleteSelectedVehicle());

    }

    private void performSearch() {
        String searchTerm = view.getSearchField().getText().trim();
        if (searchTerm.isEmpty()) {
            loadAllVehiclesToView();
        } else {
            updateTableData(vehicleDAO.searchVehiclesByPlate(searchTerm));
        }
    }

    private void showAddDialog() {
        Map<String, String> customers = customerDAO.getAllCustomersAsMap();
        if (customers.isEmpty()) {
            JOptionPane.showMessageDialog(mainFrame, "Tidak ada data pelanggan. Harap tambahkan pelanggan terlebih dahulu.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        VehicleDialog dialog = new VehicleDialog(mainFrame, "Add New Vehicle", customers, null);

        String newVehicleId = vehicleDAO.generateNextId();
        dialog.setVehicleId(newVehicleId);

        dialog.setVisible(true);

        if (dialog.isSaved()) {
            Vehicle newVehicle = dialog.getVehicleData();
            vehicleDAO.addVehicle(newVehicle);
            loadAllVehiclesToView();
        }
    }

    private void showEditDialog() {
        int selectedRow = view.getVehicleTable().getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(mainFrame, "Pilih kendaraan yang ingin diubah.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String vehicleId = (String) view.getVehicleTable().getValueAt(selectedRow, 0);
        Vehicle vehicleToEdit = vehicleDAO.getVehicleById(vehicleId);
        Map<String, String> customers = customerDAO.getAllCustomersAsMap();
        VehicleDialog dialog = new VehicleDialog(mainFrame, "Edit Vehicle", customers, vehicleToEdit);
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            Vehicle updatedVehicle = dialog.getVehicleData();
            vehicleDAO.updateVehicle(updatedVehicle);
            loadAllVehiclesToView();
        }
    }

    private void deleteSelectedVehicle() {
        int selectedRow = view.getVehicleTable().getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(mainFrame, "Pilih kendaraan yang ingin dihapus.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String vehicleId = (String) view.getVehicleTable().getValueAt(selectedRow, 0);
        String plateNumber = (String) view.getVehicleTable().getValueAt(selectedRow, 1);
        int confirm = JOptionPane.showConfirmDialog(
                mainFrame,
                "Apakah Anda yakin ingin menghapus kendaraan dengan plat nomor " + plateNumber + "?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            vehicleDAO.deleteVehicle(vehicleId);
            loadAllVehiclesToView();
        }
    }
}