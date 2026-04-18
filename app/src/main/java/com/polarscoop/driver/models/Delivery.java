package com.polarscoop.driver.models;

import java.io.Serializable;
import java.util.List;

/**
 * Model representing a single delivery stop for the day.
 */
public class Delivery implements Serializable {

    public static final String STATUS_PENDING   = "PENDING";
    public static final String STATUS_DELIVERED = "DELIVERED";
    public static final String STATUS_FAILED    = "FAILED";

    private int            id;
    private String         storeName;
    private String         address;
    private String         status;
    private String         failedReason;
    private List<OrderItem> items;

    public Delivery() {}

    public Delivery(int id, String storeName, String address, List<OrderItem> items) {
        this.id        = id;
        this.storeName = storeName;
        this.address   = address;
        this.status    = STATUS_PENDING;
        this.items     = items;
    }

    // ── Getters & Setters ─────────────────────────────────────────────────────

    public int             getId()                         { return id; }
    public void            setId(int id)                   { this.id = id; }

    public String          getStoreName()                  { return storeName; }
    public void            setStoreName(String n)          { this.storeName = n; }

    public String          getAddress()                    { return address; }
    public void            setAddress(String a)            { this.address = a; }

    public String          getStatus()                     { return status; }
    public void            setStatus(String s)             { this.status = s; }

    public String          getFailedReason()               { return failedReason; }
    public void            setFailedReason(String r)       { this.failedReason = r; }

    public List<OrderItem> getItems()                      { return items; }
    public void            setItems(List<OrderItem> items) { this.items = items; }

    // ── Helpers ───────────────────────────────────────────────────────────────

    public boolean isPending() { return STATUS_PENDING.equals(status); }

    /** Sum of all item quantities for display in list card */
    public int getTotalTubs() {
        if (items == null) return 0;
        int t = 0;
        for (OrderItem i : items) t += i.getQuantity();
        return t;
    }

    /** First letter of store name for avatar circle */
    public String getInitial() {
        return (storeName == null || storeName.isEmpty())
                ? "?" : String.valueOf(storeName.charAt(0)).toUpperCase();
    }
}
