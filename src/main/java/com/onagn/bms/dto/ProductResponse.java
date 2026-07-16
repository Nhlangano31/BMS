package com.onagn.bms.dto;

import com.onagn.bms.entity.Product;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponse {

    private UUID id;
    private String name;
    private String sku;
    private String description;
    private BigDecimal purchasePrice;
    private BigDecimal sellingPrice;
    private Integer currentStock;
    private Integer minStockLevel;
    private Integer maxStockLevel;
    private String category;
    private SupplierDto supplier;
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

    public static ProductResponse fromProduct(Product product) {
        ProductResponseBuilder builder = ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .sku(product.getSku())
                .description(product.getDescription())
                .purchasePrice(product.getPurchasePrice())
                .sellingPrice(product.getSellingPrice())
                .currentStock(product.getCurrentStock())
                .minStockLevel(product.getMinStockLevel())
                .maxStockLevel(product.getMaxStockLevel())
                .category(product.getCategory())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt());

        if (product.getSupplier() != null) {
            builder.supplier(SupplierDto.builder()
                    .id(product.getSupplier().getId())
                    .name(product.getSupplier().getName())
                    .contactPerson(product.getSupplier().getContactPerson())
                    .email(product.getSupplier().getEmail())
                    .phone(product.getSupplier().getPhone())
                    .build());
        }

        return builder.build();
    }
}