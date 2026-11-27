package com.subsidy.subsidy_management.repository;

import com.subsidy.subsidy_management.entity.Scheme;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SchemeRepository extends JpaRepository<Scheme, Long> {

    List<Scheme> findByCategory(String category);

    List<Scheme> findByActiveTrue();

    List<Scheme> findByCategoryAndActiveTrue(String category);
}