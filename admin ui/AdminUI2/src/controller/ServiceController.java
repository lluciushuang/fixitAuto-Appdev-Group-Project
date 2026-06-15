package controller;

import model.dao.ServiceCategoryDAO;
import model.dao.ServiceDAO;
import model.Service;
import view.MainFrame;
import view.dialog.ServiceDialog;
import view.ServiceView;

import javax.swing.*;
import java.util.List;
import java.util.Map;

public class ServiceController {
    private final ServiceView view;
    private final ServiceDAO serviceDAO;
    private final ServiceCategoryDAO categoryDAO;
    private final MainFrame mainFrame;

    public ServiceController(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        this.view = mainFrame.getServiceView();
        this.serviceDAO = new ServiceDAO();
        this.categoryDAO = new ServiceCategoryDAO();

        loadAllServicesToView();
        initActionListeners();
    }

    private void loadAllServicesToView() {
        updateTableData(serviceDAO.getAllActiveServices());
    }

    private void updateTableData(List<Service> services) {
        Object[][] data = new Object[services.size()][4];
        for (int i = 0; i < services.size(); i++) {
            Service s = services.get(i);
            data[i][0] = s.getServiceId();
            data[i][1] = s.getName();
            data[i][2] = s.getCategoryName();
            data[i][3] = s.getBasePrice();
        }
        view.setTableData(data);
    }

    private void initActionListeners() {
        view.getSearchButton().addActionListener(e -> performSearch());
        view.getAddButton().addActionListener(e -> showAddDialog());
        view.getEditButton().addActionListener(e -> showEditDialog());
        view.getDeleteButton().addActionListener(e -> deleteSelectedService());

    }

    private void performSearch() {
        String searchTerm = view.getSearchField().getText().trim();
        if (searchTerm.isEmpty()) {
            loadAllServicesToView();
        } else {
            updateTableData(serviceDAO.searchServicesByName(searchTerm));
        }
    }

    private void showAddDialog() {
        Map<String, String> categories = categoryDAO.getAllCategoriesAsMap();
        ServiceDialog dialog = new ServiceDialog(mainFrame, "Add New Service", categories, null);

        String newServiceId = serviceDAO.generateNextId();
        dialog.setServiceId(newServiceId);

        dialog.setVisible(true);

        if (dialog.isSaved()) {
            Service newService = dialog.getServiceData();
            serviceDAO.addService(newService);
            loadAllServicesToView();
        }
    }

    private void showEditDialog() {
        int selectedRow = view.getServiceTable().getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(mainFrame, "Pilih layanan yang ingin diubah.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String serviceId = (String) view.getServiceTable().getValueAt(selectedRow, 0);
        Service serviceToEdit = serviceDAO.getServiceById(serviceId);
        Map<String, String> categories = categoryDAO.getAllCategoriesAsMap();

        ServiceDialog dialog = new ServiceDialog(mainFrame, "Edit Service", categories, serviceToEdit);
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            Service updatedService = dialog.getServiceData();
            serviceDAO.updateService(updatedService);
            loadAllServicesToView();
        }
    }

    private void deleteSelectedService() {
        int selectedRow = view.getServiceTable().getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(mainFrame, "Pilih layanan yang ingin dihapus.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String serviceId = (String) view.getServiceTable().getValueAt(selectedRow, 0);
        String serviceName = (String) view.getServiceTable().getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(mainFrame, "Yakin ingin menghapus layanan '" + serviceName + "'?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            serviceDAO.deleteService(serviceId);
            loadAllServicesToView();
        }
    }
}