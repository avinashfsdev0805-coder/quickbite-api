
package com.quickbite.checkout.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class PendingCashCheckoutResponse {

    private Long checkoutId;

    private String customerName;

    private String mobileNumber;

    private BigDecimal totalAmount;

    private LocalDateTime createdAt;

    private List<PendingCashCheckoutItemResponse> items;

    public PendingCashCheckoutResponse() {
    }

    public void setItems(List<PendingCashCheckoutItemResponse> items) {
    this.items = items;
   }

   public void setCustomerName(String customerName) {
       this.customerName = customerName;
   }

   public void setMobileNumber(String mobileNumber) {
       this.mobileNumber = mobileNumber;
   }

   public void setTotalAmount(BigDecimal totalAmount) {
       this.totalAmount = totalAmount;
   }

   public void setCreatedAt(LocalDateTime createdAt) {
       this.createdAt = createdAt;
   }
   public void setCheckoutId(Long checkoutId) {
    this.checkoutId = checkoutId;
   }

   public Long getCheckoutId() {
       return checkoutId;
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

   public LocalDateTime getCreatedAt() {
       return createdAt;
   }

   public List<PendingCashCheckoutItemResponse> getItems() {
       return items;
   }

}
