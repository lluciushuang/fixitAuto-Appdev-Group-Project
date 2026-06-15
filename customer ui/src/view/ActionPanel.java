package view.action;

import model.WorkOrder;
import javax.swing.*;
import java.awt.*;

public class ActionPanel extends JPanel {
    public JButton detailButton = new JButton("Detail");
    public JButton editButton = new JButton("Edit");
    public JButton cancelButton = new JButton("Batalkan");

    public ActionPanel() {
        setLayout(new FlowLayout(FlowLayout.CENTER, 5, 2));
        setOpaque(true);

        detailButton.setForeground(Color.BLACK);
        editButton.setForeground(Color.BLACK);

        cancelButton.setBackground(new Color(231, 76, 60));
        cancelButton.setForeground(Color.WHITE);

        add(detailButton);
        add(editButton);
        add(cancelButton);
    }

    public void initButtons(WorkOrder wo) {
        boolean isPending = "pending".equalsIgnoreCase(wo.status);
        editButton.setVisible(isPending);
        cancelButton.setVisible(isPending);
    }
}
