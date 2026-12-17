package com.nijo.padanguts.model;

public class OrderRecord {
    private final String orderCode;
    private final String customerUsername;
    private final String customerName;
    private final String serviceType;
    private final String summary;
    private final int discountAmount;
    private final int totalAmount;
    private String status;

    public OrderRecord(String orderCode, String customerUsername, String customerName,
                       String serviceType, String summary, int discountAmount, int totalAmount, String status) {
        this.orderCode = orderCode;
        this.customerUsername = customerUsername;
        this.customerName = customerName;
        this.serviceType = serviceType;
        this.summary = summary;
        this.discountAmount = discountAmount;
        this.totalAmount = totalAmount;
        this.status = status;
    }

    public String getOrderCode() { return orderCode; }
    public String getCustomerUsername() { return customerUsername; }
    public String getCustomerName() { return customerName; }
    public String getServiceType() { return serviceType; }
    public String getSummary() { return summary; }
    public int getDiscountAmount() { return discountAmount; }
    public int getTotalAmount() { return totalAmount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
