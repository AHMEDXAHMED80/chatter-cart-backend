
package dev.ahmed.nanoerp.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import dev.ahmed.nanoerp.model.Cart;

public interface CartRepository extends JpaRepository<Cart, Long>{

    @Query("SELECT c FROM Cart c WHERE c.id = :cartId AND c.owner.id = :ownerId")
    java.util.Optional<Cart> findByIdAndOwnerId(@Param("cartId") Long cartId, @Param("ownerId") Long ownerId);
    
    // Find cart by owner (User) ID
    Cart findByOwnerId(Long userId);

    @Query(
        "SELECT DISTINCT c FROM Cart c "+
        "LEFT JOIN FETCH c.items ci "+
        "INNER JOIN FETCH ci.product p "+
        "WHERE c.owner.id = :userId")
    Cart findCartWithItemsAndProducts(@Param("userId") Long userId);


    @Query(
    "SELECT SUM(ci.quantity * p.price) FROM Cart c " +
    "LEFT JOIN c.items ci " +
    "INNER JOIN ci.product p " +
    "WHERE c.id = :cartId AND ci.id IN :itemIds"
    )
    BigDecimal getCartTotalForItems(@Param("cartId") Long cartId, @Param("itemIds") List<Long> itemIds);

}
