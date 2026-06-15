package model;

import java.math.BigDecimal;

public class Part {
    private String partId;
    private String partName;
    private BigDecimal price;
    private int stock;

    // Untuk menampilkan nama kategori di tabel
    private String categoryName;

    private String categoryId;

    public Part() {}

    // Getters and Setters
    public String getPartId() { return partId; }
    public void setPartId(String partId) { this.partId = partId; }
    public String getPartName() { return partName; }
    public void setPartName(String partName) { this.partName = partName; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public String getCategoryId() { return categoryId; }
    public void setCategoryId(String categoryId) { this.categoryId = categoryId; }
}