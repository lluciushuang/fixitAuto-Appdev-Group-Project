package view;

import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;

public class TimestampClockPanel extends JPanel {
    private JLabel timeLabel;
    public TimestampClockPanel() {
        setOpaque(false);
        timeLabel = new JLabel();
        timeLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        timeLabel.setForeground(Color.WHITE);
        add(timeLabel);
        Timer timer = new Timer(1000, e -> updateTime());
        timer.start();
        updateTime();
    }
    private void updateTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, HH:mm:ss");
        sdf.setTimeZone(java.util.TimeZone.getTimeZone("Asia/Jakarta"));
        timeLabel.setText(sdf.format(new java.util.Date()));
    }
}
