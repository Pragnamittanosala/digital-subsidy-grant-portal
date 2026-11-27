package com.subsidy.subsidy_management.repository;

import com.subsidy.subsidy_management.entity.Officer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OfficerRepository extends JpaRepository<Officer, Long> {

    Optional<Officer> findByEmail(String email);

    boolean existsByEmail(String email);
}