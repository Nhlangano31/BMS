package com.onagn.bms.repository;

import com.onagn.bms.entity.SaleOrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface SaleOrderItemRepository extends JpaRepository<SaleOrderItem, UUID> {

    @Query("SELECT i FROM SaleOrderItem i WHERE i.saleOrder.id = :saleOrderId")
    List<SaleOrderItem> findBySaleOrderId(@Param("saleOrderId") UUID saleOrderId);

    @Query("SELECT i FROM SaleOrderItem i WHERE i.product.id = :productId")
    List<SaleOrderItem> findByProductId(@Param("productId") UUID productId);
}