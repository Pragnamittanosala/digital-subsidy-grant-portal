package com.subsidy.subsidy_management.repository;

import com.subsidy.subsidy_management.entity.Subsidy;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubsidyRepository extends JpaRepository<Subsidy, Long> {
}