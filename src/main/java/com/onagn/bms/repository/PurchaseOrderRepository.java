package com.onagn.bms.repository;

import com.onagn.bms.entity.PurchaseOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, UUID> {

    @Query("SELECT p FROM PurchaseOrder p WHERE p.deletedAt IS NULL")
    List<PurchaseOrder> findAllActive();

    @Query("SELECT p FROM PurchaseOrder p WHERE p.id = :id AND p.deletedAt IS NULL")
    Optional<PurchaseOrder> findActiveById(@Param("id") UUID id);

    @Query("SELECT p FROM PurchaseOrder p WHERE p.poNumber = :poNumber AND p.deletedAt IS NULL")
    Optional<PurchaseOrder> findActiveByPoNumber(@Param("poNumber") String poNumber);

    @Query("SELECT p FROM PurchaseOrder p WHERE p.supplier.id = :supplierId AND p.deletedAt IS NULL")
    List<PurchaseOrder> findActiveBySupplierId(@Param("supplierId") UUID supplierId);

    @Query("SELECT p FROM PurchaseOrder p WHERE p.status = :status AND p.deletedAt IS NULL")
    List<PurchaseOrder> findActiveByStatus(@Param("status") PurchaseOrder.PurchaseStatus status);

    @Query("SELECT p FROM PurchaseOrder p WHERE p.orderDate BETWEEN :startDate AND :endDate AND p.deletedAt IS NULL")
    List<PurchaseOrder> findActiveByDateRange(@Param("startDate") LocalDateTime startDate,
                                              @Param("endDate") LocalDateTime endDate);

    boolean existsByPoNumber(String poNumber);
}