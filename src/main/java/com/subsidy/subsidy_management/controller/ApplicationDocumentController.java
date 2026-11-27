package com.subsidy.subsidy_management.controller;

import com.subsidy.subsidy_management.entity.Application;
import com.subsidy.subsidy_management.entity.ApplicationDocument;
import com.subsidy.subsidy_management.entity.Scheme;
import com.subsidy.subsidy_management.repository.ApplicationDocumentRepository;
import com.subsidy.subsidy_management.repository.ApplicationRepository;
import com.subsidy.subsidy_management.repository.SchemeRepository;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/application-documents")
@CrossOrigin(origins = "*")
public class ApplicationDocumentController {

    private final ApplicationDocumentRepository documentRepository;
    private final ApplicationRepository applicationRepository;
    private final SchemeRepository schemeRepository;

    public ApplicationDocumentController(
            ApplicationDocumentRepository documentRepository,
            ApplicationRepository applicationRepository,
            SchemeRepository schemeRepository) {

        this.documentRepository = documentRepository;
        this.applicationRepository = applicationRepository;
        this.schemeRepository = schemeRepository;
    }

    // ==========================================
    // GET ALL DOCUMENTS
    // ==========================================

    @GetMapping
    public List<ApplicationDocument> getAllDocuments() {
        return documentRepository.findAll();
    }

    // ==========================================
    // GET DOCUMENT BY ID
    // ==========================================

