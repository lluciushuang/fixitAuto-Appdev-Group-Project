package model;


public class Vehicle {
    public String id, customerId, plateNumber, brand, model;
    public int year;

    public Vehicle(String id, String customerId, String plateNumber, String brand, String model, int year) {
        this.id = id;
        this.customerId = customerId;
        this.plateNumber = plateNumber;
        this.brand = brand;
        this.model = model;
        this.year = year;
    }

    @Override
    public String toString() {
        return brand + " " + model + " (" + plateNumber + ")";
    }
}
