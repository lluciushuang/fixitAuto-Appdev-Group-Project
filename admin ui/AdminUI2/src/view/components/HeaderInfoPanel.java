package view.components;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class HeaderInfoPanel extends JPanel {

    public HeaderInfoPanel() {

        // Dashboard
        setLayout(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        setOpaque(false);

        JLabel adminLabel = new JLabel("Welcome, Admin");
        adminLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        adminLabel.setForeground(Color.BLACK);

        JLabel clockLabel = new JLabel();
        clockLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        clockLabel.setForeground(Color.BLACK);


        // 10 June 2025, 18:00:36
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy, HH:mm:ss", new Locale("en", "US"));


        Timer timer = new Timer(1000, e -> {
            clockLabel.setText(LocalDateTime.now().format(formatter));
        });
        timer.setInitialDelay(0);
        timer.start();

        add(adminLabel);
        add(clockLabel);
    }
}