package view;

import model.Vehicle;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class VehicleCardPanel extends JPanel {
    public VehicleCardPanel(Vehicle vehicle) {
        setLayout(new BorderLayout(10,10));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220,220,220), 1, true),
                new EmptyBorder(15, 15, 15, 15)
        ));
        setPreferredSize(new Dimension(250, 150));

        JLabel iconLabel = new JLabel("🚗");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        iconLabel.setVerticalAlignment(JLabel.CENTER);

        JPanel detailsPanel = new JPanel();
        detailsPanel.setOpaque(false);
        detailsPanel.setLayout(new BoxLayout(detailsPanel, BoxLayout.Y_AXIS));

        JLabel plateLabel = new JLabel(vehicle.plateNumber);
        plateLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JLabel brandModelLabel = new JLabel(vehicle.brand + " " + vehicle.model);
        brandModelLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JLabel yearLabel = new JLabel("Tahun: " + vehicle.year);
        yearLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        yearLabel.setForeground(Color.GRAY);

        detailsPanel.add(plateLabel);
        detailsPanel.add(brandModelLabel);
        detailsPanel.add(Box.createVerticalStrut(10));
        detailsPanel.add(yearLabel);

        add(iconLabel, BorderLayout.WEST);
        add(detailsPanel, BorderLayout.CENTER);
    }
}
