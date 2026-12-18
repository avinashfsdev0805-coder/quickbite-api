
package com.quickbite.checkout.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.quickbite.checkout.dto.PendingCashCheckoutResponse;
import com.quickbite.checkout.dto.PendingCashCheckoutItemResponse;
import com.quickbite.checkout.entity.CheckoutStatus;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.quickbite.checkout.dto.CheckoutItemRequest;
import com.quickbite.checkout.dto.CheckoutRequest;
import com.quickbite.checkout.dto.CheckoutResponse;
import com.quickbite.checkout.entity.CheckoutItem;
import com.quickbite.checkout.entity.CheckoutSession;
import com.quickbite.checkout.entity.PaymentAttempt;
import com.quickbite.checkout.repository.CheckoutSessionRepository;
import com.quickbite.checkout.repository.PaymentAttemptRepository;
import com.quickbite.menu.MenuItem;
import com.quickbite.menu.MenuItemRepository;

@Service
public class CheckoutService {

        private final CheckoutSessionRepository checkoutSessionRepository;
        private final PaymentAttemptRepository paymentAttemptRepository;
        private final MenuItemRepository menuItemRepository;

        public CheckoutService(
                        CheckoutSessionRepository checkoutSessionRepository,
                        PaymentAttemptRepository paymentAttemptRepository,
                        MenuItemRepository menuItemRepository) {

                this.checkoutSessionRepository = checkoutSessionRepository;
                this.paymentAttemptRepository = paymentAttemptRepository;
                this.menuItemRepository = menuItemRepository;
        }

        @Transactional
        public CheckoutResponse createCheckout(CheckoutRequest request) {

                // 1. Validate customer details and cart
                if (request == null
                                || request.getCustomerName() == null
                                || request.getCustomerName().isBlank()
                                || request.getMobileNumber() == null
                                || !request.getMobileNumber().matches("\\d{10}")
                                || request.getPaymentMethod() == null
                                || request.getItems() == null
                                || request.getItems().isEmpty()) {

                        throw new IllegalArgumentException("Invalid checkout request");
                }

                // 2. Create checkout session
                CheckoutSession checkoutSession = new CheckoutSession(
                                request.getCustomerName().trim(),
                                request.getMobileNumber(),
                                request.getPaymentMethod());

                BigDecimal totalAmount = BigDecimal.ZERO;

                // 3. Retrieve menu items and create checkout item snapshots
                for (CheckoutItemRequest itemRequest : request.getItems()) {

                        if (itemRequest == null
                                        || itemRequest.getMenuItemId() == null
                                        || itemRequest.getQuantity() == null
                                        || itemRequest.getQuantity() <= 0) {

                                throw new IllegalArgumentException("Invalid checkout item");
                        }

                        MenuItem menuItem = menuItemRepository
                                        .findById(itemRequest.getMenuItemId())
                                        .orElseThrow(() -> new IllegalArgumentException(
                                                        "Menu item not found: " + itemRequest.getMenuItemId()));

                        if (!menuItem.isAvailable()) {
                                throw new IllegalArgumentException(
                                                menuItem.getName() + " is currently unavailable");
                        }

                        CheckoutItem checkoutItem = new CheckoutItem(
                                        checkoutSession,
                                        menuItem,
                                        itemRequest.getQuantity());

                        checkoutSession.addItem(checkoutItem);

                        totalAmount = totalAmount.add(checkoutItem.getSubtotal());
                }

                // 4. Set the backend-calculated total
                checkoutSession.setTotalAmount(totalAmount);

                // 5. Save checkout session and its items
                CheckoutSession savedSession = checkoutSessionRepository.save(checkoutSession);

                // 6. Create a pending payment attempt
                PaymentAttempt paymentAttempt = new PaymentAttempt(
                                savedSession,
                                savedSession.getPaymentMethod(),
                                savedSession.getTotalAmount());

                PaymentAttempt savedPaymentAttempt = paymentAttemptRepository.save(paymentAttempt);

                // 7. Build response
                CheckoutResponse response = new CheckoutResponse();

                response.setCheckoutId(savedSession.getId());
                response.setCustomerName(savedSession.getCustomerName());
                response.setMobileNumber(savedSession.getMobileNumber());
                response.setTotalAmount(savedSession.getTotalAmount());
                response.setCheckoutStatus(savedSession.getCheckoutStatus());
                response.setPaymentMethod(savedSession.getPaymentMethod());
                response.setPaymentStatus(savedPaymentAttempt.getPaymentStatus());
                response.setCreatedAt(savedSession.getCreatedAt());

                return response;
        }

        @Transactional(readOnly = true)
        public List<PendingCashCheckoutResponse> getPendingCashCheckouts() {

                // 1. Fetch all checkouts awaiting cash collection
                List<CheckoutSession> pendingCheckouts = checkoutSessionRepository
                                .findByCheckoutStatusOrderByCreatedAtAsc(
                                                CheckoutStatus.AWAITING_CASH);

                // 2. Prepare the response list
                List<PendingCashCheckoutResponse> responses = new ArrayList<>();

                // 3. Convert each checkout into a response DTO
                for (CheckoutSession checkout : pendingCheckouts) {

                        PendingCashCheckoutResponse response = new PendingCashCheckoutResponse();

                        response.setCheckoutId(checkout.getId());
                        response.setCustomerName(checkout.getCustomerName());
                        response.setMobileNumber(checkout.getMobileNumber());
                        response.setTotalAmount(checkout.getTotalAmount());
                        response.setCreatedAt(checkout.getCreatedAt());

                        // 4. Convert checkout items
                        List<PendingCashCheckoutItemResponse> itemResponses = new ArrayList<>();

                        for (CheckoutItem item : checkout.getItems()) {

                                PendingCashCheckoutItemResponse itemResponse = new PendingCashCheckoutItemResponse();

                                itemResponse.setItemName(item.getItemName());
                                itemResponse.setPrice(item.getPrice());
                                itemResponse.setQuantity(item.getQuantity());
                                itemResponse.setSubtotal(item.getSubtotal());

                                itemResponses.add(itemResponse);
                        }

                        response.setItems(itemResponses);

                        responses.add(response);
                }

                return responses;
        }

}
