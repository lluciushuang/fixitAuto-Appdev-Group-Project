package controller;

import model.dao.TechnicianDAO;
import model.Technician;
import view.MainFrame;
import view.dialog.TechnicianDialog;
import view.TechnicianView;

import javax.swing.*;
import java.util.List;

public class TechnicianController {

    private final TechnicianView view;
    private final TechnicianDAO dao;
    private final MainFrame mainFrame;

    public TechnicianController(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        this.view = mainFrame.getTechnicianView();
        this.dao = new TechnicianDAO();

        loadAllTechniciansToView();
        initActionListeners();
    }

    private void loadAllTechniciansToView() {
        List<Technician> technicians = dao.getAllActiveTechnicians();
        updateTableData(technicians);
    }

    private void updateTableData(List<Technician> technicians) {
        Object[][] data = new Object[technicians.size()][3];
        for (int i = 0; i < technicians.size(); i++) {
            Technician t = technicians.get(i);
            data[i][0] = t.getTechnicianId();
            data[i][1] = t.getName();
            data[i][2] = t.getSpecialization();
        }
        view.setTableData(data);
    }

    private void initActionListeners() {

        view.getSearchButton().addActionListener(e -> performSearch());
        view.getAddButton().addActionListener(e -> showAddDialog());
        view.getEditButton().addActionListener(e -> showEditDialog());
        view.getDeleteButton().addActionListener(e -> deleteSelectedTechnician());
    }

    private void performSearch() {
        String searchTerm = view.getSearchField().getText().trim();
        if (searchTerm.isEmpty()) {
            loadAllTechniciansToView();
        } else {
            updateTableData(dao.searchTechniciansByName(searchTerm));
        }
    }

    private void showAddDialog() {
        TechnicianDialog dialog = new TechnicianDialog(mainFrame, "Add New Technician", null);

        String newTechId = dao.generateNextId();
        dialog.setTechnicianId(newTechId);

        dialog.setVisible(true);
        if (dialog.isSaved()) {
            Technician newTech = dialog.getTechnicianData();
            dao.addTechnician(newTech);
            loadAllTechniciansToView();
        }
    }

    private void showEditDialog() {
        int selectedRow = view.getTechnicianTable().getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(mainFrame, "Pilih teknisi yang ingin diubah.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String techId = (String) view.getTechnicianTable().getValueAt(selectedRow, 0);
        Technician techToEdit = dao.getTechnicianById(techId);

        TechnicianDialog dialog = new TechnicianDialog(mainFrame, "Edit Technician", techToEdit);
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            Technician updatedTech = dialog.getTechnicianData();
            dao.updateTechnician(updatedTech);
            loadAllTechniciansToView();
        }
    }

    private void deleteSelectedTechnician() {
        int selectedRow = view.getTechnicianTable().getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(mainFrame, "Pilih teknisi yang ingin dihapus.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String techId = (String) view.getTechnicianTable().getValueAt(selectedRow, 0);
        String techName = (String) view.getTechnicianTable().getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(
                mainFrame,
                "Apakah Anda yakin ingin menghapus teknisi '" + techName + "'?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            dao.deleteTechnician(techId);
            loadAllTechniciansToView();
        }
    }
}