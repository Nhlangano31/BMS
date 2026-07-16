package com.onagn.bms.repository;

import com.onagn.bms.entity.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SupplierRepository extends JpaRepository<Supplier, UUID> {

    @Query("SELECT s FROM Supplier s WHERE s.deletedAt IS NULL")
    List<Supplier> findAllActive();

    @Query("SELECT s FROM Supplier s WHERE s.id = :id AND s.deletedAt IS NULL")
    Optional<Supplier> findActiveById(@Param("id") UUID id);

    @Query("SELECT s FROM Supplier s WHERE s.name LIKE %:name% AND s.deletedAt IS NULL")
    List<Supplier> findActiveByNameContaining(@Param("name") String name);

    boolean existsByName(String name);
}