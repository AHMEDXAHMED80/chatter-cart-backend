
package dev.ahmed.nanoerp.repository;

import dev.ahmed.nanoerp.model.CartItems;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CartItemsRepository extends JpaRepository<CartItems, Long> {

    @Query("SELECT ci FROM CartItems ci INNER JOIN ci.cart c INNER JOIN c.owner u WHERE ci.id = :cartItemId AND c.id = :cartId AND u.id = :userId")
    Optional<CartItems> findByIdAndCartIdAndOwnerId(@Param("cartItemId") Long cartItemId, @Param("cartId") Long cartId, @Param("userId") Long userId);

    @Query(
        "SELECT ci from CartItems ci "+
        "INNER JOIN  ci.cart c "+
        "INNER JOIN  ci.product p "+
        "WHERE c.id = :cartId AND p.id = :productId"
    )
    Optional<CartItems> findByCartIdAndProductId(@Param("cartId") Long cartId, @Param("productId") Long productId);

   
}
