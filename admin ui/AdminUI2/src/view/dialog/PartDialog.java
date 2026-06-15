package view.dialog;

import model.Part;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.util.Map;
import java.util.Objects;

public class PartDialog extends JDialog {
    private final JTextField idField, nameField;
    private final JSpinner priceSpinner, stockSpinner;
    private final JComboBox<String> categoryComboBox;
    private final JButton saveButton, cancelButton;
    private final Map<String, String> categoryMap;
    private boolean isSaved = false;

    public PartDialog(Frame owner, String title, Map<String, String> categories, Part partToEdit) {
        super(owner, title, true);
        this.categoryMap = categories;

        setLayout(new BorderLayout());
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        idField = new JTextField(20);
        nameField = new JTextField();
        priceSpinner = new JSpinner(new SpinnerNumberModel(10000.0, 0.0, 100000000.0, 5000.0));
        stockSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 10000, 1));
        categoryComboBox = new JComboBox<>(categories.values().toArray(new String[0]));

        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.EAST;
        panel.add(new JLabel("Part ID:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        panel.add(idField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; panel.add(new JLabel("Part Name:"), gbc);
        gbc.gridx = 1; panel.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; panel.add(new JLabel("Category:"), gbc);
        gbc.gridx = 1; panel.add(categoryComboBox, gbc);

        gbc.gridx = 0; gbc.gridy = 3; panel.add(new JLabel("Price:"), gbc);
        gbc.gridx = 1; panel.add(priceSpinner, gbc);

        gbc.gridx = 0; gbc.gridy = 4; panel.add(new JLabel("Stock:"), gbc);
        gbc.gridx = 1; panel.add(stockSpinner, gbc);

        saveButton = new JButton("Save");
        cancelButton = new JButton("Cancel");
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        // Logic for edit or add mode
        if (partToEdit != null) {
            idField.setText(partToEdit.getPartId());
            idField.setEditable(false); // Disable ID editing in edit mode
            nameField.setText(partToEdit.getPartName());
            priceSpinner.setValue(partToEdit.getPrice().doubleValue());
            stockSpinner.setValue(partToEdit.getStock());
            categoryComboBox.setSelectedItem(categoryMap.get(partToEdit.getCategoryId()));
        } else {
            idField.setEditable(false);
        }


        saveButton.addActionListener(e -> { isSaved = true; setVisible(false); });
        cancelButton.addActionListener(e -> setVisible(false));

        add(panel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(owner);
    }

    public boolean isSaved() { return isSaved; }

    public Part getPartData() {
        Part part = new Part();
        part.setPartId(idField.getText());
        part.setPartName(nameField.getText());
        part.setPrice(BigDecimal.valueOf((Double) priceSpinner.getValue()));
        part.setStock((Integer) stockSpinner.getValue());

        String selectedCatName = (String) categoryComboBox.getSelectedItem();
        for (Map.Entry<String, String> entry : categoryMap.entrySet()) {
            if (Objects.equals(selectedCatName, entry.getValue())) {
                part.setCategoryId(entry.getKey());
                break;
            }
        }
        return part;
    }

    // New method to set the generated ID from the controller
    public void setPartId(String id) {
        idField.setText(id);
        idField.setEditable(false); // Make it non-editable once set
    }
}