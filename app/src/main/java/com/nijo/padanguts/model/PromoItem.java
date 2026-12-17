package com.nijo.padanguts.model;

public class PromoItem {
    public static final String TYPE_COMBO = "COMBO";
    public static final String TYPE_MIN_SPEND = "MIN_SPEND";

    private final String id;
    private String title;
    private String type;
    private int discountPercent;
    private String dishId1;
    private String dishId2;
    private int minSpend;
    private String validPeriod;
    private boolean active;

    public PromoItem(String id, String title, String type, int discountPercent,
                     String dishId1, String dishId2, int minSpend, String validPeriod, boolean active) {
        this.id = id;
        this.title = title;
        this.type = type;
        this.discountPercent = discountPercent;
        this.dishId1 = dishId1;
        this.dishId2 = dishId2;
        this.minSpend = minSpend;
        this.validPeriod = validPeriod;
        this.active = active;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getType() { return type; }
    public int getDiscountPercent() { return discountPercent; }
    public String getDishId1() { return dishId1; }
    public String getDishId2() { return dishId2; }
    public int getMinSpend() { return minSpend; }
    public String getValidPeriod() { return validPeriod; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
