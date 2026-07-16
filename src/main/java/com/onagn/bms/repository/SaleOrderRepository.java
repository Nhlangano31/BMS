package com.onagn.bms.repository;

import com.onagn.bms.entity.SaleOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SaleOrderRepository extends JpaRepository<SaleOrder, UUID> {

    @Query("SELECT s FROM SaleOrder s WHERE s.deletedAt IS NULL")
    List<SaleOrder> findAllActive();

    @Query("SELECT s FROM SaleOrder s WHERE s.id = :id AND s.deletedAt IS NULL")
    Optional<SaleOrder> findActiveById(@Param("id") UUID id);

    @Query("SELECT s FROM SaleOrder s WHERE s.saleNumber = :saleNumber AND s.deletedAt IS NULL")
    Optional<SaleOrder> findActiveBySaleNumber(@Param("saleNumber") String saleNumber);

    @Query("SELECT s FROM SaleOrder s WHERE s.customer.id = :customerId AND s.deletedAt IS NULL")
    List<SaleOrder> findActiveByCustomerId(@Param("customerId") UUID customerId);

    @Query("SELECT s FROM SaleOrder s WHERE s.saleDate BETWEEN :startDate AND :endDate AND s.deletedAt IS NULL")
    List<SaleOrder> findActiveByDateRange(@Param("startDate") LocalDateTime startDate,
                                          @Param("endDate") LocalDateTime endDate);

    @Query("SELECT s FROM SaleOrder s WHERE s.status = :status AND s.deletedAt IS NULL")
    List<SaleOrder> findActiveByStatus(@Param("status") SaleOrder.SaleStatus status);

    @Query("SELECT s FROM SaleOrder s WHERE s.salesRep.id = :salesRepId AND s.deletedAt IS NULL")
    List<SaleOrder> findActiveBySalesRepId(@Param("salesRepId") UUID salesRepId);

    boolean existsBySaleNumber(String saleNumber);
}