
package com.quickbite.checkout.repository;

import java.util.Optional;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import com.quickbite.checkout.entity.CheckoutSession;
import com.quickbite.checkout.entity.CheckoutStatus;

public interface CheckoutSessionRepository
        extends JpaRepository<CheckoutSession, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM CheckoutSession c WHERE c.id = :checkoutId")
    Optional<CheckoutSession> findByIdForUpdate(
            @Param("checkoutId") Long checkoutId
    );

    List<CheckoutSession> findByCheckoutStatusOrderByCreatedAtAsc(
        CheckoutStatus checkoutStatus
    );
}
