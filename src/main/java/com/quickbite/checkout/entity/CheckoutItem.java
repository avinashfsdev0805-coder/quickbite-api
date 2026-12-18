
package com.quickbite.checkout.entity;

import java.math.BigDecimal;

import com.quickbite.menu.MenuItem;

import jakarta.persistence.*;

@Entity
@Table(name = "checkout_items")
public class CheckoutItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "checkout_session_id", nullable = false)
    private CheckoutSession checkoutSession;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "menu_item_id", nullable = false)
    private MenuItem menuItem;

    @Column(name = "item_name", nullable = false, length = 100)
    private String itemName;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;

    protected CheckoutItem() {
        // Required by JPA
    }

    public CheckoutItem(
            CheckoutSession checkoutSession,
            MenuItem menuItem,
            Integer quantity) {

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException(
                "Quantity must be greater than zero"
            );
        }

        this.checkoutSession = checkoutSession;
        this.menuItem = menuItem;
        this.itemName = menuItem.getName();
        this.price = menuItem.getPrice();
        this.quantity = quantity;

        this.subtotal = this.price.multiply(
            BigDecimal.valueOf(quantity)
        );
    }

    public Long getId() {
        return id;
    }

    public CheckoutSession getCheckoutSession() {
        return checkoutSession;
    }

    public MenuItem getMenuItem() {
        return menuItem;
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
