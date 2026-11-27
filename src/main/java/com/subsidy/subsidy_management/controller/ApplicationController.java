
package com.subsidy.subsidy_management.controller;

import com.subsidy.subsidy_management.entity.Application;
import com.subsidy.subsidy_management.entity.ApplicationDocument;
import com.subsidy.subsidy_management.entity.AuditLog;
import com.subsidy.subsidy_management.entity.Beneficiary;
import com.subsidy.subsidy_management.entity.Scheme;

import com.subsidy.subsidy_management.repository.ApplicationRepository;
import com.subsidy.subsidy_management.repository.ApplicationDocumentRepository;
import com.subsidy.subsidy_management.repository.BeneficiaryRepository;
import com.subsidy.subsidy_management.repository.SchemeRepository;

import com.subsidy.subsidy_management.service.AuditLogService;
import com.subsidy.subsidy_management.service.EligibilityService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/applications")
@CrossOrigin(origins = "*")
public class ApplicationController {

    private final ApplicationRepository applicationRepository;
    private final BeneficiaryRepository beneficiaryRepository;
    private final SchemeRepository schemeRepository;
    private final ApplicationDocumentRepository documentRepository;
    private final EligibilityService eligibilityService;
    private final AuditLogService auditLogService;

    public ApplicationController(
            ApplicationRepository applicationRepository,
            BeneficiaryRepository beneficiaryRepository,
            SchemeRepository schemeRepository,
            ApplicationDocumentRepository documentRepository,
            EligibilityService eligibilityService,
            AuditLogService auditLogService) {

        this.applicationRepository = applicationRepository;
        this.beneficiaryRepository = beneficiaryRepository;
        this.schemeRepository = schemeRepository;
        this.documentRepository = documentRepository;
        this.eligibilityService = eligibilityService;
        this.auditLogService = auditLogService;
    }

    // ==========================================
    // GET ALL APPLICATIONS
    // ==========================================

    @GetMapping
    public List<Application> getAllApplications() {
        return applicationRepository.findAll();
    }

    // ==========================================
    // GET APPLICATION BY ID
    // ==========================================

