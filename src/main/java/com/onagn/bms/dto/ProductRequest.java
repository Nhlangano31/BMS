package com.onagn.bms.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductRequest {

    @NotBlank(message = "Product name is required")
    @Size(min = 2, max = 100, message = "Product name must be between 2 and 100 characters")
    private String name;

    @NotBlank(message = "SKU is required")
    @Size(min = 2, max = 50, message = "SKU must be between 2 and 50 characters")
    private String sku;

    @Size(max = 500)
    private String description;

    @NotNull(message = "Purchase price is required")
    @Min(value = 0, message = "Purchase price must be positive")
    private BigDecimal purchasePrice;

    @NotNull(message = "Selling price is required")
    @Min(value = 0, message = "Selling price must be positive")
    private BigDecimal sellingPrice;

    @NotNull(message = "Current stock is required")
    @Min(value = 0, message = "Current stock cannot be negative")
    private Integer currentStock;

    @NotNull(message = "Min stock level is required")
    @Min(value = 0, message = "Min stock level cannot be negative")
    private Integer minStockLevel;

    @NotNull(message = "Max stock level is required")
    @Min(value = 0, message = "Max stock level cannot be negative")
    private Integer maxStockLevel;

    private String category;

    private UUID supplierId;
}