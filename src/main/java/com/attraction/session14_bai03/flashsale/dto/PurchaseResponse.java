package com.attraction.session14_bai03.flashsale.dto;

public class PurchaseResponse {

    private String message;
    private Long orderId;
    private Long productId;
    private int quantity;
    private int remainingStock;

    public PurchaseResponse(String message, Long orderId, Long productId, int quantity, int remainingStock) {
        this.message = message;
        this.orderId = orderId;
        this.productId = productId;
        this.quantity = quantity;
        this.remainingStock = remainingStock;
    }

    public String getMessage() {
        return message;
    }

    public Long getOrderId() {
        return orderId;
    }

    public Long getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getRemainingStock() {
        return remainingStock;
    }
}

