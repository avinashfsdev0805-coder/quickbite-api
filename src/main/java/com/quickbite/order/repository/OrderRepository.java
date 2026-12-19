
package com.quickbite.order.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.quickbite.order.entity.Order;
import com.quickbite.order.entity.OrderStatus;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByStatusInOrderByCreatedAtAsc(
        List<OrderStatus> statuses
    );

    Optional<Order> findByIdAndMobileNumber(
        Long id,
        String mobileNumber
    );
}
