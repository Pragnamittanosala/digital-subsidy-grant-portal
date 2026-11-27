package com.subsidy.subsidy_management.controller;

import com.subsidy.subsidy_management.dto.LoginRequest;
import com.subsidy.subsidy_management.entity.Beneficiary;
import com.subsidy.subsidy_management.repository.BeneficiaryRepository;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/beneficiaries")
@CrossOrigin(origins = "*")
public class BeneficiaryController {

    private final BeneficiaryRepository beneficiaryRepository;

    public BeneficiaryController(
            BeneficiaryRepository beneficiaryRepository) {

        this.beneficiaryRepository = beneficiaryRepository;
    }

    // =========================
    // GET ALL BENEFICIARIES
    // =========================

    @GetMapping
    public List<Beneficiary> getAllBeneficiaries() {

        return beneficiaryRepository.findAll();
    }

    // =========================
    // GET BENEFICIARY BY ID
    // =========================

    @GetMapping("/{id}")
    public ResponseEntity<Beneficiary> getBeneficiaryById(
            @PathVariable Long id) {

        return beneficiaryRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // =========================
    // CREATE BENEFICIARY
    // =========================

    @PostMapping
    public ResponseEntity<?> createBeneficiary(
            @Valid @RequestBody Beneficiary beneficiary) {

        if (beneficiaryRepository
                .existsByEmail(beneficiary.getEmail())) {

            return ResponseEntity
                    .badRequest()
                    .body("Email already exists");
        }

        if (beneficiaryRepository
                .existsByGovernmentId(
                        beneficiary.getGovernmentId())) {

            return ResponseEntity
                    .badRequest()
                    .body("Government ID already exists");
        }

        Beneficiary savedBeneficiary =
                beneficiaryRepository.save(beneficiary);

        return ResponseEntity.ok(savedBeneficiary);
    }

    // =========================
    // UPDATE BENEFICIARY
    // =========================

    @PutMapping("/{id}")
    public ResponseEntity<?> updateBeneficiary(
            @PathVariable Long id,
            @Valid @RequestBody Beneficiary beneficiary) {

        return beneficiaryRepository.findById(id)
                .map(existingBeneficiary -> {

                    existingBeneficiary.setName(
                            beneficiary.getName());

                    existingBeneficiary.setFatherName(
                            beneficiary.getFatherName());

                    existingBeneficiary.setGender(
                            beneficiary.getGender());

                    existingBeneficiary.setAge(
                            beneficiary.getAge());

                    existingBeneficiary.setEmail(
                            beneficiary.getEmail());

                    existingBeneficiary.setMobileNumber(
                            beneficiary.getMobileNumber());

                    existingBeneficiary.setGovernmentId(
                            beneficiary.getGovernmentId());

                    existingBeneficiary.setAddress(
                            beneficiary.getAddress());

                    existingBeneficiary.setPassword(
                            beneficiary.getPassword());

                    Beneficiary updatedBeneficiary =
                            beneficiaryRepository.save(
                                    existingBeneficiary);

                    return ResponseEntity.ok(
                            updatedBeneficiary);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // =========================
    // DELETE BENEFICIARY
    // =========================

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBeneficiary(
            @PathVariable Long id) {

        if (!beneficiaryRepository.existsById(id)) {

            return ResponseEntity.notFound().build();
        }

        beneficiaryRepository.deleteById(id);

        return ResponseEntity.noContent().build();
    }

    // =========================
    // LOGIN
    // =========================

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody LoginRequest request) {

        Optional<Beneficiary> beneficiary =
                beneficiaryRepository.findByEmail(
                        request.getEmail());

        if (beneficiary.isEmpty()) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid email or password");
        }

        Beneficiary user = beneficiary.get();

        if (!user.getPassword()
                .equals(request.getPassword())) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid email or password");
        }

        return ResponseEntity.ok(user);
    }

    // =========================
    // VALIDATION ERRORS
    // =========================

    @ExceptionHandler(
            MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>>
    handleValidationErrors(
            MethodArgumentNotValidException exception) {

        Map<String, String> errors =
                new HashMap<>();

        for (FieldError error :
                exception.getBindingResult()
                        .getFieldErrors()) {

            errors.put(
                    error.getField(),
                    error.getDefaultMessage());
        }

        return ResponseEntity
                .badRequest()
                .body(errors);
    }
}