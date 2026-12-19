
package com.quickbite.order.entity;

import java.math.BigDecimal;

import com.quickbite.menu.MenuItem;

import jakarta.persistence.*;

@Entity
@Table(name = "order_items")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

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

    protected OrderItem() {
    }

    // Existing constructor used by OrderService
    public OrderItem(
            Order order,
            MenuItem menuItem,
            Integer quantity) {

        this(
                order,
                menuItem,
                menuItem.getName(),
                menuItem.getPrice(),
                quantity
        );
    }

    // Constructor used when converting a checkout into an order
    public OrderItem(
            Order order,
            MenuItem menuItem,
            String itemName,
            BigDecimal price,
            Integer quantity) {

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero"
            );
        }

        if (menuItem == null || itemName == null
                || itemName.isBlank() || price == null
                || price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Invalid order item details"
            );
        }

        this.order = order;
        this.menuItem = menuItem;
        this.itemName = itemName;
        this.price = price;
        this.quantity = quantity;
        this.subtotal = price.multiply(
                BigDecimal.valueOf(quantity)
        );
    }

    public Long getId() {
        return id;
    }

    public Order getOrder() {
        return order;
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
