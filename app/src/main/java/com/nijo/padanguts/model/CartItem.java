package com.nijo.padanguts.model;

public class CartItem {
    private final DishItem dishItem;
    private int quantity;

    public CartItem(DishItem dishItem, int quantity) {
        this.dishItem = dishItem;
        this.quantity = quantity;
    }

    public DishItem getDishItem() { return dishItem; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public int getSubtotal() { return dishItem.getPrice() * quantity; }
}
