package model;


public class Service {
    public String id, name;
    public double price;

    public Service(String id, String name, double price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }

    @Override
    public String toString() {
        return name;
    }
}