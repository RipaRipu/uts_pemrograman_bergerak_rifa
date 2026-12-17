package com.nijo.padanguts.model;

/**
 * Model hidangan makanan atau minuman di RM Padang Ni Jo.
 */
public class DishItem {
    private final String id;
    private String name;
    private String category; // "Lauk Utama", "Sayur & Sambal", "Minuman"
    private String description;
    private int price;
    private boolean available;
    private int imageResId;

    public DishItem(String id, String name, String category, String description, int price, boolean available, int imageResId) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.description = description;
        this.price = price;
        this.available = available;
        this.imageResId = imageResId;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public int getPrice() { return price; }
    public void setPrice(int price) { this.price = price; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
    public int getImageResId() { return imageResId; }
}
