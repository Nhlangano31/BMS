package com.onagn.bms.repository;

import com.onagn.bms.entity.PurchaseOrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface PurchaseOrderItemRepository extends JpaRepository<PurchaseOrderItem, UUID> {

    @Query("SELECT i FROM PurchaseOrderItem i WHERE i.purchaseOrder.id = :purchaseOrderId")
    List<PurchaseOrderItem> findByPurchaseOrderId(@Param("purchaseOrderId") UUID purchaseOrderId);

    @Query("SELECT i FROM PurchaseOrderItem i WHERE i.product.id = :productId")
    List<PurchaseOrderItem> findByProductId(@Param("productId") UUID productId);
}