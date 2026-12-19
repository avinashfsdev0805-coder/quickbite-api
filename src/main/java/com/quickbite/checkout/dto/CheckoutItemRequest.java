
package com.quickbite.checkout.dto;

public class CheckoutItemRequest {

    private Long menuItemId;
    private Integer quantity;

    public CheckoutItemRequest() {
    }

    public Long getMenuItemId() {
        return menuItemId;
    }

    public void setMenuItemId(Long menuItemId) {
        this.menuItemId = menuItemId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}
