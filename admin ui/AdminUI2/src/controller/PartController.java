package controller;

import model.dao.PartCategoryDAO;
import model.dao.PartDAO;
import model.Part;
import view.MainFrame;
import view.dialog.PartDialog;
import view.PartView;

import javax.swing.*;
import java.util.List;
import java.util.Map;

public class PartController {
    private final PartView view;
    private final PartDAO partDAO;
    private final PartCategoryDAO categoryDAO;
    private final MainFrame mainFrame;

    public PartController(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        this.view = mainFrame.getPartView();
        this.partDAO = new PartDAO();
        this.categoryDAO = new PartCategoryDAO();

        loadAllPartsToView();
        initActionListeners();
    }

    private void loadAllPartsToView() {
        List<Part> parts = partDAO.getAllActiveParts();
        updateTableData(parts);
    }

    private void updateTableData(List<Part> parts) {
        Object[][] data = new Object[parts.size()][5];
        for (int i = 0; i < parts.size(); i++) {
            Part p = parts.get(i);
            data[i][0] = p.getPartId();
            data[i][1] = p.getPartName();
            data[i][2] = p.getCategoryName();
            data[i][3] = p.getPrice();
            data[i][4] = p.getStock();
        }
        view.setTableData(data);
    }

    private void initActionListeners() {
        view.getSearchButton().addActionListener(e -> performSearch());
        view.getAddButton().addActionListener(e -> showAddDialog());
        view.getEditButton().addActionListener(e -> showEditDialog());
        view.getDeleteButton().addActionListener(e -> deleteSelectedPart());

    }

    private void performSearch() {
        String searchTerm = view.getSearchField().getText().trim();
        if (searchTerm.isEmpty()) {
            loadAllPartsToView();
        } else {
            updateTableData(partDAO.searchPartsByName(searchTerm));
        }
    }

    private void showAddDialog() {
        Map<String, String> categories = categoryDAO.getAllCategoriesAsMap();
        PartDialog dialog = new PartDialog(mainFrame, "Add New Part", categories, null);

        String newPartId = partDAO.generateNextId();
        dialog.setPartId(newPartId);

        dialog.setVisible(true);

        if (dialog.isSaved()) {
            Part newPart = dialog.getPartData();
            partDAO.addPart(newPart);
            loadAllPartsToView();
        }
    }

    private void showEditDialog() {
        int selectedRow = view.getPartTable().getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(mainFrame, "Pilih suku cadang yang ingin diubah.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String partId = (String) view.getPartTable().getValueAt(selectedRow, 0);
        Part partToEdit = partDAO.getPartById(partId);
        Map<String, String> categories = categoryDAO.getAllCategoriesAsMap();

        PartDialog dialog = new PartDialog(mainFrame, "Edit Part", categories, partToEdit);
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            Part updatedPart = dialog.getPartData();
            partDAO.updatePart(updatedPart);
            loadAllPartsToView();
        }
    }

    private void deleteSelectedPart() {
        int selectedRow = view.getPartTable().getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(mainFrame, "Pilih suku cadang yang ingin dihapus.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String partId = (String) view.getPartTable().getValueAt(selectedRow, 0);
        String partName = (String) view.getPartTable().getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(
                mainFrame,
                "Apakah Anda yakin ingin menghapus suku cadang '" + partName + "'?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            partDAO.deletePart(partId);
            loadAllPartsToView();
        }
    }
}