package model;

public class WorkOrder {
    public String id, vehicleId, vehiclePlateNumber, orderDate, complaint, status;
    public double totalAmount;

    public WorkOrder(String id, String vehicleId, String vehiclePlateNumber, String orderDate, String complaint, double total, String status) {
        this.id = id;
        this.vehicleId = vehicleId;
        this.vehiclePlateNumber = vehiclePlateNumber;
        this.orderDate = orderDate;
        this.complaint = complaint;
        this.totalAmount = total;
        this.status = status;
    }
}