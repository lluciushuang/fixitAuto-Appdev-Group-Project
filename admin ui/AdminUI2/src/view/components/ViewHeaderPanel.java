package view.components;

import javax.swing.*;
import java.awt.*;

public class ViewHeaderPanel extends JPanel {


    public ViewHeaderPanel(String title) {


        setLayout(new BorderLayout());
        setOpaque(false);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(37, 43, 53));

        HeaderInfoPanel headerInfoPanel = new HeaderInfoPanel();

        add(titleLabel, BorderLayout.WEST);
        add(headerInfoPanel, BorderLayout.EAST);
    }
}