    @GetMapping("/{id}")
    public ResponseEntity<ApplicationDocument> getDocumentById(
            @PathVariable Long id) {

        return documentRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ==========================================
    // VIEW UPLOADED DOCUMENT
    // ==========================================

    @GetMapping("/{id}/view")
    public ResponseEntity<Resource> viewDocument(
            @PathVariable Long id) {

        Optional<ApplicationDocument> documentOptional =
                documentRepository.findById(id);

        if (documentOptional.isEmpty()) {

            return ResponseEntity
                    .notFound()
                    .build();
        }

        ApplicationDocument document =
                documentOptional.get();

        try {

            Path filePath =
                    Paths.get(
                            document.getDocumentPath()
                    );

            Resource resource =
                    new UrlResource(
                            filePath.toUri()
                    );

            if (!resource.exists()
                    || !resource.isReadable()) {

                return ResponseEntity
                        .notFound()
                        .build();
            }

            String contentType =
                    Files.probeContentType(filePath);

            if (contentType == null) {

                contentType =
                        "application/octet-stream";
            }

            return ResponseEntity.ok()
                    .contentType(
                            MediaType.parseMediaType(
                                    contentType
                            )
                    )
                    .header(
                            HttpHeaders.CONTENT_DISPOSITION,
                            "inline; filename=\"" +
                                    document.getDocumentName() +
                                    "\""
                    )
                    .body(resource);

        } catch (Exception e) {

            return ResponseEntity
                    .internalServerError()
                    .build();
        }
    }

    // ==========================================
    // GET DOCUMENTS BY APPLICATION ID
    // ==========================================

    @GetMapping("/application/{applicationId}")
    public List<ApplicationDocument> getDocumentsByApplication(
            @PathVariable Long applicationId) {

        return documentRepository.findByApplicationId(applicationId);
    }

    // ==========================================
    // GET DOCUMENTS BY STATUS
    // ==========================================

    @GetMapping("/status/{status}")
    public List<ApplicationDocument> getDocumentsByStatus(
            @PathVariable String status) {

        return documentRepository.findByStatus(status);
    }

    // ==========================================
    // CHECK DOCUMENT VERIFICATION STATUS
    // ==========================================

    @GetMapping("/application/{applicationId}/verification-status")
    public ResponseEntity<?> checkVerificationStatus(
            @PathVariable Long applicationId) {

        Application application =
                applicationRepository.findById(applicationId)
                        .orElse(null);

        if (application == null) {

            return ResponseEntity
                    .notFound()
                    .build();
        }

        Scheme scheme =
                schemeRepository.findById(
                        application.getSchemeId()
                ).orElse(null);

        if (scheme == null) {

            return ResponseEntity
                    .notFound()
                    .build();
        }

        List<String> requiredDocuments =
                getRequiredDocuments(scheme);

        List<ApplicationDocument> uploadedDocuments =
                documentRepository.findByApplicationId(
                        applicationId
                );

        List<String> missingDocuments =
                new ArrayList<>();

        for (String requiredDocument :
                requiredDocuments) {

            boolean found = false;

            for (ApplicationDocument uploadedDocument :
                    uploadedDocuments) {

                if (requiredDocument.equalsIgnoreCase(
                        uploadedDocument.getDocumentType().trim()
                )) {

                    found = true;
                    break;
                }
            }

            if (!found) {

                missingDocuments.add(
                        requiredDocument
                );
            }
        }

        List<String> unverifiedDocuments =
                new ArrayList<>();

        for (String requiredDocument :
                requiredDocuments) {

            boolean verified = false;

            for (ApplicationDocument uploadedDocument :
                    uploadedDocuments) {

                if (requiredDocument.equalsIgnoreCase(
                        uploadedDocument.getDocumentType().trim()
                )) {

                    if ("VERIFIED".equalsIgnoreCase(
                            uploadedDocument.getStatus()
                    )) {

                        verified = true;
                    }

                    break;
                }
            }

            if (!verified) {

                unverifiedDocuments.add(
                        requiredDocument
                );
            }
        }

        boolean allRequiredDocumentsUploaded =
                missingDocuments.isEmpty();

        boolean allRequiredDocumentsVerified =
                allRequiredDocumentsUploaded
                        && unverifiedDocuments.isEmpty();

        int verifiedRequiredDocuments = 0;

        for (String requiredDocument :
                requiredDocuments) {

            for (ApplicationDocument uploadedDocument :
                    uploadedDocuments) {

                if (requiredDocument.equalsIgnoreCase(
                        uploadedDocument.getDocumentType().trim()
                )) {

                    if ("VERIFIED".equalsIgnoreCase(
                            uploadedDocument.getStatus()
                    )) {

                        verifiedRequiredDocuments++;
                    }

                    break;
                }
            }
        }

        Map<String, Object> response =
                new HashMap<>();

        response.put(
                "applicationId",
                applicationId
        );

        response.put(
                "schemeId",
                scheme.getId()
        );

        response.put(
                "schemeName",
                scheme.getSchemeName()
        );

        response.put(
                "requiredDocuments",
                requiredDocuments
        );

        response.put(
                "totalRequiredDocuments",
                requiredDocuments.size()
        );

        response.put(
                "verifiedRequiredDocuments",
                verifiedRequiredDocuments
        );

        response.put(
                "missingDocuments",
                missingDocuments
        );

        response.put(
                "unverifiedDocuments",
                unverifiedDocuments
        );

        response.put(
                "allRequiredDocumentsUploaded",
                allRequiredDocumentsUploaded
        );

        response.put(
                "allRequiredDocumentsVerified",
                allRequiredDocumentsVerified
        );

        return ResponseEntity.ok(response);
    }

    // ==========================================
    // CHECK REQUIRED DOCUMENTS FOR APPLICATION
    // ==========================================

    @GetMapping("/application/{applicationId}/required-documents-status")
    public ResponseEntity<?> checkRequiredDocuments(
            @PathVariable Long applicationId) {

        return applicationRepository.findById(applicationId)
                .map(application -> {

                    return schemeRepository
                            .findById(application.getSchemeId())
                            .map(scheme -> {

                                List<String> requiredDocuments =
                                        getRequiredDocuments(scheme);

                                List<ApplicationDocument> uploadedDocuments =
                                        documentRepository
                                                .findByApplicationId(
                                                        applicationId
                                                );

                                List<String> uploadedDocumentTypes =
                                        new ArrayList<>();

                                for (ApplicationDocument document :
                                        uploadedDocuments) {

                                    uploadedDocumentTypes.add(
                                            document.getDocumentType()
                                                    .trim()
                                    );
                                }

                                List<String> missingDocuments =
                                        new ArrayList<>();

                                for (String requiredDocument :
                                        requiredDocuments) {

                                    boolean found = false;

                                    for (String uploadedDocument :
                                            uploadedDocumentTypes) {

                                        if (requiredDocument
                                                .equalsIgnoreCase(
                                                        uploadedDocument
                                                )) {

                                            found = true;
                                            break;
                                        }
                                    }

                                    if (!found) {

                                        missingDocuments.add(
                                                requiredDocument
                                        );
                                    }
                                }

                                boolean allRequiredDocumentsUploaded =
                                        missingDocuments.isEmpty();

                                Map<String, Object> response =
                                        new HashMap<>();

                                response.put(
                                        "applicationId",
                                        applicationId
                                );

                                response.put(
                                        "schemeId",
                                        scheme.getId()
                                );

                                response.put(
                                        "schemeName",
                                        scheme.getSchemeName()
                                );

                                response.put(
                                        "requiredDocuments",
                                        requiredDocuments
                                );

                                response.put(
                                        "uploadedDocuments",
                                        uploadedDocumentTypes
                                );

                                response.put(
                                        "missingDocuments",
                                        missingDocuments
                                );

                                response.put(
                                        "allRequiredDocumentsUploaded",
                                        allRequiredDocumentsUploaded
                                );

                                return ResponseEntity.ok(response);

                            })
                            .orElse(
                                    ResponseEntity
                                            .notFound()
                                            .build()
                            );

                })
                .orElse(
                        ResponseEntity
                                .notFound()
                                .build()
                );
    }

    // ==========================================
    // GET REQUIRED DOCUMENTS FROM SCHEME
    // ==========================================

    private List<String> getRequiredDocuments(
            Scheme scheme) {

        List<String> requiredDocuments =
                new ArrayList<>();

        if (scheme.getRequiredDocuments() != null
                && !scheme.getRequiredDocuments().isBlank()) {

            String[] documents =
                    scheme.getRequiredDocuments()
                            .split(",");

            for (String document :
                    documents) {

                if (!document.trim().isBlank()) {

                    requiredDocuments.add(
                            document.trim()
                    );
                }
            }
        }

        return requiredDocuments;
    }

    // ==========================================
    // ADD DOCUMENT INFORMATION
    // ==========================================

    @PostMapping
    public ResponseEntity<ApplicationDocument> uploadDocument(
            @RequestBody ApplicationDocument document) {

        document.setStatus("PENDING");
        document.setUploadedAt(LocalDateTime.now());

        ApplicationDocument savedDocument =
                documentRepository.save(document);

        return ResponseEntity.ok(savedDocument);
    }

    // ==========================================
    // UPLOAD ACTUAL PDF / IMAGE FILE
    // ==========================================

    @PostMapping("/upload")
    public ResponseEntity<?> uploadFile(
            @RequestParam Long applicationId,
            @RequestParam String documentType,
            @RequestParam("file") MultipartFile file) {

        try {

            Application application =
                    applicationRepository.findById(applicationId)
                            .orElse(null);

            if (application == null) {

                return ResponseEntity
                        .badRequest()
                        .body("Application not found");
            }

            Scheme scheme =
                    schemeRepository.findById(
                            application.getSchemeId()
                    ).orElse(null);

            if (scheme == null) {

                return ResponseEntity
                        .badRequest()
                        .body("Scheme not found");
            }

            List<String> requiredDocuments =
                    getRequiredDocuments(scheme);

            String requestedDocumentType =
                    documentType.trim();

            boolean documentRequired =
                    false;

            for (String requiredDocument :
                    requiredDocuments) {

                if (requiredDocument.equalsIgnoreCase(
                        requestedDocumentType)) {

                    documentRequired = true;
                    break;
                }
            }

            if (!documentRequired) {

                return ResponseEntity
                        .badRequest()
                        .body(
                                "This document type is not required "
                                        + "for the selected scheme"
                        );
            }

            boolean alreadyUploaded =
                    documentRepository
                            .findByApplicationIdAndDocumentType(
                                    applicationId,
                                    requestedDocumentType
                            )
                            .isPresent();

            if (alreadyUploaded) {

                return ResponseEntity
                        .badRequest()
                        .body(
                                "This document type has already "
                                        + "been uploaded"
                        );
            }

            if (file.isEmpty()) {

                return ResponseEntity
                        .badRequest()
                        .body("Please select a file");
            }

            String projectDirectory =
                    System.getProperty("user.dir");

            File uploadDirectory =
                    new File(projectDirectory, "uploads");

            if (!uploadDirectory.exists()) {
                uploadDirectory.mkdirs();
            }

            String originalFileName =
                    file.getOriginalFilename();

            if (originalFileName == null
                    || originalFileName.isBlank()) {

                return ResponseEntity
                        .badRequest()
                        .body("Invalid file name");
            }

            String fileName =
                    System.currentTimeMillis()
                            + "_"
                            + originalFileName;

            File destination =
                    new File(uploadDirectory, fileName);

            file.transferTo(destination);

            ApplicationDocument document =
                    new ApplicationDocument();

            document.setApplicationId(applicationId);

            document.setDocumentType(
                    requestedDocumentType
            );

            document.setDocumentName(
                    originalFileName
            );

            document.setDocumentPath(
                    destination.getAbsolutePath()
            );

            document.setStatus("PENDING");

            document.setUploadedAt(
                    LocalDateTime.now()
            );

            ApplicationDocument savedDocument =
                    documentRepository.save(document);

            return ResponseEntity.ok(savedDocument);

        } catch (Exception e) {

            return ResponseEntity
                    .internalServerError()
                    .body(
                            "File upload failed: "
                                    + e.getMessage()
                    );
        }
    }

    // ==========================================
    // VERIFY OR REJECT DOCUMENT
    // ==========================================

    @PutMapping("/{id}/status")
    public ResponseEntity<ApplicationDocument> updateDocumentStatus(
            @PathVariable Long id,
            @RequestParam String status,
            @RequestParam(required = false) String remarks) {

        return documentRepository.findById(id)
                .map(document -> {

                    // ==========================================
                    // UPDATE DOCUMENT STATUS
                    // ==========================================

                    document.setStatus(status);

                    if (remarks != null) {

                        document.setVerificationRemarks(
                                remarks
                        );
                    }

                    ApplicationDocument updatedDocument =
                            documentRepository.save(document);


                    // ==========================================
                    // FIND APPLICATION
                    // ==========================================

                    Long applicationId =
                            document.getApplicationId();

                    Application application =
                            applicationRepository
                                    .findById(applicationId)
                                    .orElse(null);

                    if (application == null) {

                        return ResponseEntity.ok(
                                updatedDocument
                        );
                    }


                    // ==========================================
                    // FIND SCHEME
                    // ==========================================

                    Scheme scheme =
                            schemeRepository
                                    .findById(
                                            application.getSchemeId()
                                    )
                                    .orElse(null);

                    if (scheme == null) {

                        return ResponseEntity.ok(
                                updatedDocument
                        );
                    }


                    // ==========================================
                    // GET REQUIRED DOCUMENTS
                    // ==========================================

                    List<String> requiredDocuments =
                            getRequiredDocuments(scheme);


                    // ==========================================
                    // GET ALL UPLOADED DOCUMENTS
                    // ==========================================

                    List<ApplicationDocument> uploadedDocuments =
                            documentRepository
                                    .findByApplicationId(
                                            applicationId
                                    );


                    // ==========================================
                    // CHECK IF ANY REQUIRED DOCUMENT IS REJECTED
                    // ==========================================

                    boolean requiredDocumentRejected =
                            false;

                    for (String requiredDocument :
                            requiredDocuments) {

                        for (ApplicationDocument uploadedDocument :
                                uploadedDocuments) {

                            if (requiredDocument
                                    .equalsIgnoreCase(
                                            uploadedDocument
                                                    .getDocumentType()
                                                    .trim()
                                    )
                                    && "REJECTED"
                                    .equalsIgnoreCase(
                                            uploadedDocument
                                                    .getStatus()
                                    )) {

                                requiredDocumentRejected = true;

                                break;
                            }
                        }

                        if (requiredDocumentRejected) {
                            break;
                        }
                    }


                    // ==========================================
                    // IF DOCUMENT REJECTED
                    // ==========================================

                    if (requiredDocumentRejected) {

                        application.setStatus(
                                "DOCUMENT_REJECTED"
                        );

                        applicationRepository.save(
                                application
                        );

                        return ResponseEntity.ok(
                                updatedDocument
                        );
                    }


                    // ==========================================
                    // CHECK ALL REQUIRED DOCUMENTS VERIFIED
                    // ==========================================

                    boolean allRequiredDocumentsVerified =
                            !requiredDocuments.isEmpty();


                    for (String requiredDocument :
                            requiredDocuments) {

                        boolean verified = false;

                        for (ApplicationDocument uploadedDocument :
                                uploadedDocuments) {

                            if (requiredDocument
                                    .equalsIgnoreCase(
                                            uploadedDocument
                                                    .getDocumentType()
                                                    .trim()
                                    )
                                    && "VERIFIED"
                                    .equalsIgnoreCase(
                                            uploadedDocument
                                                    .getStatus()
                                    )) {

                                verified = true;

                                break;
                            }
                        }


                        if (!verified) {

                            allRequiredDocumentsVerified =
                                    false;

                            break;
                        }
                    }


                    // ==========================================
                    // ALL DOCUMENTS VERIFIED
                    // ==========================================

                    if (allRequiredDocumentsVerified) {

                        application.setStatus(
                                "DOCUMENTS_VERIFIED"
                        );

                        applicationRepository.save(
                                application
                        );
                    }


                    return ResponseEntity.ok(
                            updatedDocument
                    );

                })
                .orElse(
                        ResponseEntity
                                .notFound()
                                .build()
                );
    }

    // ==========================================
    // DELETE DOCUMENT
    // ==========================================

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDocument(
            @PathVariable Long id) {

        if (!documentRepository.existsById(id)) {

            return ResponseEntity
                    .notFound()
                    .build();
        }

        documentRepository.deleteById(id);

        return ResponseEntity
                .noContent()
                .build();
    }
}
