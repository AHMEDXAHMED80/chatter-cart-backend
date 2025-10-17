package dev.ahmed.nanoerp.repository;

import java.util.List;

import java.math.BigDecimal;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import dev.ahmed.nanoerp.model.Product;

public interface ProductsRepository extends JpaRepository<Product, Long> {
    // Use a Spring Data derived query. This expects a `store` association on Product
    // and will match the nested `id` property (store.id).
    
    Optional<Product> findById(Long productId);

    // Return an Optional for single-valued lookups (name may not be unique in your domain)
    List<Product> findByName(String name);

    // Corrected spelling and naming to follow Spring Data conventions
    List<Product> findAllByCategory(Product.Category category);
    List<Product> findAllByStatus(Product.Status status);
    List<Product> findAllByPrice(BigDecimal price);

    // ✅ Fixed JPQL query with all corrections:
    @Query("SELECT DISTINCT p FROM Product p " +
           "LEFT JOIN FETCH p.images " +
           "WHERE p.store.id = :storeId " +
           "ORDER BY p.createdAt DESC")
    List<Product> findAllProductsWithImgsByStoreIdOrderByCreatedAtDesc(@Param("storeId") Long storeId);

            @Query(
            "SELECT p FROM Product p " +
            "INNER JOIN FETCH p.store s " +
            "INNER JOIN FETCH s.owner o " +
            "WHERE p.id = :productId AND s.id = :storeId AND o.id = :userId"
            )
        Optional<Product> findByIdAndStoreIdAndOwnerId(@Param("productId") Long productId,
                                                    @Param("storeId") Long storeId,
                                                    @Param("userId") Long userId);
        }
