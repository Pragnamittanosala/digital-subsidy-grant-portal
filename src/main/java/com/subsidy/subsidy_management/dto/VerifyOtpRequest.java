
package com.subsidy.subsidy_management.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record VerifyOtpRequest(

        @NotBlank
        String challengeId,

        @NotBlank
        @Pattern(
                regexp = "\\d{6}",
                message = "OTP must contain 6 digits"
        )
        String emailOtp

) {
}