package view;

import model.WorkOrder;
import javax.swing.*;
import javax.swing.table.TableCellRenderer;
import java.awt.*;

public class ActionPanelRenderer implements TableCellRenderer {
    private final view.action.ActionPanel panel = new view.action.ActionPanel();

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        if (value instanceof WorkOrder) {
            WorkOrder wo = (WorkOrder) value;
            panel.initButtons(wo);
            if (isSelected) {
                panel.setBackground(table.getSelectionBackground());
            } else {
                panel.setBackground(row % 2 == 0 ? UIManager.getColor("Table.background") : new Color(240, 245, 250));
            }
            return panel;
        }
        return new JLabel("");
    }
}
