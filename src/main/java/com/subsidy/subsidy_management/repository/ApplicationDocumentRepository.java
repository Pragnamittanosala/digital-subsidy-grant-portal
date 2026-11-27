package com.subsidy.subsidy_management.repository;

import com.subsidy.subsidy_management.entity.ApplicationDocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ApplicationDocumentRepository
        extends JpaRepository<ApplicationDocument, Long> {

    List<ApplicationDocument> findByApplicationId(Long applicationId);

    List<ApplicationDocument> findByStatus(String status);

    long countByApplicationId(Long applicationId);

    long countByApplicationIdAndStatus(
            Long applicationId,
            String status);

    Optional<ApplicationDocument> findByApplicationIdAndDocumentType(
            Long applicationId,
            String documentType);
}