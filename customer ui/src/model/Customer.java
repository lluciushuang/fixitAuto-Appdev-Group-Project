package model;


public class Customer {
    public String id, name, phone, email, type, priceLevelId;

    public Customer(String id, String name, String phone, String email, String type, String priceLevelId) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.type = type;
        this.priceLevelId = priceLevelId;
    }
}