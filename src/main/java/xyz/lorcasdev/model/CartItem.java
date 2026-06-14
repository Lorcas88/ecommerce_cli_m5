package xyz.lorcasdev.model;

import java.io.Serializable;

public class CartItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private int catalogItemId;
    private int catalogId;
    private String itemName;
    private String catalogName;
    private int price;
    private double hours;
    private boolean optional;
    private int quantity;

    public CartItem() {}

    public CartItem(CatalogItem ci) {
        this.catalogItemId = ci.getId();
        this.catalogId = ci.getCatalog().getId();
        this.itemName = ci.getItem().getName();
        this.catalogName = ci.getCatalog().getName();
        this.price = ci.getFinalPrice();
        this.hours = ci.getFinalEstimatedHours();
        this.optional = ci.isOptional();
        this.quantity = 1;
    }

    public int getCatalogItemId() { return catalogItemId; }
    public void setCatalogItemId(int catalogItemId) { this.catalogItemId = catalogItemId; }

    public int getCatalogId() { return catalogId; }
    public void setCatalogId(int catalogId) { this.catalogId = catalogId; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public String getCatalogName() { return catalogName; }
    public void setCatalogName(String catalogName) { this.catalogName = catalogName; }

    public int getPrice() { return price; }
    public void setPrice(int price) { this.price = price; }

    public double getHours() { return hours; }
    public void setHours(double hours) { this.hours = hours; }

    public boolean isOptional() { return optional; }
    public void setOptional(boolean optional) { this.optional = optional; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public int getLineTotal() { return price * quantity; }
    public double getLineHours() { return hours * quantity; }
}
