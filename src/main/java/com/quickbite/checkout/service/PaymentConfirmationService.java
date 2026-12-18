
package com.quickbite.checkout.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.quickbite.checkout.entity.CheckoutItem;
import com.quickbite.checkout.entity.CheckoutSession;
import com.quickbite.checkout.entity.CheckoutStatus;
import com.quickbite.checkout.entity.PaymentAttempt;
import com.quickbite.checkout.entity.PaymentMethod;
import com.quickbite.checkout.entity.PaymentStatus;
import com.quickbite.checkout.repository.CheckoutSessionRepository;
import com.quickbite.checkout.repository.PaymentAttemptRepository;
import com.quickbite.menu.MenuItem;
import com.quickbite.order.dto.OrderItemResponse;
import com.quickbite.order.dto.OrderResponse;
import com.quickbite.order.entity.Order;
import com.quickbite.order.entity.OrderItem;
import com.quickbite.order.repository.OrderRepository;

@Service
public class PaymentConfirmationService {

    private final CheckoutSessionRepository checkoutSessionRepository;
    private final PaymentAttemptRepository paymentAttemptRepository;
    private final OrderRepository orderRepository;

    public PaymentConfirmationService(
            CheckoutSessionRepository checkoutSessionRepository,
            PaymentAttemptRepository paymentAttemptRepository,
            OrderRepository orderRepository) {

        this.checkoutSessionRepository = checkoutSessionRepository;
        this.paymentAttemptRepository = paymentAttemptRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional
    public OrderResponse confirmUpiPayment(
            Long checkoutId,
            String providerReference) {

        if (checkoutId == null
                || providerReference == null
                || providerReference.isBlank()) {
            throw new IllegalArgumentException(
                    "Invalid payment confirmation details");
        }

        // Lock the checkout row to serialize concurrent confirmations.
        CheckoutSession checkoutSession = checkoutSessionRepository.findByIdForUpdate(checkoutId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Checkout not found: " + checkoutId));

        PaymentAttempt paymentAttempt = paymentAttemptRepository
                .findTopByCheckoutSession_IdOrderByCreatedAtDesc(
                        checkoutId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Payment attempt not found"));

        // Return the existing order if this payment was already processed.
        if (paymentAttempt.getOrder() != null) {
            return convertToResponse(paymentAttempt.getOrder());
        }

        if (checkoutSession.getCheckoutStatus() != CheckoutStatus.AWAITING_PAYMENT) {
            throw new IllegalStateException(
                    "Checkout is not awaiting payment");
        }

        if (paymentAttempt.getPaymentMethod() != PaymentMethod.UPI
                || paymentAttempt.getPaymentStatus() != PaymentStatus.PENDING) {
            throw new IllegalStateException(
                    "Payment attempt cannot be confirmed");
        }

        // The caller must independently verify payment with the provider.
        paymentAttempt.setPaymentStatus(PaymentStatus.SUCCESS);
        paymentAttempt.setProviderReference(providerReference);

        Order order = new Order(
                checkoutSession.getCustomerName(),
                checkoutSession.getMobileNumber(),
                checkoutSession.getTotalAmount());

        for (CheckoutItem checkoutItem : checkoutSession.getItems()) {

            MenuItem menuItem = checkoutItem.getMenuItem();

            OrderItem orderItem = new OrderItem(
                    order,
                    menuItem,
                    checkoutItem.getItemName(),
                    checkoutItem.getPrice(),
                    checkoutItem.getQuantity());

            order.addItem(orderItem);
        }

        Order savedOrder = orderRepository.save(order);

        paymentAttempt.setOrder(savedOrder);
        checkoutSession.completeCheckout();

        paymentAttemptRepository.save(paymentAttempt);
        checkoutSessionRepository.save(checkoutSession);

        return convertToResponse(savedOrder);
    }

    private OrderResponse convertToResponse(Order order) {

        OrderResponse response = new OrderResponse();

        response.setOrderId(order.getId());
        response.setCustomerName(order.getCustomerName());
        response.setMobileNumber(order.getMobileNumber());
        response.setTotalAmount(order.getTotalAmount());
        response.setStatus(order.getStatus());
        response.setCreatedAt(order.getCreatedAt());

        List<OrderItemResponse> itemResponses = new ArrayList<>();

        for (OrderItem item : order.getItems()) {

            OrderItemResponse itemResponse = new OrderItemResponse();

            itemResponse.setItemName(item.getItemName());
            itemResponse.setPrice(item.getPrice());
            itemResponse.setQuantity(item.getQuantity());
            itemResponse.setSubtotal(item.getSubtotal());

            itemResponses.add(itemResponse);
        }

        response.setItems(itemResponses);

        return response;
    }

    @Transactional
    public OrderResponse confirmCashPayment(Long checkoutId) {

        if (checkoutId == null) {
            throw new IllegalArgumentException(
                    "Checkout ID is required");
        }

        CheckoutSession checkoutSession = checkoutSessionRepository.findByIdForUpdate(checkoutId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Checkout not found: " + checkoutId));

        PaymentAttempt paymentAttempt = paymentAttemptRepository
                .findTopByCheckoutSession_IdOrderByCreatedAtDesc(
                        checkoutId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Payment attempt not found"));

        // Prevent duplicate order creation
        if (paymentAttempt.getOrder() != null) {
            return convertToResponse(paymentAttempt.getOrder());
        }

        if (checkoutSession.getCheckoutStatus() != CheckoutStatus.AWAITING_CASH) {
            throw new IllegalStateException(
                    "Checkout is not awaiting cash confirmation");
        }

        if (paymentAttempt.getPaymentMethod() != PaymentMethod.CASH_ON_PICKUP
                || paymentAttempt.getPaymentStatus() != PaymentStatus.PENDING) {

            throw new IllegalStateException(
                    "Cash payment cannot be confirmed");
        }

        paymentAttempt.setPaymentStatus(PaymentStatus.SUCCESS);

        Order order = new Order(
                checkoutSession.getCustomerName(),
                checkoutSession.getMobileNumber(),
                checkoutSession.getTotalAmount());

        for (CheckoutItem checkoutItem : checkoutSession.getItems()) {

            MenuItem menuItem = checkoutItem.getMenuItem();

            OrderItem orderItem = new OrderItem(
                    order,
                    menuItem,
                    checkoutItem.getItemName(),
                    checkoutItem.getPrice(),
                    checkoutItem.getQuantity());

            order.addItem(orderItem);
        }

        Order savedOrder = orderRepository.save(order);

        paymentAttempt.setOrder(savedOrder);
        checkoutSession.completeCheckout();

        paymentAttemptRepository.save(paymentAttempt);
        checkoutSessionRepository.save(checkoutSession);

        return convertToResponse(savedOrder);
    }

}
