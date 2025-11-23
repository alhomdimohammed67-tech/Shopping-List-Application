package com.shoppinglist.data;

import java.io.Serializable;

public class ShoppingItem implements Serializable {
    private static final long serialVersionUID = 1L;
    private String name;
    private boolean purchased;
    private double price;
    private int quantity;
    private String category;
    private String notes;
    private int priority;
    private String store;

    public ShoppingItem(String name, double price, int quantity, String category, String notes, int priority, String store) {
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.purchased = false;
        this.category = category;
        this.notes = notes;
        this.priority = priority;
        this.store = store;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isPurchased() {
        return purchased;
    }

    public void setPurchased(boolean purchased) {
        this.purchased = purchased;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public int getPriority() {
        return priority;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    public String getStore() {
        return store;
    }

    public void setStore(String store) {
        this.store = store;
    }

    @Override
    public String toString() {
        return String.format("<html>%s (Qty: %d, Price: $%.2f)<br>Category: %s, Store: %s, Priority: %d<br>Notes: %s</html>",
                name, quantity, price, category, store, priority, notes);
    }
}