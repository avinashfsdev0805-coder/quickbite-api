
package com.quickbite.order.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.quickbite.order.dto.OrderRequest;
import com.quickbite.order.dto.OrderResponse;
import com.quickbite.order.service.OrderService;
import com.quickbite.order.entity.OrderStatus;

import com.quickbite.order.dto.OrderTrackingRequest;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            @RequestBody OrderRequest request) {

        OrderResponse createdOrder =
            orderService.createOrder(request);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(createdOrder);
    }

    @GetMapping("/kitchen")
    public ResponseEntity<List<OrderResponse>> getKitchenOrders() {

        List<OrderResponse> orders =
            orderService.getKitchenOrders();

        return ResponseEntity.ok(orders);
    }

    @PatchMapping("/{orderId}/status")
    public ResponseEntity<OrderResponse> updateOrderStatus(
            @PathVariable Long orderId,
            @RequestParam OrderStatus status) {

        OrderResponse updatedOrder = orderService.updateOrderStatus(orderId, status);

        return ResponseEntity.ok(updatedOrder);
    }

    @PostMapping("/track")
    public ResponseEntity<OrderResponse> trackOrder(
            @RequestBody OrderTrackingRequest request) {

        OrderResponse order = orderService.trackOrder(
                request.getOrderId(),
                request.getMobileNumber());

        return ResponseEntity.ok(order);
    }

}