    @GetMapping("/{id}")
    public ResponseEntity<Application> getApplicationById(
            @PathVariable Long id) {

        return applicationRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ==========================================
    // GET COMPLETE APPLICATION DETAILS
    // ==========================================

    @GetMapping("/{id}/details")
    public ResponseEntity<?> getApplicationDetails(
            @PathVariable Long id) {

        Optional<Application> applicationOptional =
                applicationRepository.findById(id);

        if (applicationOptional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Application application = applicationOptional.get();

        Optional<Beneficiary> beneficiaryOptional =
                beneficiaryRepository.findById(
                        application.getBeneficiaryId()
                );

        if (beneficiaryOptional.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body("Beneficiary not found");
        }

        Beneficiary beneficiary = beneficiaryOptional.get();

        Optional<Scheme> schemeOptional =
                schemeRepository.findById(
                        application.getSchemeId()
                );

        if (schemeOptional.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body("Scheme not found");
        }

        Scheme scheme = schemeOptional.get();

        List<ApplicationDocument> documents =
                documentRepository.findByApplicationId(id);

        // BENEFICIARY DETAILS

        Map<String, Object> beneficiaryDetails = new HashMap<>();

        beneficiaryDetails.put("id", beneficiary.getId());
        beneficiaryDetails.put("name", beneficiary.getName());
        beneficiaryDetails.put("fatherName", beneficiary.getFatherName());
        beneficiaryDetails.put("gender", beneficiary.getGender());
        beneficiaryDetails.put("age", beneficiary.getAge());
        beneficiaryDetails.put("email", beneficiary.getEmail());
        beneficiaryDetails.put("mobileNumber", beneficiary.getMobileNumber());
        beneficiaryDetails.put("governmentId", beneficiary.getGovernmentId());
        beneficiaryDetails.put("address", beneficiary.getAddress());

        // Password is intentionally not returned.

        // SCHEME DETAILS

        Map<String, Object> schemeDetails = new HashMap<>();

        schemeDetails.put("id", scheme.getId());
        schemeDetails.put("schemeName", scheme.getSchemeName());
        schemeDetails.put("category", scheme.getCategory());
        schemeDetails.put("description", scheme.getDescription());
        schemeDetails.put("minAmount", scheme.getMinAmount());
        schemeDetails.put("maxAmount", scheme.getMaxAmount());
        schemeDetails.put(
                "eligibilityCriteria",
                scheme.getEligibilityCriteria()
        );
        schemeDetails.put(
                "requiredDocuments",
                scheme.getRequiredDocuments()
        );
        schemeDetails.put("active", scheme.getActive());

        // APPLICATION DETAILS

        Map<String, Object> applicationDetails = new HashMap<>();

        applicationDetails.put("id", application.getId());
        applicationDetails.put(
                "beneficiaryId",
                application.getBeneficiaryId()
        );
        applicationDetails.put("schemeId", application.getSchemeId());
        applicationDetails.put(
                "requestedAmount",
                application.getRequestedAmount()
        );
        applicationDetails.put(
                "eligibilityScore",
                application.getEligibilityScore()
        );
        applicationDetails.put("status", application.getStatus());
        applicationDetails.put(
                "fieldOfficerStatus",
                application.getFieldOfficerStatus()
        );
        applicationDetails.put(
                "districtOfficerStatus",
                application.getDistrictOfficerStatus()
        );
        applicationDetails.put(
                "financeOfficerStatus",
                application.getFinanceOfficerStatus()
        );
        applicationDetails.put(
                "applicationDate",
                application.getApplicationDate()
        );
        applicationDetails.put(
                "disbursementDate",
                application.getDisbursementDate()
        );

        // FINAL RESPONSE

        Map<String, Object> response = new HashMap<>();

        response.put("application", applicationDetails);
        response.put("beneficiary", beneficiaryDetails);
        response.put("scheme", schemeDetails);
        response.put("documents", documents);

        return ResponseEntity.ok(response);
    }

    // ==========================================
    // GET APPLICATIONS BY BENEFICIARY
    // ==========================================

    @GetMapping("/beneficiary/{beneficiaryId}")
    public List<Application> getApplicationsByBeneficiary(
            @PathVariable Long beneficiaryId) {

        return applicationRepository
                .findByBeneficiaryId(beneficiaryId);
    }

    // ==========================================
    // CREATE APPLICATION
    // ==========================================

    @PostMapping
    public ResponseEntity<?> createApplication(
            @RequestBody Application application) {

        Beneficiary beneficiary = beneficiaryRepository
                .findById(application.getBeneficiaryId())
                .orElseThrow(() ->
                        new RuntimeException("Beneficiary not found"));

        Scheme scheme = schemeRepository
                .findById(application.getSchemeId())
                .orElseThrow(() ->
                        new RuntimeException("Scheme not found"));

        // DUPLICATE APPLICATION VALIDATION

        if (applicationRepository.existsByBeneficiaryIdAndSchemeId(
                application.getBeneficiaryId(),
                application.getSchemeId())) {

            Map<String, Object> response = new HashMap<>();

            response.put("success", false);
            response.put(
                    "message",
                    "You have already applied for this scheme"
            );

            return ResponseEntity.badRequest().body(response);
        }

        // AMOUNT VALIDATION

        Double requestedAmount = application.getRequestedAmount();

        if (requestedAmount == null) {

            Map<String, Object> response = new HashMap<>();

            response.put("success", false);
            response.put("message", "Requested amount is required");

            return ResponseEntity.badRequest().body(response);
        }

        if (requestedAmount < scheme.getMinAmount()
                || requestedAmount > scheme.getMaxAmount()) {

            Map<String, Object> response = new HashMap<>();

            response.put("success", false);
            response.put(
                    "message",
                    "Requested amount must be between ₹"
                            + scheme.getMinAmount()
                            + " and ₹"
                            + scheme.getMaxAmount()
            );

            return ResponseEntity.badRequest().body(response);
        }

        // ELIGIBILITY SCORING

        int score = eligibilityService.calculateScore(
                beneficiary,
                scheme,
                application
        );

        // SET APPLICATION DETAILS

        application.setStatus("SUBMITTED");
        application.setEligibilityScore(score);
        application.setApplicationDate(LocalDateTime.now());
        application.setDisbursementDate(null);

        // INITIAL OFFICER STATUS

        application.setFieldOfficerStatus("NOT_STARTED");
        application.setDistrictOfficerStatus("NOT_STARTED");
        application.setFinanceOfficerStatus("NOT_STARTED");

        Application savedApplication =
                applicationRepository.save(application);

        // AUDIT LOG: APPLICATION CREATED

        auditLogService.recordAction(
                savedApplication.getId(),
                "APPLICATION_CREATED",
                null,
                savedApplication.getStatus(),
                "SYSTEM",
                "New subsidy application submitted"
        );

        return ResponseEntity.ok(savedApplication);
    }

    // ==========================================
    // UPDATE APPLICATION / OFFICER STATUS
    // ==========================================

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {

        return applicationRepository.findById(id)
                .map(application -> {

                    String currentStatus = application.getStatus();

                    System.out.println("========== FINANCE DEBUG ==========");
                    System.out.println("REQUESTED STATUS = " + status);
                    System.out.println("CURRENT STATUS = " + currentStatus);
                    System.out.println(
                            "FINANCE STATUS = "
                                    + application.getFinanceOfficerStatus()
                    );
                    System.out.println("==================================");

                    // FIELD OFFICER ACCEPT

                    if ("FIELD_OFFICER_ACCEPTED"
                            .equalsIgnoreCase(status)) {

                        if (!"DOCUMENTS_VERIFIED"
                                .equalsIgnoreCase(currentStatus)
                                && !"FIELD_OFFICER_PENDING"
                                .equalsIgnoreCase(currentStatus)) {

                            return ResponseEntity.badRequest()
                                    .body(
                                            "Application is not ready for Field Officer review"
                                    );
                        }

                        application.setFieldOfficerStatus("ACCEPTED");
                        application.setStatus("DISTRICT_OFFICER_PENDING");
                        application.setDistrictOfficerStatus("PENDING");
                        application.setFinanceOfficerStatus("NOT_STARTED");

                        return ResponseEntity.ok(
                                saveWithAudit(
                                        application,
                                        currentStatus,
                                        status,
                                        "Field officer accepted the application"
                                )
                        );
                    }

                    // FIELD OFFICER REJECT

                    if ("FIELD_OFFICER_REJECTED"
                            .equalsIgnoreCase(status)) {

                        if (!"DOCUMENTS_VERIFIED"
                                .equalsIgnoreCase(currentStatus)
                                && !"FIELD_OFFICER_PENDING"
                                .equalsIgnoreCase(currentStatus)) {

                            return ResponseEntity.badRequest()
                                    .body(
                                            "Application is not ready for Field Officer review"
                                    );
                        }

                        application.setFieldOfficerStatus("REJECTED");
                        application.setStatus("FIELD_OFFICER_REJECTED");

                        return ResponseEntity.ok(
                                saveWithAudit(
                                        application,
                                        currentStatus,
                                        status,
                                        "Field officer rejected the application"
                                )
                        );
                    }

                    // DISTRICT OFFICER ACCEPT

                    if ("DISTRICT_OFFICER_ACCEPTED"
                            .equalsIgnoreCase(status)) {

                        if (!"DISTRICT_OFFICER_PENDING"
                                .equalsIgnoreCase(currentStatus)
                                && !"FIELD_OFFICER_ACCEPTED"
                                .equalsIgnoreCase(currentStatus)) {

                            return ResponseEntity.badRequest()
                                    .body(
                                            "Application is not ready for District Officer review"
                                    );
                        }

                        application.setDistrictOfficerStatus("ACCEPTED");
                        application.setStatus("FINANCE_OFFICER_PENDING");
                        application.setFinanceOfficerStatus("PENDING");

                        return ResponseEntity.ok(
                                saveWithAudit(
                                        application,
                                        currentStatus,
                                        status,
                                        "District officer accepted the application"
                                )
                        );
                    }

                    // DISTRICT OFFICER REJECT

                    if ("DISTRICT_OFFICER_REJECTED"
                            .equalsIgnoreCase(status)) {

                        if (!"DISTRICT_OFFICER_PENDING"
                                .equalsIgnoreCase(currentStatus)
                                && !"FIELD_OFFICER_ACCEPTED"
                                .equalsIgnoreCase(currentStatus)) {

                            return ResponseEntity.badRequest()
                                    .body(
                                            "Application is not ready for District Officer review"
                                    );
                        }

                        application.setDistrictOfficerStatus("REJECTED");
                        application.setStatus("DISTRICT_OFFICER_REJECTED");

                        return ResponseEntity.ok(
                                saveWithAudit(
                                        application,
                                        currentStatus,
                                        status,
                                        "District officer rejected the application"
                                )
                        );
                    }

                    // FINANCE OFFICER ACCEPT

                    if ("FINANCE_OFFICER_ACCEPTED"
                            .equalsIgnoreCase(status)) {

                        if (!"FINANCE_OFFICER_PENDING"
                                .equalsIgnoreCase(currentStatus)) {

                            return ResponseEntity.badRequest()
                                    .body(
                                            "Application is not ready for Finance Officer review"
                                    );
                        }

                        application.setFinanceOfficerStatus("ACCEPTED");
                        application.setStatus("DISBURSEMENT_PENDING");

                        return ResponseEntity.ok(
                                saveWithAudit(
                                        application,
                                        currentStatus,
                                        status,
                                        "Finance officer approved the application"
                                )
                        );
                    }

                    // FINANCE OFFICER REJECT

                    if ("FINANCE_OFFICER_REJECTED"
                            .equalsIgnoreCase(status)) {

                        if (!"FINANCE_OFFICER_PENDING"
                                .equalsIgnoreCase(currentStatus)) {

                            return ResponseEntity.badRequest()
                                    .body(
                                            "Application is not ready for Finance Officer review"
                                    );
                        }

                        application.setFinanceOfficerStatus("REJECTED");
                        application.setStatus("FINANCE_OFFICER_REJECTED");

                        return ResponseEntity.ok(
                                saveWithAudit(
                                        application,
                                        currentStatus,
                                        status,
                                        "Finance officer rejected the application"
                                )
                        );
                    }

                    // DISBURSED - RECORD DATE AND TIME

                    if ("DISBURSED".equalsIgnoreCase(status)) {

                        if (!"DISBURSEMENT_PENDING"
                                .equalsIgnoreCase(currentStatus)) {

                            return ResponseEntity.badRequest()
                                    .body(
                                            "Application is not ready for disbursement"
                                    );
                        }

                        application.setStatus("DISBURSED");
                        application.setDisbursementDate(
                                LocalDateTime.now()
                        );

                        return ResponseEntity.ok(
                                saveWithAudit(
                                        application,
                                        currentStatus,
                                        status,
                                        "Application disbursement recorded"
                                )
                        );
                    }

                    // MANUAL STATUS: FIELD OFFICER PENDING

                    if ("FIELD_OFFICER_PENDING"
                            .equalsIgnoreCase(status)) {

                        application.setStatus("FIELD_OFFICER_PENDING");
                        application.setFieldOfficerStatus("PENDING");

                        return ResponseEntity.ok(
                                saveWithAudit(
                                        application,
                                        currentStatus,
                                        status,
                                        "Application assigned for field officer review"
                                )
                        );
                    }

                    // INVALID STATUS

                    return ResponseEntity.badRequest()
                            .body("Invalid application status");
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // ==========================================
    // SAVE APPLICATION AND RECORD AUDIT LOG
    // ==========================================

    private Application saveWithAudit(
            Application application,
            String previousStatus,
            String action,
            String details) {

        Application savedApplication =
                applicationRepository.save(application);

        auditLogService.recordAction(
                savedApplication.getId(),
                action,
                previousStatus,
                savedApplication.getStatus(),
                "SYSTEM",
                details
        );

        return savedApplication;
    }

    // ==========================================
    // GET AUDIT HISTORY FOR AN APPLICATION
    // ==========================================

    @GetMapping("/{id}/audit-logs")
    public ResponseEntity<List<AuditLog>> getApplicationAuditLogs(
            @PathVariable Long id) {

        if (!applicationRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(
                auditLogService.getLogsForApplication(id)
        );
    }

    // ==========================================
    // REPAIR MISSING DISBURSEMENT TIMESTAMP
    // ==========================================

    @PutMapping("/{id}/disbursement-date")
    public ResponseEntity<?> fixDisbursementDate(
            @PathVariable Long id) {

        Optional<Application> applicationOptional =
                applicationRepository.findById(id);

        if (applicationOptional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Application application = applicationOptional.get();

        if (!"DISBURSED".equalsIgnoreCase(application.getStatus())) {
            return ResponseEntity.badRequest()
                    .body("Application is not disbursed");
        }

        if (application.getDisbursementDate() == null) {

            application.setDisbursementDate(LocalDateTime.now());

            Application savedApplication =
                    applicationRepository.save(application);

            auditLogService.recordAction(
                    savedApplication.getId(),
                    "DISBURSEMENT_DATE_REPAIRED",
                    savedApplication.getStatus(),
                    savedApplication.getStatus(),
                    "SYSTEM",
                    "Missing disbursement timestamp filled by repair endpoint"
            );

            return ResponseEntity.ok(savedApplication);
        }

        return ResponseEntity.ok(application);
    }
}