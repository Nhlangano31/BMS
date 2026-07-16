package com.onagn.bms.dto;

import com.onagn.bms.entity.PurchaseOrder;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseOrderResponse {

    private UUID id;
    private String poNumber;
    private SupplierDto supplier;
    private LocalDateTime orderDate;
    private LocalDateTime expectedDeliveryDate;
    private LocalDateTime actualDeliveryDate;
    private PurchaseOrder.PurchaseStatus status;
    private BigDecimal totalAmount;
    private BigDecimal taxAmount;
    private BigDecimal discountAmount;
    private String notes;
    private UserDto createdBy;
    private UserDto approvedBy;
    private List<PurchaseOrderItemResponse> items;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SupplierDto {
        private UUID id;
        private String name;
        private String contactPerson;
        private String email;
        private String phone;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserDto {
        private UUID id;
        private String username;
        private String fullName;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PurchaseOrderItemResponse {
        private UUID id;
        private ProductDto product;
        private Integer quantity;
        private BigDecimal unitPrice;
        private BigDecimal totalPrice;
        private Integer receivedQuantity;

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class ProductDto {
            private UUID id;
            private String name;
            private String sku;
        }
    }

    public static PurchaseOrderResponse fromPurchaseOrder(PurchaseOrder purchaseOrder) {
        PurchaseOrderResponseBuilder builder = PurchaseOrderResponse.builder()
                .id(purchaseOrder.getId())
                .poNumber(purchaseOrder.getPoNumber())
                .orderDate(purchaseOrder.getOrderDate())
                .expectedDeliveryDate(purchaseOrder.getExpectedDeliveryDate())
                .actualDeliveryDate(purchaseOrder.getActualDeliveryDate())
                .status(purchaseOrder.getStatus())
                .totalAmount(purchaseOrder.getTotalAmount())
                .taxAmount(purchaseOrder.getTaxAmount())
                .discountAmount(purchaseOrder.getDiscountAmount())
                .notes(purchaseOrder.getNotes())
                .createdAt(purchaseOrder.getCreatedAt())
                .updatedAt(purchaseOrder.getUpdatedAt());

        if (purchaseOrder.getSupplier() != null) {
            builder.supplier(SupplierDto.builder()
                    .id(purchaseOrder.getSupplier().getId())
                    .name(purchaseOrder.getSupplier().getName())
                    .contactPerson(purchaseOrder.getSupplier().getContactPerson())
                    .email(purchaseOrder.getSupplier().getEmail())
                    .phone(purchaseOrder.getSupplier().getPhone())
                    .build());
        }

        if (purchaseOrder.getCreatedBy() != null) {
            builder.createdBy(UserDto.builder()
                    .id(purchaseOrder.getCreatedBy().getId())
                    .username(purchaseOrder.getCreatedBy().getUsername())
                    .fullName(purchaseOrder.getCreatedBy().getFullName())
                    .build());
        }

        if (purchaseOrder.getApprovedBy() != null) {
            builder.approvedBy(UserDto.builder()
                    .id(purchaseOrder.getApprovedBy().getId())
                    .username(purchaseOrder.getApprovedBy().getUsername())
                    .fullName(purchaseOrder.getApprovedBy().getFullName())
                    .build());
        }

        if (purchaseOrder.getItems() != null) {
            List<PurchaseOrderItemResponse> itemResponses = purchaseOrder.getItems().stream()
                    .map(item -> PurchaseOrderItemResponse.builder()
                            .id(item.getId())
                            .quantity(item.getQuantity())
                            .unitPrice(item.getUnitPrice())
                            .totalPrice(item.getTotalPrice())
                            .receivedQuantity(item.getReceivedQuantity())
                            .product(PurchaseOrderItemResponse.ProductDto.builder()
                                    .id(item.getProduct().getId())
                                    .name(item.getProduct().getName())
                                    .sku(item.getProduct().getSku())
                                    .build())
                            .build())
                    .collect(Collectors.toList());
            builder.items(itemResponses);
        }

        return builder.build();
    }
}