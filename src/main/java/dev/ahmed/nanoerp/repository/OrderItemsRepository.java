package dev.ahmed.nanoerp.repository;

import dev.ahmed.nanoerp.model.OrderItems;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderItemsRepository extends JpaRepository<OrderItems, Long> {

    @Query(
    "SELECT oi FROM OrderItems oi " +
    "INNER JOIN oi.order o " +
    "WHERE o.buyer.id = :buyerId AND oi.id IN :ids"
    )
    List<OrderItems> findByIdInAndOrder_Buyer_Id(List<Long> ids, Long buyerId);

    @Query(
        "SELECT oi FROM OrderItems oi " +
        "INNER JOIN oi.order o " +
        "INNER JOIN oi.product p " +
        "INNER JOIN p.store s " +
        "WHERE o.buyer.id = :buyerId AND o.id = :orderId AND s.owner.id = :storeOwnerId"
    )
    List<OrderItems> findByOrderIdAndBuyerIdAndStoreOwnerId(
        @Param("orderId") Long orderId,
        @Param("buyerId") Long buyerId,
        @Param("storeOwnerId") Long storeOwnerId
    );
}
