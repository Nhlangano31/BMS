package com.onagn.bms.repository;

import com.onagn.bms.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CustomerRepository extends JpaRepository<Customer, UUID> {

    @Query("SELECT c FROM Customer c WHERE c.deletedAt IS NULL")
    List<Customer> findAllActive();

    @Query("SELECT c FROM Customer c WHERE c.id = :id AND c.deletedAt IS NULL")
    Optional<Customer> findActiveById(@Param("id") UUID id);

    @Query("SELECT c FROM Customer c WHERE c.name LIKE %:name% AND c.deletedAt IS NULL")
    List<Customer> findActiveByNameContaining(@Param("name") String name);

    @Query("SELECT c FROM Customer c WHERE c.email = :email AND c.deletedAt IS NULL")
    Optional<Customer> findActiveByEmail(@Param("email") String email);

    @Modifying
    @Transactional
    @Query("UPDATE Customer c SET c.totalPurchases = c.totalPurchases + :amount WHERE c.id = :customerId")
    void addToTotalPurchases(@Param("customerId") UUID customerId, @Param("amount") BigDecimal amount);
}