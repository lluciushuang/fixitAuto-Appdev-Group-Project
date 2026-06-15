package view;

import controller.DashboardController;
import model.WorkOrder;
import javax.swing.*;
import javax.swing.table.TableCellEditor;
import java.awt.*;

public class ActionPanelEditor extends AbstractCellEditor implements TableCellEditor {
    private final view.action.ActionPanel panel = new view.action.ActionPanel();
    private transient WorkOrder currentWorkOrder;

    public ActionPanelEditor(DashboardController controller) {
        panel.detailButton.addActionListener(e -> {
            fireEditingStopped();
            controller.showWorkOrderDetails(currentWorkOrder.id);
        });

        panel.editButton.addActionListener(e -> {
            fireEditingStopped();
            controller.handleEditWorkOrder(currentWorkOrder);
        });

        panel.cancelButton.addActionListener(e -> {
            fireEditingStopped();
            controller.handleCancelWorkOrder(currentWorkOrder.id);
        });
    }

    @Override
    public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
        currentWorkOrder = (WorkOrder) value;
        panel.initButtons(currentWorkOrder);
        panel.setBackground(table.getSelectionBackground());
        return panel;
    }

    @Override
    public Object getCellEditorValue() {
        return currentWorkOrder;
    }
}
