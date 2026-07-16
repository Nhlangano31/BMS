package com.onagn.bms.service;

import com.onagn.bms.entity.Customer;
import com.onagn.bms.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;

    public List<Customer> getAllCustomers() {
        return customerRepository.findAllActive();
    }

    public Customer getCustomerById(UUID id) {
        return customerRepository.findActiveById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found with id: " + id));
    }

    public List<Customer> searchCustomersByName(String name) {
        return customerRepository.findActiveByNameContaining(name);
    }

    public Customer getCustomerByEmail(String email) {
        return customerRepository.findActiveByEmail(email)
                .orElseThrow(() -> new RuntimeException("Customer not found with email: " + email));
    }

    @Transactional
    public Customer createCustomer(Customer customer) {
        if (customer.getCustomerSince() == null) {
            customer.setCustomerSince(LocalDateTime.now());
        }
        return customerRepository.save(customer);
    }

    @Transactional
    public Customer updateCustomer(UUID id, Customer updatedCustomer) {
        Customer existingCustomer = getCustomerById(id);

        existingCustomer.setName(updatedCustomer.getName());
        existingCustomer.setEmail(updatedCustomer.getEmail());
        existingCustomer.setPhone(updatedCustomer.getPhone());
        existingCustomer.setAddress(updatedCustomer.getAddress());
        existingCustomer.setTaxId(updatedCustomer.getTaxId());
        existingCustomer.setNotes(updatedCustomer.getNotes());

        return customerRepository.save(existingCustomer);
    }

    @Transactional
    public void deleteCustomer(UUID id) {
        Customer customer = getCustomerById(id);
        customer.setDeletedAt(LocalDateTime.now());
        customerRepository.save(customer);
    }

    @Transactional
    public void updateTotalPurchases(UUID customerId, BigDecimal amount) {
        customerRepository.addToTotalPurchases(customerId, amount);
    }
}