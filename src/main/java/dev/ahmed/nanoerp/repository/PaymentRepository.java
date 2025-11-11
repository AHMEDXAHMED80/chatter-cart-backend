package dev.ahmed.nanoerp.repository;

import dev.ahmed.nanoerp.model.Payment;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    
        @Query("""
            SELECT p FROM Payment p
            JOIN p.checkout c
            JOIN c.orders o
            WHERE o.id = :orderId
        """)
    Optional<Payment> findByOrderId(@Param("orderId") Long orderId);
    
    Optional<Payment> findByStripePaymentIntentId(String SPI);
}