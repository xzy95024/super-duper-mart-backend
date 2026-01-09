package com.xu0.personal1.dto;

import com.fasterxml.jackson.annotation.JsonView;

public class ProductResponse {

    @JsonView(Views.User.class)
    private Long productId;

    @JsonView(Views.User.class)
    private String name;

    @JsonView(Views.User.class)
    private String description;

    @JsonView(Views.User.class)
    private Double retailPrice;

    @JsonView(Views.Admin.class)
    private Integer quantity;

    @JsonView(Views.Admin.class)
    private Double wholesalePrice;

    // getters/setters
    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Double getRetailPrice() { return retailPrice; }
    public void setRetailPrice(Double retailPrice) { this.retailPrice = retailPrice; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public Double getWholesalePrice() { return wholesalePrice; }
    public void setWholesalePrice(Double wholesalePrice) { this.wholesalePrice = wholesalePrice; }
}
