
package com.quickbite.checkout.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.quickbite.checkout.dto.CheckoutRequest;
import com.quickbite.checkout.dto.CheckoutResponse;
import com.quickbite.checkout.service.CheckoutService;

import java.util.List;

import com.quickbite.checkout.dto.PendingCashCheckoutResponse;

@RestController
@RequestMapping("/api/checkouts")
public class CheckoutController {

    private final CheckoutService checkoutService;

    public CheckoutController(CheckoutService checkoutService) {
        this.checkoutService = checkoutService;
    }

    @PostMapping
    public ResponseEntity<CheckoutResponse> createCheckout(
            @RequestBody CheckoutRequest request) {

        CheckoutResponse response = checkoutService.createCheckout(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/pending-cash")
    public ResponseEntity<List<PendingCashCheckoutResponse>> getPendingCashCheckouts() {

        List<PendingCashCheckoutResponse> response = checkoutService.getPendingCashCheckouts();

        return ResponseEntity.ok(response);
    }

}
