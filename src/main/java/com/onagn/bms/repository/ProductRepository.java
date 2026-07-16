package com.onagn.bms.repository;

import com.onagn.bms.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID> {

    @Query("SELECT p FROM Product p WHERE p.deletedAt IS NULL")
    List<Product> findAllActive();

    @Query("SELECT p FROM Product p WHERE p.id = :id AND p.deletedAt IS NULL")
    Optional<Product> findActiveById(@Param("id") UUID id);

    @Query("SELECT p FROM Product p WHERE p.sku = :sku AND p.deletedAt IS NULL")
    Optional<Product> findActiveBySku(@Param("sku") String sku);

    @Query("SELECT p FROM Product p WHERE p.name LIKE %:name% AND p.deletedAt IS NULL")
    List<Product> findActiveByNameContaining(@Param("name") String name);

    @Query("SELECT p FROM Product p WHERE p.currentStock <= p.minStockLevel AND p.deletedAt IS NULL")
    List<Product> findLowStockProducts();

    @Query("SELECT p FROM Product p WHERE p.category = :category AND p.deletedAt IS NULL")
    List<Product> findActiveByCategory(@Param("category") String category);

    @Query("SELECT p FROM Product p WHERE p.supplier.id = :supplierId AND p.deletedAt IS NULL")
    List<Product> findActiveBySupplierId(@Param("supplierId") UUID supplierId);

    @Modifying
    @Transactional
    @Query("UPDATE Product p SET p.currentStock = :newStock, p.version = p.version + 1 WHERE p.id = :productId AND p.version = :version")
    int updateStockWithOptimisticLock(@Param("productId") UUID productId,
                                      @Param("newStock") Integer newStock,
                                      @Param("version") Long version);

    boolean existsBySkuAndDeletedAtIsNull(String sku);
}