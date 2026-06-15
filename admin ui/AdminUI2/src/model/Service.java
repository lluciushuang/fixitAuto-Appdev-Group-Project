package model;

import java.math.BigDecimal;

public class Service {

    private String serviceId;
    private String name;
    private BigDecimal basePrice;

    // Field yang dibutuhkan untuk JOIN di tabel utama
    private String categoryName;

    private String categoryId;

    public Service() {
    }

    // --- GETTERS AND SETTERS ---

    public String getServiceId() {
        return serviceId;
    }

    public void setServiceId(String serviceId) {
        this.serviceId = serviceId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(BigDecimal basePrice) {
        this.basePrice = basePrice;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    // ==========================================================
    // GETTER DAN SETTER YANG HILANG - TAMBAHKAN INI
    // ==========================================================
    public String getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }
}