package com.onagn.bms.dto;

import com.onagn.bms.entity.SaleOrder;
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
public class SaleOrderResponse {

    private UUID id;
    private String saleNumber;
    private CustomerDto customer;
    private LocalDateTime saleDate;
    private SaleOrder.SaleStatus status;
    private BigDecimal subtotal;
    private BigDecimal taxAmount;
    private BigDecimal discountAmount;
    private BigDecimal totalAmount;
    private SaleOrder.PaymentStatus paymentStatus;
    private SaleOrder.PaymentMethod paymentMethod;
    private String notes;
    private UserDto salesRep;
    private List<SaleOrderItemResponse> items;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CustomerDto {
        private UUID id;
        private String name;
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
    public static class SaleOrderItemResponse {
        private UUID id;
        private ProductDto product;
        private Integer quantity;
        private BigDecimal unitPrice;
        private BigDecimal totalPrice;
        private BigDecimal discountPercentage;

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

    public static SaleOrderResponse fromSaleOrder(SaleOrder saleOrder) {
        SaleOrderResponseBuilder builder = SaleOrderResponse.builder()
                .id(saleOrder.getId())
                .saleNumber(saleOrder.getSaleNumber())
                .saleDate(saleOrder.getSaleDate())
                .status(saleOrder.getStatus())
                .subtotal(saleOrder.getSubtotal())
                .taxAmount(saleOrder.getTaxAmount())
                .discountAmount(saleOrder.getDiscountAmount())
                .totalAmount(saleOrder.getTotalAmount())
                .paymentStatus(saleOrder.getPaymentStatus())
                .paymentMethod(saleOrder.getPaymentMethod())
                .notes(saleOrder.getNotes())
                .createdAt(saleOrder.getCreatedAt())
                .updatedAt(saleOrder.getUpdatedAt());

        if (saleOrder.getCustomer() != null) {
            builder.customer(CustomerDto.builder()
                    .id(saleOrder.getCustomer().getId())
                    .name(saleOrder.getCustomer().getName())
                    .email(saleOrder.getCustomer().getEmail())
                    .phone(saleOrder.getCustomer().getPhone())
                    .build());
        }

        if (saleOrder.getSalesRep() != null) {
            builder.salesRep(UserDto.builder()
                    .id(saleOrder.getSalesRep().getId())
                    .username(saleOrder.getSalesRep().getUsername())
                    .fullName(saleOrder.getSalesRep().getFullName())
                    .build());
        }

        if (saleOrder.getItems() != null) {
            List<SaleOrderItemResponse> itemResponses = saleOrder.getItems().stream()
                    .map(item -> SaleOrderItemResponse.builder()
                            .id(item.getId())
                            .quantity(item.getQuantity())
                            .unitPrice(item.getUnitPrice())
                            .totalPrice(item.getTotalPrice())
                            .discountPercentage(item.getDiscountPercentage())
                            .product(SaleOrderItemResponse.ProductDto.builder()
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