
package com.subsidy.subsidy_management.controller;

import com.subsidy.subsidy_management.dto.SendOtpRequest;
import com.subsidy.subsidy_management.dto.VerifyOtpRequest;
import com.subsidy.subsidy_management.service.OtpService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/otp")
public class OtpController {

    private final OtpService otpService;

    public OtpController(OtpService otpService) {
        this.otpService = otpService;
    }

    @PostMapping("/send")
    public ResponseEntity<Map<String, Object>> sendOtp(
            @Valid @RequestBody SendOtpRequest request) {
        try {
            String challengeId =
                    otpService.sendOtp(request.email());

            return ResponseEntity.ok(Map.of(
                    "message", "OTP sent to your email address.",
                    "challengeId", challengeId,
                    "expiresInSeconds", 300
            ));
        } catch (Exception ex) {
            System.err.println("OTP send failed: "
                    + ex.getClass().getSimpleName());

            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(Map.of(
                            "message",
                            "Could not send OTP. Check email configuration."
                    ));
        }
    }

    @PostMapping("/verify")
    public ResponseEntity<Map<String, Object>> verifyOtp(
            @Valid @RequestBody VerifyOtpRequest request) {
        try {
            boolean verified = otpService.verifyOtp(
                    request.challengeId(),
                    request.emailOtp());

            return ResponseEntity.ok(Map.of(
                    "verified", verified,
                    "message", "Email OTP verified successfully."
            ));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of(
                    "verified", false,
                    "message", ex.getMessage()
            ));
        }
    }
}