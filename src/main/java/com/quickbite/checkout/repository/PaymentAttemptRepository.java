
package com.quickbite.checkout.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.quickbite.checkout.entity.PaymentAttempt;
import com.quickbite.checkout.entity.PaymentMethod;
import com.quickbite.checkout.entity.PaymentStatus;
import com.quickbite.checkout.entity.CheckoutStatus;

public interface PaymentAttemptRepository
        extends JpaRepository<PaymentAttempt, Long> {

    Optional<PaymentAttempt>
            findTopByCheckoutSession_IdOrderByCreatedAtDesc(
                    Long checkoutSessionId
            );

    @Query("""
            SELECT p
            FROM PaymentAttempt p
            JOIN FETCH p.checkoutSession c
            WHERE p.paymentMethod = :paymentMethod
              AND p.paymentStatus = :paymentStatus
              AND c.checkoutStatus = :checkoutStatus
            ORDER BY p.createdAt ASC
            """)
    List<PaymentAttempt> findPendingCashPayments(
            PaymentMethod paymentMethod,
            PaymentStatus paymentStatus,
            CheckoutStatus checkoutStatus
    );
}
