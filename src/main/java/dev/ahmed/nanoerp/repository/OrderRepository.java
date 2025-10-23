package dev.ahmed.nanoerp.repository;

import dev.ahmed.nanoerp.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {
    
    Optional<Order> findByIdAndBuyerId(Long orderId, Long buyerId);
    List<Order> findByBuyerId(Long buyerId);
    Optional<Order> findByIdAndSellerIdAndStoreId(Long orderId, Long sellerId, Long storeId);
    List<Order> findBySellerIdAndStoreIdOrderByCreatedAtAsc(Long sellerId, Long storeId);
    
    Optional<Order> findByIdAndSellerId(Long orderId, long sellerId);
    

}
