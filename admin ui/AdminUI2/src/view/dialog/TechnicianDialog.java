package view.dialog;

import model.Technician;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class TechnicianDialog extends JDialog {
    private final JTextField idField, nameField, specializationField;
    private final JButton saveButton, cancelButton;
    private boolean isSaved = false;

    public TechnicianDialog(Frame owner, String title, Technician techToEdit) {
        super(owner, title, true);
        setLayout(new BorderLayout());

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        idField = new JTextField(20);
        nameField = new JTextField();
        specializationField = new JTextField();

        gbc.gridx = 0; gbc.gridy = 0; panel.add(new JLabel("Technician ID:"), gbc);
        gbc.gridx = 1; panel.add(idField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; panel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1; panel.add(nameField, gbc);
        gbc.gridx = 0; gbc.gridy = 2; panel.add(new JLabel("Specialization:"), gbc);
        gbc.gridx = 1; panel.add(specializationField, gbc);

        saveButton = new JButton("Save");
        cancelButton = new JButton("Cancel");
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        if (techToEdit != null) {
            idField.setText(techToEdit.getTechnicianId());
            idField.setEditable(false); // Disable ID editing in edit mode
            nameField.setText(techToEdit.getName());
            specializationField.setText(techToEdit.getSpecialization());
        } else {
            idField.setEditable(false); // Set to false so user can't modify the generated ID
        }

        saveButton.addActionListener(e -> { isSaved = true; setVisible(false); });
        cancelButton.addActionListener(e -> setVisible(false));

        add(panel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(owner);
    }

    public boolean isSaved() { return isSaved; }

    public Technician getTechnicianData() {
        Technician tech = new Technician();
        tech.setTechnicianId(idField.getText());
        tech.setName(nameField.getText());
        tech.setSpecialization(specializationField.getText());
        return tech;
    }

    public void setTechnicianId(String id) {
        idField.setText(id);
        idField.setEditable(false); // Make it non-editable once set
    }
}