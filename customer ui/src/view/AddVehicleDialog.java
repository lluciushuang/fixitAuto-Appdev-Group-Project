package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class AddVehicleDialog extends JDialog {
    private JTextField plateField, brandField, modelField, yearField;
    private JButton saveButton, cancelButton;
    private boolean saved = false;

    public AddVehicleDialog(Frame owner) {
        super(owner, "Tambah Kendaraan Baru", true);
        setSize(400, 300);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(10,10));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(new EmptyBorder(20,20,20,20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5,5,5,5);
        gbc.anchor = GridBagConstraints.WEST;

        plateField = new JTextField(15);
        brandField = new JTextField(15);
        modelField = new JTextField(15);
        yearField = new JTextField(15);

        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(new JLabel("No. Polisi:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; formPanel.add(plateField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; formPanel.add(new JLabel("Merek:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1; formPanel.add(brandField, gbc);
        gbc.gridx = 0; gbc.gridy = 2; formPanel.add(new JLabel("Model:"), gbc);
        gbc.gridx = 1; gbc.gridy = 2; formPanel.add(modelField, gbc);
        gbc.gridx = 0; gbc.gridy = 3; formPanel.add(new JLabel("Tahun:"), gbc);
        gbc.gridx = 1; gbc.gridy = 3; formPanel.add(yearField, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        saveButton = new JButton("Simpan");
        cancelButton = new JButton("Batal");
        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);

        cancelButton.addActionListener(e -> dispose());
        saveButton.addActionListener(e -> {
            if (getPlateNumber().isEmpty() || getBrand().isEmpty() || getModel().isEmpty() || getYear() == 0) {
                JOptionPane.showMessageDialog(this, "Semua field harus diisi dengan benar.", "Input Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            saved = true;
            dispose();
        });

        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    public boolean isSaved() { return saved; }
    public String getPlateNumber() { return plateField.getText().trim(); }
    public String getBrand() { return brandField.getText().trim(); }
    public String getModel() { return modelField.getText().trim(); }
    public int getYear() {
        try {
            return Integer.parseInt(yearField.getText().trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
