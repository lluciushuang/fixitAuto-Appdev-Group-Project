package view;

import model.WorkOrder;
import model.WorkOrderItem;
import model.Vehicle;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class NotificationService {
    public static void showServiceReminderNotification(List<Vehicle> vehicles, JFrame owner) {
        if (!SystemTray.isSupported()) {
            showFallbackNotification(vehicles, owner);
            return;
        }
        SystemTray tray = SystemTray.getSystemTray();
        Image image = createTrayIconImage("reminder");
        PopupMenu popup = new PopupMenu();
        MenuItem infoItem = new MenuItem("Lihat Detail");
        MenuItem exitItem = new MenuItem("Tutup Notifikasi");
        popup.add(infoItem);
        popup.add(exitItem);

        String title = "Pengingat Servis Berkala";
        StringBuilder message = new StringBuilder("Saatnya servis untuk kendaraan berikut:\n");
        for (Vehicle v : vehicles) {
            message.append("• ").append(v.brand).append(" ").append(v.model).append(" (").append(v.plateNumber).append(")\n");
        }
        final String fullMessage = message.toString();

        TrayIcon trayIcon = new TrayIcon(image, "FixIt Auto Notification", popup);
        trayIcon.setImageAutoSize(true);

        ActionListener showMessageListener = e -> SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(owner, fullMessage, title, JOptionPane.INFORMATION_MESSAGE);
            tray.remove(trayIcon);
        });

        trayIcon.addActionListener(showMessageListener);
        infoItem.addActionListener(showMessageListener);
        exitItem.addActionListener(e -> tray.remove(trayIcon));

        try {
            tray.add(trayIcon);
            trayIcon.displayMessage(title, fullMessage, TrayIcon.MessageType.INFO);
            new Timer(20000, e -> {
                tray.remove(trayIcon);
                ((Timer)e.getSource()).stop();
            }).start();
        } catch (AWTException e) {
            showFallbackNotification(vehicles, owner);
            e.printStackTrace();
        }
    }

    private static void showFallbackNotification(List<Vehicle> vehicles, JFrame owner) {
        StringBuilder message = new StringBuilder("Saatnya servis untuk kendaraan berikut:\n");
        for (Vehicle v : vehicles) {
            message.append("• ").append(v.brand).append(" ").append(v.model).append(" (").append(v.plateNumber).append(")\n");
        }
        JOptionPane.showMessageDialog(owner, message.toString(), "Pengingat Servis Berkala", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void showWorkOrderCompleteNotification(WorkOrder workOrder, List<WorkOrderItem> items, JFrame owner) {
        if (!SystemTray.isSupported()) {
            showDetailsPopup(workOrder, items, owner);
            return;
        }

        SystemTray tray = SystemTray.getSystemTray();
        Image image = createTrayIconImage("complete");

        PopupMenu popup = new PopupMenu();
        MenuItem infoItem = new MenuItem("Lihat Detail Servis");
        MenuItem exitItem = new MenuItem("Tutup");
        popup.add(infoItem);
        popup.add(exitItem);

        String title = "Servis Telah Selesai";
        String message = "Pekerjaan untuk kendaraan " + workOrder.vehiclePlateNumber + " telah selesai.";

        final TrayIcon trayIcon = new TrayIcon(image, "FixIt Auto Notification", popup);
        trayIcon.setImageAutoSize(true);

        ActionListener showDetailsListener = e -> {
            SwingUtilities.invokeLater(() -> {
                showDetailsPopup(workOrder, items, owner);
            });
            tray.remove(trayIcon);
        };

        trayIcon.addActionListener(showDetailsListener);
        infoItem.addActionListener(showDetailsListener);
        exitItem.addActionListener(e -> tray.remove(trayIcon));

        try {
            tray.add(trayIcon);
            trayIcon.displayMessage(title, message, TrayIcon.MessageType.INFO);
            new Timer(20000, e -> {
                tray.remove(trayIcon);
                ((Timer)e.getSource()).stop();
            }).start();
        } catch (AWTException e) {
            showDetailsPopup(workOrder, items, owner);
            e.printStackTrace();
        }
    }

    public static void showDetailsPopup(WorkOrder workOrder, List<WorkOrderItem> items, Component parent) {
        if (items.isEmpty()) {
            JOptionPane.showMessageDialog(parent, "Tidak ada detail servis atau suku cadang untuk order ini.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JTextArea detailsArea = new JTextArea(15, 50);
        detailsArea.setEditable(false);
        detailsArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        detailsArea.setBackground(new Color(248, 249, 250));
        detailsArea.setBorder(new EmptyBorder(10, 10, 10, 10));

        StringBuilder sb = new StringBuilder();
        sb.append(String.format(" DETAIL UNTUK WORK ORDER: %s\n", workOrder.id));
        sb.append("====================================================\n");
        sb.append(String.format(" No. Polisi : %s\n", workOrder.vehiclePlateNumber));
        sb.append(String.format(" Status     : %s\n", workOrder.status.toUpperCase()));
        sb.append("====================================================\n");
        sb.append(String.format(" %-30s %-10s %12s\n", "Deskripsi", "Jumlah", "Harga"));
        sb.append("----------------------------------------------------\n");

        double total = 0;
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

        for(WorkOrderItem item : items) {
            sb.append(String.format(" %-30.30s %-10d %12s\n", item.name, item.quantity, currencyFormat.format(item.price)));
            total += item.price * item.quantity;
        }
        sb.append("----------------------------------------------------\n");
        sb.append(String.format("%-41s %12s\n", "TOTAL", currencyFormat.format(total)));
        sb.append("====================================================\n");
        sb.append(String.format(" Keluhan: %s\n", workOrder.complaint));

        detailsArea.setText(sb.toString());

        JScrollPane scrollPane = new JScrollPane(detailsArea);
        JOptionPane.showMessageDialog(parent, scrollPane, "Detail Servis Selesai", JOptionPane.INFORMATION_MESSAGE);
    }

    private static Image createTrayIconImage(String type) {
        BufferedImage image = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = image.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setComposite(AlphaComposite.Clear);
        g2d.fillRect(0, 0, 32, 32);
        g2d.setComposite(AlphaComposite.SrcOver);
        g2d.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        if ("reminder".equals(type)) {
            g2d.setColor(new Color(230, 126, 34)); // Orange
            g2d.drawOval(6, 4, 12, 12);
            g2d.drawLine(15, 15, 26, 26);
            g2d.fillRect(22, 22, 8, 8);
        } else { // "complete"
            g2d.setColor(new Color(39, 174, 96)); // Green
            g2d.drawLine(6, 16, 14, 24);
            g2d.drawLine(14, 24, 26, 8);
        }

        g2d.dispose();
        return image;
    }
}
