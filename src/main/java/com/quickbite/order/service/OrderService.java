
package com.quickbite.order.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.quickbite.menu.MenuItem;
import com.quickbite.menu.MenuItemRepository;
import com.quickbite.order.dto.OrderItemRequest;
import com.quickbite.order.dto.OrderItemResponse;
import com.quickbite.order.dto.OrderRequest;
import com.quickbite.order.dto.OrderResponse;
import com.quickbite.order.entity.Order;
import com.quickbite.order.entity.OrderItem;
import com.quickbite.order.entity.OrderStatus;
import com.quickbite.order.repository.OrderRepository;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final MenuItemRepository menuItemRepository;

    public OrderService(
            OrderRepository orderRepository,
            MenuItemRepository menuItemRepository) {

        this.orderRepository = orderRepository;
        this.menuItemRepository = menuItemRepository;
    }

    @Transactional
    public OrderResponse createOrder(OrderRequest request) {

        if (request == null
                || request.getCustomerName() == null
                || request.getCustomerName().isBlank()
                || request.getMobileNumber() == null
                || !request.getMobileNumber().matches("\\d{10}")
                || request.getItems() == null
                || request.getItems().isEmpty()) {

            throw new IllegalArgumentException("Invalid order request");
        }

        Order order = new Order(
                request.getCustomerName(),
                request.getMobileNumber(),
                BigDecimal.ZERO
        );

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderItemRequest itemRequest : request.getItems()) {

            if (itemRequest == null
                    || itemRequest.getMenuItemId() == null
                    || itemRequest.getQuantity() == null
                    || itemRequest.getQuantity() <= 0) {

                throw new IllegalArgumentException("Invalid order item");
            }

            MenuItem menuItem = menuItemRepository
                    .findById(itemRequest.getMenuItemId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Menu item not found: "
                                    + itemRequest.getMenuItemId()
                    ));

            if (!menuItem.isAvailable()) {
                throw new IllegalArgumentException(
                        menuItem.getName() + " is currently unavailable"
                );
            }

            OrderItem orderItem = new OrderItem(
                    order,
                    menuItem,
                    itemRequest.getQuantity()
            );

            order.addItem(orderItem);

            totalAmount = totalAmount.add(orderItem.getSubtotal());
        }

        order.setTotalAmount(totalAmount);

        Order savedOrder = orderRepository.save(order);

        return convertToResponse(savedOrder);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getKitchenOrders() {

        List<OrderStatus> kitchenStatuses = List.of(
                OrderStatus.PLACED,
                OrderStatus.ACCEPTED,
                OrderStatus.PREPARING,
                OrderStatus.READY
        );

        List<Order> orders = orderRepository
                .findByStatusInOrderByCreatedAtAsc(kitchenStatuses);

        List<OrderResponse> responses = new ArrayList<>();

        for (Order order : orders) {
            responses.add(convertToResponse(order));
        }

        return responses;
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
    public OrderResponse updateOrderStatus(
            Long orderId,
            OrderStatus newStatus) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found with ID: " + orderId
                ));

        if (newStatus == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "New status is required"
            );
        }

        boolean validTransition = switch (order.getStatus()) {
            case PLACED ->
                newStatus == OrderStatus.ACCEPTED ||
                        newStatus == OrderStatus.CANCELLED;

            case ACCEPTED -> newStatus == OrderStatus.PREPARING;

            case PREPARING -> newStatus == OrderStatus.READY;

            case READY -> newStatus == OrderStatus.COMPLETED;

            case COMPLETED, CANCELLED -> false;
        };

        if (!validTransition) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid order status transition from "
                            + order.getStatus() + " to " + newStatus
            );
        }

        order.setStatus(newStatus);

        Order updatedOrder = orderRepository.save(order);

        return convertToResponse(updatedOrder);
    }

    @Transactional(readOnly = true)
    public OrderResponse trackOrder(
            Long orderId,
            String mobileNumber) {

        if (orderId == null || orderId <= 0
                || mobileNumber == null
                || !mobileNumber.matches("\\d{10}")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid order tracking details");
        }

        Order order = orderRepository
                .findByIdAndMobileNumber(orderId, mobileNumber)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found. Please check your details."));

        return convertToResponse(order);
    }

}
