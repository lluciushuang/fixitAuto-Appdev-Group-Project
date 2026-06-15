package view.dialog;

import model.Service;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.util.Map;
import java.util.Objects;

public class ServiceDialog extends JDialog {
    private final JTextField idField, nameField;
    private final JSpinner priceSpinner;
    private final JComboBox<String> categoryComboBox;
    private final JButton saveButton, cancelButton;

    private final Map<String, String> categoryMap;
    private boolean isSaved = false;

    public ServiceDialog(Frame owner, String title, Map<String, String> categories, Service serviceToEdit) {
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
        priceSpinner = new JSpinner(new SpinnerNumberModel(50000.0, 0.0, 100000000.0, 10000.0));
        categoryComboBox = new JComboBox<>(categories.values().toArray(new String[0]));

        gbc.gridx = 0; gbc.gridy = 0; panel.add(new JLabel("Service ID:"), gbc);
        gbc.gridx = 1; panel.add(idField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; panel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1; panel.add(nameField, gbc);
        gbc.gridx = 0; gbc.gridy = 2; panel.add(new JLabel("Category:"), gbc);
        gbc.gridx = 1; panel.add(categoryComboBox, gbc);
        gbc.gridx = 0; gbc.gridy = 3; panel.add(new JLabel("Base Price:"), gbc);
        gbc.gridx = 1; panel.add(priceSpinner, gbc);

        saveButton = new JButton("Save");
        cancelButton = new JButton("Cancel");
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        if (serviceToEdit != null) {
            idField.setText(serviceToEdit.getServiceId());
            idField.setEditable(false); // Disable ID editing in edit mode
            nameField.setText(serviceToEdit.getName());
            priceSpinner.setValue(serviceToEdit.getBasePrice().doubleValue());
            categoryComboBox.setSelectedItem(categoryMap.get(serviceToEdit.getCategoryId()));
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

    public Service getServiceData() {
        Service service = new Service();
        service.setServiceId(idField.getText());
        service.setName(nameField.getText());
        service.setBasePrice(BigDecimal.valueOf((Double) priceSpinner.getValue()));

        String selectedCategoryName = (String) categoryComboBox.getSelectedItem();
        for (Map.Entry<String, String> entry : categoryMap.entrySet()) {
            if (Objects.equals(selectedCategoryName, entry.getValue())) {
                service.setCategoryId(entry.getKey());
                break;
            }
        }
        return service;
    }

    public void setServiceId(String id) {
        idField.setText(id);
        idField.setEditable(false); // Make it non-editable once set
    }
}