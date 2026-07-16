package com.onagn.bms.dto;

import com.onagn.bms.entity.SaleOrder;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SaleOrderRequest {

    @NotNull(message = "Customer ID is required")
    private UUID customerId;

    private LocalDateTime saleDate;

    private BigDecimal taxAmount;

    private BigDecimal discountAmount;

    private String notes;

    private SaleOrder.PaymentMethod paymentMethod;

    @Valid
    @NotNull(message = "Items are required")
    private List<SaleOrderItemRequest> items;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SaleOrderItemRequest {
        @NotNull(message = "Product ID is required")
        private UUID productId;

        @NotNull(message = "Quantity is required")
        private Integer quantity;
    }
}