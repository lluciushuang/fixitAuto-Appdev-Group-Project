package view.dialog;

import model.Vehicle;
import javax.swing.*;
import java.awt.*;
import java.util.Map;
import java.util.Objects;

public class VehicleDialog extends JDialog {

    private JTextField idField, plateField, brandField, modelField; // yearField removed as yearSpinner is better
    private JSpinner yearSpinner; // Use JSpinner for year
    private JComboBox<String> customerComboBox;
    private JButton saveButton, cancelButton;
    private final Map<String, String> customerMap;
    private boolean isSaved = false;

    public VehicleDialog(Frame owner, String title, Map<String, String> customers, Vehicle vehicleToEdit) {
        super(owner, title, true);
        this.customerMap = customers;

        setLayout(new GridLayout(7, 2, 10, 10)); // Adjusted for spinner
        idField = new JTextField();
        plateField = new JTextField();
        brandField = new JTextField();
        modelField = new JTextField();

        // Initialize JSpinner for year, typically current year +/- some range
        int currentYear = java.time.Year.now().getValue();
        yearSpinner = new JSpinner(new SpinnerNumberModel(currentYear, 1900, currentYear + 1, 1));
        JSpinner.NumberEditor yearEditor = new JSpinner.NumberEditor(yearSpinner, "#"); // Format as integer
        yearSpinner.setEditor(yearEditor);


        customerComboBox = new JComboBox<>(customers.values().toArray(new String[0]));

        add(new JLabel("Vehicle ID:")); add(idField);
        add(new JLabel("Plate Number:")); add(plateField);
        add(new JLabel("Brand:")); add(brandField);
        add(new JLabel("Model:")); add(modelField);
        add(new JLabel("Year:")); add(yearSpinner); // Use spinner here
        add(new JLabel("Owner:")); add(customerComboBox);

        saveButton = new JButton("Save");
        cancelButton = new JButton("Cancel");
        add(saveButton); add(cancelButton);

        if (vehicleToEdit != null) {
            idField.setText(vehicleToEdit.getVehicleId());
            idField.setEditable(false); // Disable ID editing in edit mode
            plateField.setText(vehicleToEdit.getPlateNumber());
            brandField.setText(vehicleToEdit.getBrand());
            modelField.setText(vehicleToEdit.getModel());
            yearSpinner.setValue(vehicleToEdit.getYear()); // Set spinner value

            // Set selected customer in the combobox
            String customerName = customerMap.get(vehicleToEdit.getCustomerId());
            customerComboBox.setSelectedItem(customerName);

        } else {
            idField.setEditable(false); // Set to false so user can't modify the generated ID
        }

        saveButton.addActionListener(e -> { isSaved = true; setVisible(false); });
        cancelButton.addActionListener(e -> setVisible(false));
        pack();
        setLocationRelativeTo(owner);
    }

    public boolean isSaved() { return isSaved; }

    public Vehicle getVehicleData() {
        Vehicle vehicle = new Vehicle();
        vehicle.setVehicleId(idField.getText());
        vehicle.setPlateNumber(plateField.getText());
        vehicle.setBrand(brandField.getText());
        vehicle.setModel(modelField.getText());
        vehicle.setYear((Integer) yearSpinner.getValue()); // Get value from spinner

        String selectedCustomerName = (String) customerComboBox.getSelectedItem();
        for (Map.Entry<String, String> entry : customerMap.entrySet()) {
            if (Objects.equals(selectedCustomerName, entry.getValue())) {
                vehicle.setCustomerId(entry.getKey());
                break;
            }
        }
        return vehicle;
    }

    // New method to set the generated ID from the controller
    public void setVehicleId(String id) {
        idField.setText(id);
        idField.setEditable(false); // Make it non-editable once set
    }
}