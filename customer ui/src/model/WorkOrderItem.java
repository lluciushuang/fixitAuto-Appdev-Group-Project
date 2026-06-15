package model;

import java.util.Objects;


public class WorkOrderItem {
    public String id, name, type; // type: 'service' atau 'part'
    public int quantity;
    public double price;

    public WorkOrderItem(String id, String name, String type, int quantity, double price) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.quantity = quantity;
        this.price = price;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WorkOrderItem that = (WorkOrderItem) o;
        return id.equals(that.id) && type.equals(that.type);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, type);
    }
}
