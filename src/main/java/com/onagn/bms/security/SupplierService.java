package com.onagn.bms.service;

import com.onagn.bms.entity.Supplier;
import com.onagn.bms.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SupplierService {

    private final SupplierRepository supplierRepository;

    public List<Supplier> getAllSuppliers() {
        return supplierRepository.findAllActive();
    }

    public Supplier getSupplierById(UUID id) {
        return supplierRepository.findActiveById(id)
                .orElseThrow(() -> new RuntimeException("Supplier not found with id: " + id));
    }

    public List<Supplier> searchSuppliersByName(String name) {
        return supplierRepository.findActiveByNameContaining(name);
    }

    @Transactional
    public Supplier createSupplier(Supplier supplier) {
        if (supplierRepository.existsByName(supplier.getName())) {
            throw new RuntimeException("Supplier with name " + supplier.getName() + " already exists");
        }
        return supplierRepository.save(supplier);
    }

    @Transactional
    public Supplier updateSupplier(UUID id, Supplier updatedSupplier) {
        Supplier existingSupplier = getSupplierById(id);

        // Update fields
        existingSupplier.setName(updatedSupplier.getName());
        existingSupplier.setContactPerson(updatedSupplier.getContactPerson());
        existingSupplier.setEmail(updatedSupplier.getEmail());
        existingSupplier.setPhone(updatedSupplier.getPhone());
        existingSupplier.setAddress(updatedSupplier.getAddress());
        existingSupplier.setTaxId(updatedSupplier.getTaxId());
        existingSupplier.setPaymentTerms(updatedSupplier.getPaymentTerms());

        return supplierRepository.save(existingSupplier);
    }

    @Transactional
    public void deleteSupplier(UUID id) {
        Supplier supplier = getSupplierById(id);
        supplier.setDeletedAt(LocalDateTime.now());
        supplierRepository.save(supplier);
    }
}