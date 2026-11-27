package com.subsidy.subsidy_management.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "applications")
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "beneficiary_id", nullable = false)
    private Long beneficiaryId;

    @Column(name = "scheme_id", nullable = false)
    private Long schemeId;

    @Column(name = "requested_amount", nullable = false)
    private Double requestedAmount;

    // Overall application status
    @Column(nullable = false)
    private String status;

    @Column(name = "eligibility_score")
    private Integer eligibilityScore;

    @Column(name = "application_date")
    private LocalDateTime applicationDate;

    // Date and time when the funds are disbursed
    @Column(name = "disbursement_date")
    private LocalDateTime disbursementDate;

    // ==========================================
    // OFFICER STATUS
    // ==========================================

    @Column(name = "field_officer_status")
    private String fieldOfficerStatus = "NOT_STARTED";

    @Column(name = "district_officer_status")
    private String districtOfficerStatus = "NOT_STARTED";

    @Column(name = "finance_officer_status")
    private String financeOfficerStatus = "NOT_STARTED";

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public Application() {
    }

    // ==========================================
    // GETTERS AND SETTERS
    // ==========================================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getBeneficiaryId() {
        return beneficiaryId;
    }

    public void setBeneficiaryId(Long beneficiaryId) {
        this.beneficiaryId = beneficiaryId;
    }

    public Long getSchemeId() {
        return schemeId;
    }

    public void setSchemeId(Long schemeId) {
        this.schemeId = schemeId;
    }

    public Double getRequestedAmount() {
        return requestedAmount;
    }

    public void setRequestedAmount(Double requestedAmount) {
        this.requestedAmount = requestedAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getEligibilityScore() {
        return eligibilityScore;
    }

    public void setEligibilityScore(Integer eligibilityScore) {
        this.eligibilityScore = eligibilityScore;
    }

    public LocalDateTime getApplicationDate() {
        return applicationDate;
    }

    public void setApplicationDate(LocalDateTime applicationDate) {
        this.applicationDate = applicationDate;
    }

    public LocalDateTime getDisbursementDate() {
        return disbursementDate;
    }

    public void setDisbursementDate(LocalDateTime disbursementDate) {
        this.disbursementDate = disbursementDate;
    }

    public String getFieldOfficerStatus() {
        return fieldOfficerStatus;
    }

    public void setFieldOfficerStatus(String fieldOfficerStatus) {
        this.fieldOfficerStatus = fieldOfficerStatus;
    }

    public String getDistrictOfficerStatus() {
        return districtOfficerStatus;
    }

    public void setDistrictOfficerStatus(String districtOfficerStatus) {
        this.districtOfficerStatus = districtOfficerStatus;
    }

    public String getFinanceOfficerStatus() {
        return financeOfficerStatus;
    }

    public void setFinanceOfficerStatus(String financeOfficerStatus) {
        this.financeOfficerStatus = financeOfficerStatus;
    }
}

