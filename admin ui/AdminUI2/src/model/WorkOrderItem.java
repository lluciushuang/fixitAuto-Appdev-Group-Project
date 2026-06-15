package model;

import java.math.BigDecimal;

public class WorkOrderItem {
    private String itemId;
    private String itemName;
    private int quantity;
    private BigDecimal price;
    private boolean isService;

    public WorkOrderItem(String itemId, String itemName, int quantity, BigDecimal price, boolean isService) {
        this.itemId = itemId;
        this.itemName = itemName;
        this.quantity = quantity;
        this.price = price;
        this.isService = isService;
    }

    // Getters
    public String getItemId() { return itemId; }
    public String getItemName() { return itemName; }
    public int getQuantity() { return quantity; }
    public BigDecimal getPrice() { return price; }
    public boolean isService() { return isService; }

    public BigDecimal getSubtotal() {
        return price.multiply(new BigDecimal(quantity));
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}