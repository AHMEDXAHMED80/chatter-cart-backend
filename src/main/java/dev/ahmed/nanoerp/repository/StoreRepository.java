package dev.ahmed.nanoerp.repository;

import dev.ahmed.nanoerp.model.Store;
import dev.ahmed.nanoerp.model.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

// import com.fasterxml.jackson.databind.deser.impl.CreatorCandidate.Param; // Removed incorrect import

import java.util.List;
import java.util.Optional;

public interface StoreRepository extends JpaRepository<Store, Long> {
    List<Store> findByOwner(User owner);
    List<Store> findByCategory(Store.Category category);
    List<Store> findByName(String name);
    boolean existsByName(String name);
    Optional<Store> findById(Long id);

    @Query(
    "SELECT s FROM Store s " +
    "INNER JOIN FETCH s.owner o " +
    "WHERE s.id = :storeId AND s.owner.id = :userId"
    )
    Optional<Store> findByStoreIdAndOwnerId(@Param("storeId") Long storeId,
                                   @Param("userId") Long userId);

    @Query(
        "SELECT s FROM Store s " +
        "INNER JOIN FETCH s.owner o "+
        "WHERE s.owner.id = :userId "+
        "ORDER BY s.createdAt DESC"
    )
    List<Store> findStoreByOwnerOrderByCreatedAtDesc(@Param("userId") Long userId);
}


