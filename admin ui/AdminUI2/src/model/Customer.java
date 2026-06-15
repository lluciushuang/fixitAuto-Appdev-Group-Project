package model;

public class Customer {

    private String customerId;
    private String name;
    private String phone;
    private String email;
    private String type;
    private String priceLevelId;

    public Customer() {

    }

    public Customer(String customerId, String name, String phone, String email, String type, String priceLevelId) {
        this.customerId = customerId;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.type = type;
        this.priceLevelId = priceLevelId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getPriceLevelId() {
        return priceLevelId;
    }

    public void setPriceLevelId(String priceLevelId) {
        this.priceLevelId = priceLevelId;
    }
}