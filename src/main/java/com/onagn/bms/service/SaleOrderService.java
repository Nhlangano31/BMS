package com.onagn.bms.service;

import com.onagn.bms.entity.*;
import com.onagn.bms.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SaleOrderService {

    private final SaleOrderRepository saleOrderRepository;
    private final SaleOrderItemRepository saleOrderItemRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;
    private final CustomerService customerService;

    public List<SaleOrder> getAllSaleOrders() {
        return saleOrderRepository.findAllActive();
    }

    public SaleOrder getSaleOrderById(UUID id) {
        return saleOrderRepository.findActiveById(id)
                .orElseThrow(() -> new RuntimeException("Sale order not found with id: " + id));
    }

    public List<SaleOrder> getSaleOrdersByCustomer(UUID customerId) {
        return saleOrderRepository.findActiveByCustomerId(customerId);
    }

    public List<SaleOrder> getSaleOrdersByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return saleOrderRepository.findActiveByDateRange(startDate, endDate);
    }

    public List<SaleOrder> getSaleOrdersByStatus(SaleOrder.SaleStatus status) {
        return saleOrderRepository.findActiveByStatus(status);
    }

    @Transactional
    public SaleOrder createSaleOrder(SaleOrder saleOrder, List<SaleOrderItem> items, UUID customerId) {
        // Validate customer exists
        Customer customer = customerRepository.findActiveById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found with id: " + customerId));
        saleOrder.setCustomer(customer);

        // Generate sale number
        saleOrder.setSaleNumber(generateSaleNumber());

        // Set sale date
        if (saleOrder.getSaleDate() == null) {
            saleOrder.setSaleDate(LocalDateTime.now());
        }

        // Process items and validate stock
        for (SaleOrderItem item : items) {
            Product product = productRepository.findActiveById(item.getProduct().getId())
                    .orElseThrow(() -> new RuntimeException("Product not found: " + item.getProduct().getId()));

            // Check stock availability
            if (product.getCurrentStock() < item.getQuantity()) {
                throw new RuntimeException("Insufficient stock for product: " + product.getName() +
                        ". Available: " + product.getCurrentStock() + ", Requested: " + item.getQuantity());
            }

            // Reserve stock (deduct from current stock)
            product.setCurrentStock(product.getCurrentStock() - item.getQuantity());
            productRepository.save(product);

            // Set product and calculate totals
            item.setProduct(product);
            item.setUnitPrice(product.getSellingPrice());
            item.setTotalPrice(item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            item.setSaleOrder(saleOrder);
        }

        saleOrder.setItems(items);

        // Recalculate totals
        saleOrder.recalculateTotals();

        // Save the order
        SaleOrder savedOrder = saleOrderRepository.save(saleOrder);

        // Update customer total purchases
        customerService.updateTotalPurchases(customerId, savedOrder.getTotalAmount());

        return savedOrder;
    }

    @Transactional
    public SaleOrder updateSaleOrderStatus(UUID id, SaleOrder.SaleStatus newStatus) {
        SaleOrder saleOrder = getSaleOrderById(id);

        // Validate status transition
        validateStatusTransition(saleOrder.getStatus(), newStatus);

        saleOrder.setStatus(newStatus);

        // If order is cancelled, restore stock
        if (newStatus == SaleOrder.SaleStatus.CANCELLED) {
            restoreStock(saleOrder);
        }

        return saleOrderRepository.save(saleOrder);
    }

    @Transactional
    public SaleOrder updatePaymentStatus(UUID id, SaleOrder.PaymentStatus newPaymentStatus) {
        SaleOrder saleOrder = getSaleOrderById(id);
        saleOrder.setPaymentStatus(newPaymentStatus);
        return saleOrderRepository.save(saleOrder);
    }

    @Transactional
    public void cancelSaleOrder(UUID id) {
        SaleOrder saleOrder = getSaleOrderById(id);

        if (saleOrder.getStatus() == SaleOrder.SaleStatus.CANCELLED) {
            throw new RuntimeException("Sale order is already cancelled");
        }

        // Restore stock
        restoreStock(saleOrder);

        saleOrder.setStatus(SaleOrder.SaleStatus.CANCELLED);
        saleOrderRepository.save(saleOrder);
    }

    @Transactional
    public void deleteSaleOrder(UUID id) {
        SaleOrder saleOrder = getSaleOrderById(id);
        saleOrder.setDeletedAt(LocalDateTime.now());
        saleOrderRepository.save(saleOrder);
    }

    private String generateSaleNumber() {
        // Format: SO-YYYYMMDD-XXXX
        String datePart = LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd"));
        int count = saleOrderRepository.findAllActive().size() + 1;
        return String.format("SO-%s-%04d", datePart, count);
    }

    private void validateStatusTransition(SaleOrder.SaleStatus current, SaleOrder.SaleStatus newStatus) {
        // Prevent invalid transitions
        if (current == SaleOrder.SaleStatus.CANCELLED) {
            throw new RuntimeException("Cannot change status of a cancelled order");
        }
        if (current == SaleOrder.SaleStatus.DELIVERED && newStatus != SaleOrder.SaleStatus.CANCELLED) {
            throw new RuntimeException("Cannot change status of a delivered order");
        }
    }

    private void restoreStock(SaleOrder saleOrder) {
        for (SaleOrderItem item : saleOrder.getItems()) {
            Product product = item.getProduct();
            product.setCurrentStock(product.getCurrentStock() + item.getQuantity());
            productRepository.save(product);
        }
    }
}