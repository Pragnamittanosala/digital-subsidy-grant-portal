package com.subsidy.subsidy_management.controller;

import com.subsidy.subsidy_management.entity.Scheme;
import com.subsidy.subsidy_management.repository.SchemeRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/schemes")
@CrossOrigin(origins = "*")
public class SchemeController {

    private final SchemeRepository schemeRepository;

    public SchemeController(SchemeRepository schemeRepository) {
        this.schemeRepository = schemeRepository;
    }

    // Get all schemes
    @GetMapping
    public List<Scheme> getAllSchemes() {
        return schemeRepository.findAll();
    }

    // Get scheme by ID
    @GetMapping("/{id}")
    public ResponseEntity<Scheme> getSchemeById(@PathVariable Long id) {

        return schemeRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Get schemes by category
    @GetMapping("/category/{category}")
    public List<Scheme> getSchemesByCategory(
            @PathVariable String category) {

        return schemeRepository.findByCategory(category);
    }

    // Get only active schemes
    @GetMapping("/active")
    public List<Scheme> getActiveSchemes() {
        return schemeRepository.findByActiveTrue();
    }

    // Get active schemes by category
    @GetMapping("/category/{category}/active")
    public List<Scheme> getActiveSchemesByCategory(
            @PathVariable String category) {

        return schemeRepository.findByCategoryAndActiveTrue(category);
    }

    // Get required documents for a scheme
    @GetMapping("/{id}/documents")
    public ResponseEntity<?> getRequiredDocuments(
            @PathVariable Long id) {

        return schemeRepository.findById(id)
                .map(scheme -> {

                    Map<String, Object> response = new HashMap<>();

                    response.put("schemeId", scheme.getId());
                    response.put("schemeName", scheme.getSchemeName());

                    List<String> documents = new ArrayList<>();

                    if (scheme.getRequiredDocuments() != null
                            && !scheme.getRequiredDocuments().isBlank()) {

                        String[] documentArray =
                                scheme.getRequiredDocuments().split(",");

                        for (String document : documentArray) {
                            documents.add(document.trim());
                        }
                    }

                    response.put("requiredDocuments", documents);

                    return ResponseEntity.ok(response);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // Create a new scheme
    @PostMapping
    public ResponseEntity<Scheme> createScheme(
            @RequestBody Scheme scheme) {

        Scheme savedScheme = schemeRepository.save(scheme);

        return ResponseEntity.ok(savedScheme);
    }

    // Update a scheme
    @PutMapping("/{id}")
    public ResponseEntity<Scheme> updateScheme(
            @PathVariable Long id,
            @RequestBody Scheme scheme) {

        return schemeRepository.findById(id)
                .map(existingScheme -> {

                    existingScheme.setSchemeName(scheme.getSchemeName());
                    existingScheme.setCategory(scheme.getCategory());
                    existingScheme.setDescription(scheme.getDescription());
                    existingScheme.setMinAmount(scheme.getMinAmount());
                    existingScheme.setMaxAmount(scheme.getMaxAmount());
                    existingScheme.setEligibilityCriteria(
                            scheme.getEligibilityCriteria());
                    existingScheme.setRequiredDocuments(
                            scheme.getRequiredDocuments());
                    existingScheme.setActive(scheme.getActive());

                    Scheme updatedScheme =
                            schemeRepository.save(existingScheme);

                    return ResponseEntity.ok(updatedScheme);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // Delete a scheme
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteScheme(
            @PathVariable Long id) {

        if (!schemeRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        schemeRepository.deleteById(id);

        return ResponseEntity.noContent().build();
    }
}