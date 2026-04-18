package com.polarscoop.driver.models;

import java.io.Serializable;

/**
 * A single line item within a delivery order (e.g. 5x Vanilla Bean Tubs).
 */
public class OrderItem implements Serializable {

    private int    id;
    private int    deliveryId;
    private String flavorName;
    private int    quantity;

    public OrderItem() {}

    public OrderItem(int id, int deliveryId, String flavorName, int quantity) {
        this.id         = id;
        this.deliveryId = deliveryId;
        this.flavorName = flavorName;
        this.quantity   = quantity;
    }

    public int    getId()                       { return id; }
    public void   setId(int id)                 { this.id = id; }

    public int    getDeliveryId()               { return deliveryId; }
    public void   setDeliveryId(int d)          { this.deliveryId = d; }

    public String getFlavorName()               { return flavorName; }
    public void   setFlavorName(String f)       { this.flavorName = f; }

    public int    getQuantity()                 { return quantity; }
    public void   setQuantity(int q)            { this.quantity = q; }

    /** Label shown in UI: "Vanilla Bean Tubs" */
    public String getDisplayName() { return flavorName + " Tubs"; }
}
