package com.subsidy.subsidy_management.service;

import com.subsidy.subsidy_management.entity.Application;
import com.subsidy.subsidy_management.entity.Beneficiary;
import com.subsidy.subsidy_management.entity.Scheme;
import org.springframework.stereotype.Service;

@Service
public class EligibilityService {

    public int calculateScore(
            Beneficiary beneficiary,
            Scheme scheme,
            Application application) {

        int score = 0;

        // 1. Age - 20 points
        if (beneficiary.getAge() != null
                && beneficiary.getAge() >= 18) {
            score += 20;
        }

        // 2. Requested amount within scheme range - 20 points
        if (application.getRequestedAmount() != null
                && application.getRequestedAmount() >= scheme.getMinAmount()
                && application.getRequestedAmount() <= scheme.getMaxAmount()) {
            score += 20;
        }

        // 3. Government ID - 20 points
        if (beneficiary.getGovernmentId() != null
                && !beneficiary.getGovernmentId().isBlank()) {
            score += 20;
        }

        // 4. Email and mobile - 10 points
        if (beneficiary.getEmail() != null
                && !beneficiary.getEmail().isBlank()
                && beneficiary.getMobileNumber() != null
                && !beneficiary.getMobileNumber().isBlank()) {
            score += 10;
        }

        // 5. Address - 10 points
        if (beneficiary.getAddress() != null
                && !beneficiary.getAddress().isBlank()) {
            score += 10;
        }

        // 6. Gender - 5 points
        if (beneficiary.getGender() != null
                && !beneficiary.getGender().isBlank()) {
            score += 5;
        }

        // 7. Active scheme - 15 points
        if (Boolean.TRUE.equals(scheme.getActive())) {
            score += 15;
        }

        return score;
    }
}