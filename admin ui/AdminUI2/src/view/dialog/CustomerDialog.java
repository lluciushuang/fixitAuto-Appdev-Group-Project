package view.dialog;

import model.Customer;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Map;
import java.util.Objects;

public class CustomerDialog extends JDialog {

    private final JTextField idField, nameField, phoneField, emailField;
    private final JComboBox<String> typeComboBox;
    private final JComboBox<String> priceLevelComboBox;
    private final JButton saveButton, cancelButton;

    private final Map<String, String> priceLevelMap;
    private boolean isSaved = false;

    public CustomerDialog(Frame owner, String title, Map<String, String> priceLevels, Customer customerToEdit) {
        super(owner, title, true);
        this.priceLevelMap = priceLevels;


        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));


        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        idField = new JTextField(20);
        nameField = new JTextField();
        phoneField = new JTextField();
        emailField = new JTextField();
        typeComboBox = new JComboBox<>(new String[]{"Individual", "Corporate"});
        priceLevelComboBox = new JComboBox<>(priceLevels.values().toArray(new String[0]));

        formPanel.add(createLabeledFieldPanel("Customer ID:", idField));
        formPanel.add(createLabeledFieldPanel("Name:", nameField));
        formPanel.add(createLabeledFieldPanel("Phone:", phoneField));
        formPanel.add(createLabeledFieldPanel("Email:", emailField));
        formPanel.add(createLabeledFieldPanel("Type:", typeComboBox));
        formPanel.add(createLabeledFieldPanel("Price Level:", priceLevelComboBox));

        // Tombol Save & Cancel
        saveButton = new JButton("Save");
        cancelButton = new JButton("Cancel");
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        // bagian tengah mainPanel
        mainPanel.add(formPanel, BorderLayout.CENTER);
        // bagian selatan mainPanel
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Jika mode edit, isi semua field dengan data yang ada
        if (customerToEdit != null) {
            idField.setText(customerToEdit.getCustomerId());
            idField.setEditable(false);
            nameField.setText(customerToEdit.getName());
            phoneField.setText(customerToEdit.getPhone());
            emailField.setText(customerToEdit.getEmail());
            typeComboBox.setSelectedItem(customerToEdit.getType());

            // Pilih item di dropdown
            String priceLevelName = priceLevelMap.get(customerToEdit.getPriceLevelId());
            priceLevelComboBox.setSelectedItem(priceLevelName);
        } else {

            idField.setEditable(false);
        }

        // Action listeners untuk tombol
        saveButton.addActionListener(e -> {
            isSaved = true;
            setVisible(false);
        });
        cancelButton.addActionListener(e -> setVisible(false));

        add(mainPanel);
        pack();
        setLocationRelativeTo(owner);
    }

    private JPanel createLabeledFieldPanel(String labelText, JComponent component) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        JLabel label = new JLabel(labelText);
        label.setPreferredSize(new Dimension(100, label.getPreferredSize().height));
        panel.add(label);
        panel.add(component);
        component.setPreferredSize(new Dimension(200, component.getPreferredSize().height));
        return panel;
    }

    public boolean isSaved() {
        return isSaved;
    }

    public Customer getCustomerData() {
        Customer customer = new Customer();
        customer.setCustomerId(idField.getText());
        customer.setName(nameField.getText());
        customer.setPhone(phoneField.getText());
        customer.setEmail(emailField.getText());
        customer.setType((String) typeComboBox.getSelectedItem());

        // Cari ID price level berdasarkan nama yang dipilih di dropdown
        String selectedLevelName = (String) priceLevelComboBox.getSelectedItem();
        for (Map.Entry<String, String> entry : priceLevelMap.entrySet()) {
            if (Objects.equals(selectedLevelName, entry.getValue())) {
                customer.setPriceLevelId(entry.getKey());
                break;
            }
        }
        return customer;
    }

    public void setCustomerId(String id) {
        idField.setText(id);
        idField.setEditable(false);
    }
}