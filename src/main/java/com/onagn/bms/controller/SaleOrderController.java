package com.onagn.bms.controller;

import com.onagn.bms.dto.SaleOrderRequest;
import com.onagn.bms.dto.SaleOrderResponse;
import com.onagn.bms.entity.SaleOrder;
import com.onagn.bms.entity.SaleOrderItem;
import com.onagn.bms.entity.User;
import com.onagn.bms.service.SaleOrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/sales")
@RequiredArgsConstructor
public class SaleOrderController {

    private final SaleOrderService saleOrderService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'SALES', 'FINANCE', 'VIEWER')")
    public ResponseEntity<List<SaleOrderResponse>> getAllSaleOrders() {
        List<SaleOrder> orders = saleOrderService.getAllSaleOrders();
        List<SaleOrderResponse> responses = orders.stream()
                .map(SaleOrderResponse::fromSaleOrder)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'SALES', 'FINANCE', 'VIEWER')")
    public ResponseEntity<SaleOrderResponse> getSaleOrderById(@PathVariable UUID id) {
        SaleOrder order = saleOrderService.getSaleOrderById(id);
        return ResponseEntity.ok(SaleOrderResponse.fromSaleOrder(order));
    }

    @GetMapping("/customer/{customerId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'SALES', 'FINANCE', 'VIEWER')")
    public ResponseEntity<List<SaleOrderResponse>> getSaleOrdersByCustomer(@PathVariable UUID customerId) {
        List<SaleOrder> orders = saleOrderService.getSaleOrdersByCustomer(customerId);
        List<SaleOrderResponse> responses = orders.stream()
                .map(SaleOrderResponse::fromSaleOrder)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/date-range")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'SALES', 'FINANCE')")
    public ResponseEntity<List<SaleOrderResponse>> getSaleOrdersByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        List<SaleOrder> orders = saleOrderService.getSaleOrdersByDateRange(startDate, endDate);
        List<SaleOrderResponse> responses = orders.stream()
                .map(SaleOrderResponse::fromSaleOrder)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'SALES', 'FINANCE')")
    public ResponseEntity<List<SaleOrderResponse>> getSaleOrdersByStatus(@PathVariable SaleOrder.SaleStatus status) {
        List<SaleOrder> orders = saleOrderService.getSaleOrdersByStatus(status);
        List<SaleOrderResponse> responses = orders.stream()
                .map(SaleOrderResponse::fromSaleOrder)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'SALES')")
    public ResponseEntity<SaleOrderResponse> createSaleOrder(@Valid @RequestBody SaleOrderRequest request) {
        // Get current user as sales rep
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = (User) authentication.getPrincipal();

        // Build sale order
        SaleOrder saleOrder = SaleOrder.builder()
                .saleDate(request.getSaleDate() != null ? request.getSaleDate() : LocalDateTime.now())
                .taxAmount(request.getTaxAmount() != null ? request.getTaxAmount() : java.math.BigDecimal.ZERO)
                .discountAmount(request.getDiscountAmount() != null ? request.getDiscountAmount() : java.math.BigDecimal.ZERO)
                .notes(request.getNotes())
                .paymentMethod(request.getPaymentMethod())
                .salesRep(currentUser)
                .build();

        // Build items
        List<SaleOrderItem> items = request.getItems().stream()
                .map(itemRequest -> {
                    com.onagn.bms.entity.Product product = new com.onagn.bms.entity.Product();
                    product.setId(itemRequest.getProductId());
                    return SaleOrderItem.builder()
                            .product(product)
                            .quantity(itemRequest.getQuantity())
                            .build();
                })
                .collect(Collectors.toList());

        SaleOrder created = saleOrderService.createSaleOrder(saleOrder, items, request.getCustomerId());
        return ResponseEntity.status(HttpStatus.CREATED).body(SaleOrderResponse.fromSaleOrder(created));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<SaleOrderResponse> updateSaleOrderStatus(
            @PathVariable UUID id,
            @RequestParam SaleOrder.SaleStatus status) {
        SaleOrder updated = saleOrderService.updateSaleOrderStatus(id, status);
        return ResponseEntity.ok(SaleOrderResponse.fromSaleOrder(updated));
    }

    @PatchMapping("/{id}/payment")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'FINANCE')")
    public ResponseEntity<SaleOrderResponse> updatePaymentStatus(
            @PathVariable UUID id,
            @RequestParam SaleOrder.PaymentStatus paymentStatus) {
        SaleOrder updated = saleOrderService.updatePaymentStatus(id, paymentStatus);
        return ResponseEntity.ok(SaleOrderResponse.fromSaleOrder(updated));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Void> cancelSaleOrder(@PathVariable UUID id) {
        saleOrderService.cancelSaleOrder(id);
        return ResponseEntity.noContent().build();
    }
}