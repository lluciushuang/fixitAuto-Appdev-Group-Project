package model;


public class Part {
    public String id, name;
    public double price;
    public int stock;

    public Part(String id, String name, double price, int stock) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    @Override
    public String toString() {
        return name + " (Stok: " + stock + ")";
    }
}
