package com.subsidy.subsidy_management.repository;

import com.subsidy.subsidy_management.entity.Beneficiary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BeneficiaryRepository extends JpaRepository<Beneficiary, Long> {

    boolean existsByEmail(String email);

    boolean existsByGovernmentId(String governmentId);

    Optional<Beneficiary> findByEmail(String email);
}