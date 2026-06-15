package model;

public class Vehicle {

    private String vehicleId;
    private String customerId;
    private String plateNumber;
    private String brand;
    private String model;
    private int year;

    private String customerName;

    // Getters
    public String getVehicleId() { return vehicleId; }
    public String getCustomerId() { return customerId; }
    public String getPlateNumber() { return plateNumber; }
    public String getBrand() { return brand; }
    public String getModel() { return model; }
    public int getYear() { return year; }
    public String getCustomerName() { return customerName; }

    // Setters
    public void setVehicleId(String vehicleId) { this.vehicleId = vehicleId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }
    public void setPlateNumber(String plateNumber) { this.plateNumber = plateNumber; }
    public void setBrand(String brand) { this.brand = brand; }
    public void setModel(String model) { this.model = model; }
    public void setYear(int year) { this.year = year; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
}
