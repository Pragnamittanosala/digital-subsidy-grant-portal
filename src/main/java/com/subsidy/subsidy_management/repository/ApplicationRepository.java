package com.subsidy.subsidy_management.repository;

import com.subsidy.subsidy_management.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApplicationRepository
        extends JpaRepository<Application, Long> {

    List<Application> findByBeneficiaryId(Long beneficiaryId);

    List<Application> findBySchemeId(Long schemeId);

    List<Application> findByStatus(String status);

    boolean existsByBeneficiaryIdAndSchemeId(
            Long beneficiaryId,
            Long schemeId);
}