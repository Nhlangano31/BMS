package com.onagn.bms.service;

import com.onagn.bms.entity.*;
import com.onagn.bms.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PurchaseOrderService {

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final PurchaseOrderItemRepository purchaseOrderItemRepository;
    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public List<PurchaseOrder> getAllPurchaseOrders() {
        return purchaseOrderRepository.findAllActive();
    }

    public PurchaseOrder getPurchaseOrderById(UUID id) {
        return purchaseOrderRepository.findActiveById(id)
                .orElseThrow(() -> new RuntimeException("Purchase order not found with id: " + id));
    }

    public List<PurchaseOrder> getPurchaseOrdersBySupplier(UUID supplierId) {
        return purchaseOrderRepository.findActiveBySupplierId(supplierId);
    }

    public List<PurchaseOrder> getPurchaseOrdersByStatus(PurchaseOrder.PurchaseStatus status) {
        return purchaseOrderRepository.findActiveByStatus(status);
    }

    public List<PurchaseOrder> getPurchaseOrdersByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return purchaseOrderRepository.findActiveByDateRange(startDate, endDate);
    }

    @Transactional
    public PurchaseOrder createPurchaseOrder(PurchaseOrder purchaseOrder, List<PurchaseOrderItem> items,
                                             UUID supplierId, UUID createdByUserId) {
        // Validate supplier exists
        Supplier supplier = supplierRepository.findActiveById(supplierId)
                .orElseThrow(() -> new RuntimeException("Supplier not found with id: " + supplierId));
        purchaseOrder.setSupplier(supplier);

        // Validate user exists
        User createdBy = userRepository.findActiveById(createdByUserId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + createdByUserId));
        purchaseOrder.setCreatedBy(createdBy);

        // Generate PO number
        purchaseOrder.setPoNumber(generatePoNumber());

        // Set order date
        if (purchaseOrder.getOrderDate() == null) {
            purchaseOrder.setOrderDate(LocalDateTime.now());
        }

        // Process items
        for (PurchaseOrderItem item : items) {
            Product product = productRepository.findActiveById(item.getProduct().getId())
                    .orElseThrow(() -> new RuntimeException("Product not found: " + item.getProduct().getId()));

            item.setProduct(product);
            item.setTotalPrice(item.getUnitPrice().multiply(new java.math.BigDecimal(item.getQuantity())));
            item.setPurchaseOrder(purchaseOrder);
        }

        purchaseOrder.setItems(items);
        purchaseOrder.recalculateTotals();

        return purchaseOrderRepository.save(purchaseOrder);
    }

    @Transactional
    public PurchaseOrder updatePurchaseOrderStatus(UUID id, PurchaseOrder.PurchaseStatus newStatus) {
        PurchaseOrder purchaseOrder = getPurchaseOrderById(id);

        // Validate status transition
        validateStatusTransition(purchaseOrder.getStatus(), newStatus);

        purchaseOrder.setStatus(newStatus);

        // If order is RECEIVED, update stock
        if (newStatus == PurchaseOrder.PurchaseStatus.RECEIVED) {
            receiveStock(purchaseOrder);
            purchaseOrder.setActualDeliveryDate(LocalDateTime.now());
        }

        return purchaseOrderRepository.save(purchaseOrder);
    }

    @Transactional
    public PurchaseOrder approvePurchaseOrder(UUID id, UUID approvedByUserId) {
        PurchaseOrder purchaseOrder = getPurchaseOrderById(id);

        if (purchaseOrder.getStatus() != PurchaseOrder.PurchaseStatus.SUBMITTED) {
            throw new RuntimeException("Only SUBMITTED orders can be approved");
        }

        User approvedBy = userRepository.findActiveById(approvedByUserId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + approvedByUserId));

        purchaseOrder.setApprovedBy(approvedBy);
        purchaseOrder.setStatus(PurchaseOrder.PurchaseStatus.APPROVED);

        return purchaseOrderRepository.save(purchaseOrder);
    }

    @Transactional
    public void cancelPurchaseOrder(UUID id) {
        PurchaseOrder purchaseOrder = getPurchaseOrderById(id);

        if (purchaseOrder.getStatus() == PurchaseOrder.PurchaseStatus.RECEIVED) {
            throw new RuntimeException("Cannot cancel a received purchase order");
        }

        purchaseOrder.setStatus(PurchaseOrder.PurchaseStatus.CANCELLED);
        purchaseOrderRepository.save(purchaseOrder);
    }

    @Transactional
    public void deletePurchaseOrder(UUID id) {
        PurchaseOrder purchaseOrder = getPurchaseOrderById(id);
        purchaseOrder.setDeletedAt(LocalDateTime.now());
        purchaseOrderRepository.save(purchaseOrder);
    }

    private String generatePoNumber() {
        // Format: PO-YYYYMMDD-XXXX
        String datePart = LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd"));
        int count = purchaseOrderRepository.findAllActive().size() + 1;
        return String.format("PO-%s-%04d", datePart, count);
    }

    private void validateStatusTransition(PurchaseOrder.PurchaseStatus current, PurchaseOrder.PurchaseStatus newStatus) {
        if (current == PurchaseOrder.PurchaseStatus.CANCELLED) {
            throw new RuntimeException("Cannot change status of a cancelled order");
        }
        if (current == PurchaseOrder.PurchaseStatus.RECEIVED) {
            throw new RuntimeException("Cannot change status of a received order");
        }
    }

    private void receiveStock(PurchaseOrder purchaseOrder) {
        for (PurchaseOrderItem item : purchaseOrder.getItems()) {
            Product product = item.getProduct();
            product.setCurrentStock(product.getCurrentStock() + item.getQuantity());
            productRepository.save(product);
        }
    }
}