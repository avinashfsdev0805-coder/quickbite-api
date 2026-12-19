
package com.quickbite.checkout.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;

@Entity
@Table(name = "checkout_sessions")
public class CheckoutSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_name", nullable = false, length = 100)
    private String customerName;

    @Column(name = "mobile_number", nullable = false, length = 10)
    private String mobileNumber;

    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "checkout_status", nullable = false, length = 30)
    private CheckoutStatus checkoutStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false, length = 30)
    private PaymentMethod paymentMethod;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(
        mappedBy = "checkoutSession",
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    private List<CheckoutItem> items = new ArrayList<>();

    protected CheckoutSession() {
        // Required by JPA
    }

    public CheckoutSession(
            String customerName,
            String mobileNumber,
            PaymentMethod paymentMethod) {

        this.customerName = customerName;
        this.mobileNumber = mobileNumber;
        this.paymentMethod = paymentMethod;
        this.totalAmount = BigDecimal.ZERO;

        if (paymentMethod == PaymentMethod.CASH_ON_PICKUP) {
            this.checkoutStatus = CheckoutStatus.AWAITING_CASH;
        } else {
            this.checkoutStatus = CheckoutStatus.AWAITING_PAYMENT;
        }

        this.createdAt = LocalDateTime.now();
    }

    public void addItem(CheckoutItem item) {
        items.add(item);
    }

    public Long getId() {
        return id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public CheckoutStatus getCheckoutStatus() {
        return checkoutStatus;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<CheckoutItem> getItems() {
        return items;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public void setCheckoutStatus(CheckoutStatus checkoutStatus) {
        this.checkoutStatus = checkoutStatus;
    }

    public void completeCheckout() {
        if (this.checkoutStatus == CheckoutStatus.COMPLETED) {
            throw new IllegalStateException(
                    "Checkout has already been completed");
        }

        this.checkoutStatus = CheckoutStatus.COMPLETED;
    }
}
