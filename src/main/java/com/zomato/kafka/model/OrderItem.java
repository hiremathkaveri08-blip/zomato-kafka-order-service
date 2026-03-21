package com.zomato.kafka.model;

import java.io.Serializable;

/**
 * Represents an individual item in a Zomato order.
 */
public class OrderItem implements Serializable {

    private static final long serialVersionUID = 1L;

    private String itemId;
    private String itemName;
    private int quantity;
    private double price;
    private String customization; // e.g. "Extra spicy, No onion"

    public OrderItem() {}

    public OrderItem(String itemId, String itemName, int quantity, double price, String customization) {
        this.itemId = itemId;
        this.itemName = itemName;
        this.quantity = quantity;
        this.price = price;
        this.customization = customization;
    }

    public double getSubtotal() {
        return quantity * price;
    }

    // ---------- Getters & Setters ----------

    public String getItemId() { return itemId; }
    public void setItemId(String itemId) { this.itemId = itemId; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getCustomization() { return customization; }
    public void setCustomization(String customization) { this.customization = customization; }

    @Override
    public String toString() {
        return "OrderItem{" +
                "itemName='" + itemName + '\'' +
                ", qty=" + quantity +
                ", price=" + price +
                '}';
    }
}
