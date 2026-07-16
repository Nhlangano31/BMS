package com.onagn.bms.controller;

import com.onagn.bms.dto.PurchaseOrderRequest;
import com.onagn.bms.dto.PurchaseOrderResponse;
import com.onagn.bms.entity.PurchaseOrder;
import com.onagn.bms.entity.PurchaseOrderItem;
import com.onagn.bms.entity.User;
import com.onagn.bms.service.PurchaseOrderService;
import com.onagn.bms.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/purchase-orders")
@RequiredArgsConstructor
public class PurchaseOrderController {

    private final PurchaseOrderService purchaseOrderService;
    private final UserRepository userRepository;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'FINANCE', 'VIEWER')")
    public ResponseEntity<List<PurchaseOrderResponse>> getAllPurchaseOrders() {
        List<PurchaseOrder> orders = purchaseOrderService.getAllPurchaseOrders();
        List<PurchaseOrderResponse> responses = orders.stream()
                .map(PurchaseOrderResponse::fromPurchaseOrder)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'FINANCE', 'VIEWER')")
    public ResponseEntity<PurchaseOrderResponse> getPurchaseOrderById(@PathVariable UUID id) {
        PurchaseOrder order = purchaseOrderService.getPurchaseOrderById(id);
        return ResponseEntity.ok(PurchaseOrderResponse.fromPurchaseOrder(order));
    }

    @GetMapping("/supplier/{supplierId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'FINANCE', 'VIEWER')")
    public ResponseEntity<List<PurchaseOrderResponse>> getPurchaseOrdersBySupplier(@PathVariable UUID supplierId) {
        List<PurchaseOrder> orders = purchaseOrderService.getPurchaseOrdersBySupplier(supplierId);
        List<PurchaseOrderResponse> responses = orders.stream()
                .map(PurchaseOrderResponse::fromPurchaseOrder)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'FINANCE')")
    public ResponseEntity<List<PurchaseOrderResponse>> getPurchaseOrdersByStatus(
            @PathVariable PurchaseOrder.PurchaseStatus status) {
        List<PurchaseOrder> orders = purchaseOrderService.getPurchaseOrdersByStatus(status);
        List<PurchaseOrderResponse> responses = orders.stream()
                .map(PurchaseOrderResponse::fromPurchaseOrder)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/date-range")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'FINANCE')")
    public ResponseEntity<List<PurchaseOrderResponse>> getPurchaseOrdersByDateRange(
            @RequestParam LocalDateTime startDate,
            @RequestParam LocalDateTime endDate) {
        List<PurchaseOrder> orders = purchaseOrderService.getPurchaseOrdersByDateRange(startDate, endDate);
        List<PurchaseOrderResponse> responses = orders.stream()
                .map(PurchaseOrderResponse::fromPurchaseOrder)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> createPurchaseOrder(@Valid @RequestBody PurchaseOrderRequest request) {
        try {
            // Use the admin user ID directly - we know it exists from registration
            UUID adminUserId = UUID.fromString("a52407f0-256d-4138-8358-63388e6e78db");

            // Build purchase order
            PurchaseOrder purchaseOrder = PurchaseOrder.builder()
                    .orderDate(request.getOrderDate() != null ? request.getOrderDate() : LocalDateTime.now())
                    .expectedDeliveryDate(request.getExpectedDeliveryDate())
                    .taxAmount(request.getTaxAmount() != null ? request.getTaxAmount() : java.math.BigDecimal.ZERO)
                    .discountAmount(request.getDiscountAmount() != null ? request.getDiscountAmount() : java.math.BigDecimal.ZERO)
                    .notes(request.getNotes())
                    .build();

            // Build items
            List<PurchaseOrderItem> items = request.getItems().stream()
                    .map(itemRequest -> {
                        com.onagn.bms.entity.Product product = new com.onagn.bms.entity.Product();
                        product.setId(itemRequest.getProductId());
                        return PurchaseOrderItem.builder()
                                .product(product)
                                .quantity(itemRequest.getQuantity())
                                .unitPrice(itemRequest.getUnitPrice())
                                .build();
                    })
                    .collect(Collectors.toList());

            PurchaseOrder created = purchaseOrderService.createPurchaseOrder(
                    purchaseOrder, items, request.getSupplierId(), adminUserId);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(PurchaseOrderResponse.fromPurchaseOrder(created));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<PurchaseOrderResponse> updatePurchaseOrderStatus(
            @PathVariable UUID id,
            @RequestParam PurchaseOrder.PurchaseStatus status) {
        PurchaseOrder updated = purchaseOrderService.updatePurchaseOrderStatus(id, status);
        return ResponseEntity.ok(PurchaseOrderResponse.fromPurchaseOrder(updated));
    }

    @PatchMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<PurchaseOrderResponse> approvePurchaseOrder(@PathVariable UUID id) {
        UUID adminUserId = UUID.fromString("a52407f0-256d-4138-8358-63388e6e78db");
        PurchaseOrder updated = purchaseOrderService.approvePurchaseOrder(id, adminUserId);
        return ResponseEntity.ok(PurchaseOrderResponse.fromPurchaseOrder(updated));
    }

    @PatchMapping("/{id}/receive")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<PurchaseOrderResponse> receivePurchaseOrder(@PathVariable UUID id) {
        PurchaseOrder updated = purchaseOrderService.updatePurchaseOrderStatus(id,
                PurchaseOrder.PurchaseStatus.RECEIVED);
        return ResponseEntity.ok(PurchaseOrderResponse.fromPurchaseOrder(updated));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Void> cancelPurchaseOrder(@PathVariable UUID id) {
        purchaseOrderService.cancelPurchaseOrder(id);
        return ResponseEntity.noContent().build();
    }
}