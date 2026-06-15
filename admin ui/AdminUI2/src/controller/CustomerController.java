package controller;

import model.dao.CustomerDAO;
import model.Customer;
import model.dao.PriceLevelDAO;
import view.dialog.CustomerDialog;
import view.CustomerView;
import view.MainFrame;

import java.util.List;
import java.util.Map;
import javax.swing.*;

public class CustomerController {

    private CustomerView view;
    private CustomerDAO customerDAO;
    private PriceLevelDAO priceLevelDAO;
    private MainFrame mainFrame;

    public CustomerController(MainFrame mainFrame) {

        this.mainFrame = mainFrame;
        this.view = mainFrame.getCustomerView();
        this.customerDAO = new CustomerDAO();
        this.priceLevelDAO = new PriceLevelDAO();

        loadCustomersToView();
        initActionListeners();
    }

    private void loadCustomersToView() {
        List<Customer> customers = customerDAO.getAllActiveCustomers();
        updateTableData(customers);
    }

    private void updateTableData(List<Customer> customers) {
        Object[][] data = new Object[customers.size()][5];
        for (int i = 0; i < customers.size(); i++) {
            Customer c = customers.get(i);
            data[i][0] = c.getCustomerId();
            data[i][1] = c.getName();
            data[i][2] = c.getPhone();
            data[i][3] = c.getEmail();
            data[i][4] = c.getType();
        }
        view.setTableData(data);
    }

    private void initActionListeners() {
        view.getAddButton().addActionListener(e -> showAddDialog());
        view.getEditButton().addActionListener(e -> showEditDialog());
        view.getDeleteButton().addActionListener(e -> deleteSelectedCustomer());
        view.getSearchButton().addActionListener(e -> performSearch());

    }


    private void performSearch() {
        String searchTerm = view.getSearchField().getText().trim();

        if (searchTerm.isEmpty()) {
            loadCustomersToView();
        } else {
            List<Customer> searchResult = customerDAO.searchCustomersByName(searchTerm);
            updateTableData(searchResult);
        }
    }

    private void showAddDialog() {
        Map<String, String> priceLevels = priceLevelDAO.getAllActivePriceLevels();


        String newCustomerId = customerDAO.generateNextId();

        CustomerDialog dialog = new CustomerDialog(mainFrame, "Add New Customer", priceLevels, null);

        dialog.setCustomerId(newCustomerId);
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            Customer newCustomer = dialog.getCustomerData();
            // ID sudah di-set dari form, tidak perlu generate lagi di sini
            customerDAO.addCustomer(newCustomer);
            loadCustomersToView();
        }
    }

    private void showEditDialog() {
        int selectedRow = view.getCustomerTable().getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(mainFrame, "Pilih pelanggan yang ingin diubah.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String customerId = (String) view.getCustomerTable().getValueAt(selectedRow, 0);
        Customer customerToEdit = customerDAO.getCustomerById(customerId);

        Map<String, String> priceLevels = priceLevelDAO.getAllActivePriceLevels();

        CustomerDialog dialog = new CustomerDialog(mainFrame, "Edit Customer", priceLevels, customerToEdit);
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            Customer updatedCustomer = dialog.getCustomerData();
            customerDAO.updateCustomer(updatedCustomer);
            loadCustomersToView();
        }
    }

    private void deleteSelectedCustomer() {
        int selectedRow = view.getCustomerTable().getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(mainFrame, "Pilih pelanggan yang ingin dihapus.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String customerId = (String) view.getCustomerTable().getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(mainFrame, "Apakah Anda yakin ingin menghapus pelanggan " + customerId + "?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            customerDAO.deleteCustomer(customerId);
            loadCustomersToView();
        }
    }
}