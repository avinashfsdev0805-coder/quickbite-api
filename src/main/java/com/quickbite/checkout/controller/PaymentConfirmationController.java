
package com.quickbite.checkout.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.quickbite.order.dto.OrderResponse;
import com.quickbite.checkout.service.PaymentConfirmationService;

@RestController
@RequestMapping("/api/payment-confirmations")
public class PaymentConfirmationController {

    private final PaymentConfirmationService paymentConfirmationService;

    public PaymentConfirmationController(
            PaymentConfirmationService paymentConfirmationService) {
        this.paymentConfirmationService = paymentConfirmationService;
    }

    @PostMapping("/upi")
    public ResponseEntity<OrderResponse> confirmUpiPayment(
            @RequestParam Long checkoutId,
            @RequestParam String providerReference) {

        OrderResponse response =
                paymentConfirmationService.confirmUpiPayment(
                        checkoutId,
                        providerReference
                );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/cash")
    public ResponseEntity<OrderResponse> confirmCashPayment(
            @RequestParam Long checkoutId) {

        OrderResponse response =
                paymentConfirmationService.confirmCashPayment(checkoutId);

        return ResponseEntity.ok(response);
    }
}
