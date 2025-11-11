package dev.ahmed.nanoerp.repository;

import dev.ahmed.nanoerp.model.Checkout;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface CheckoutRepository extends JpaRepository<Checkout, Long> {
     Optional<Checkout> findByPaymentStripePaymentIntentId(String paymentIntentId);
}
