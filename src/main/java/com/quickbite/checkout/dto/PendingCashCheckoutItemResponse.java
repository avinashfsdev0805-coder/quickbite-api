
package com.quickbite.checkout.dto;

import java.math.BigDecimal;

public class PendingCashCheckoutItemResponse {

    private String itemName;

    private BigDecimal price;

    private Integer quantity;

    private BigDecimal subtotal;

    public PendingCashCheckoutItemResponse() {
    }

    // Getters and Setters
    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public String getItemName() {
        return itemName;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

}
