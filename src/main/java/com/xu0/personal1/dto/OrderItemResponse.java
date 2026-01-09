package com.xu0.personal1.dto;

public class OrderItemResponse {
    private Long productId;
    private String productName;
    private Integer quantity;
    private Double retailPriceAtPurchase;
    private Double wholesalePriceAtPurchase;

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public Double getRetailPriceAtPurchase() { return retailPriceAtPurchase; }
    public void setRetailPriceAtPurchase(Double retailPriceAtPurchase) { this.retailPriceAtPurchase = retailPriceAtPurchase; }

    public Double getWholesalePriceAtPurchase() { return wholesalePriceAtPurchase; }
    public void setWholesalePriceAtPurchase(Double wholesalePriceAtPurchase) { this.wholesalePriceAtPurchase = wholesalePriceAtPurchase; }
}
