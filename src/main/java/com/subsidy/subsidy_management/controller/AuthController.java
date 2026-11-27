package com.subsidy.subsidy_management.controller;

import com.subsidy.subsidy_management.dto.OfficerLoginRequest;
import com.subsidy.subsidy_management.dto.PasswordResetRequest;
import com.subsidy.subsidy_management.dto.ResetPasswordRequest;
import com.subsidy.subsidy_management.entity.Beneficiary;
import com.subsidy.subsidy_management.entity.Officer;
import com.subsidy.subsidy_management.entity.PasswordResetToken;
import com.subsidy.subsidy_management.repository.BeneficiaryRepository;
import com.subsidy.subsidy_management.repository.OfficerRepository;
import com.subsidy.subsidy_management.repository.PasswordResetTokenRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final BeneficiaryRepository beneficiaryRepository;
    private final OfficerRepository officerRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;

    public AuthController(
            BeneficiaryRepository beneficiaryRepository,
            OfficerRepository officerRepository,
            PasswordResetTokenRepository passwordResetTokenRepository) {

        this.beneficiaryRepository = beneficiaryRepository;
        this.officerRepository = officerRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
    }

    // =========================
    // BENEFICIARY LOGIN
    // =========================

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(
            @RequestBody Map<String, String> loginRequest) {

        String email = loginRequest.get("email");
        String password = loginRequest.get("password");

        Map<String, Object> response = new HashMap<>();

        if (email == null || password == null) {

            response.put("success", false);
            response.put("message",
                    "Email and password are required");

            return ResponseEntity
                    .badRequest()
                    .body(response);
        }

        return beneficiaryRepository.findByEmail(email)
                .map(beneficiary -> {

                    if (beneficiary.getPassword().equals(password)) {

                        response.put("success", true);
                        response.put("message",
                                "Login successful");
                        response.put("beneficiaryId",
                                beneficiary.getId());
                        response.put("name",
                                beneficiary.getName());
                        response.put("email",
                                beneficiary.getEmail());

                        return ResponseEntity.ok(response);

                    } else {

                        response.put("success", false);
                        response.put("message",
                                "Invalid email or password");

                        return ResponseEntity
                                .status(401)
                                .body(response);
                    }
                })
                .orElseGet(() -> {

                    response.put("success", false);
                    response.put("message",
                            "Invalid email or password");

                    return ResponseEntity
                            .status(401)
                            .body(response);
                });
    }

    // =========================
    // OFFICER LOGIN
    // =========================

    @PostMapping("/officer/login")
    public ResponseEntity<Map<String, Object>> officerLogin(
            @RequestBody OfficerLoginRequest request) {

        Map<String, Object> response = new HashMap<>();

        String email = request.getEmail();
        String password = request.getPassword();
        String role = request.getRole();

        // Check required fields
        if (email == null || email.isBlank()
                || password == null || password.isBlank()
                || role == null || role.isBlank()) {

            response.put("success", false);
            response.put("message",
                    "Email, password and officer role are required");

            return ResponseEntity
                    .badRequest()
                    .body(response);
        }

        // Find officer by email
        return officerRepository.findByEmail(email)
                .map(officer -> {

                    // Check account status
                    if (!officer.isActive()) {

                        response.put("success", false);
                        response.put("message",
                                "Officer account is inactive");

                        return ResponseEntity
                                .status(403)
                                .body(response);
                    }

                    // Check password
                    if (!officer.getPassword().equals(password)) {

                        response.put("success", false);
                        response.put("message",
                                "Invalid officer email or password");

                        return ResponseEntity
                                .status(401)
                                .body(response);
                    }

                    // Check selected role
                    if (!officer.getRole().equals(role)) {

                        response.put("success", false);
                        response.put("message",
                                "Selected officer role does not match the account");

                        return ResponseEntity
                                .status(401)
                                .body(response);
                    }

                    // Login successful
                    response.put("success", true);
                    response.put("message",
                            "Officer login successful");
                    response.put("officerId",
                            officer.getId());
                    response.put("name",
                            officer.getName());
                    response.put("email",
                            officer.getEmail());
                    response.put("role",
                            officer.getRole());

                    return ResponseEntity.ok(response);
                })
                .orElseGet(() -> {

                    response.put("success", false);
                    response.put("message",
                            "Officer account not found");

                    return ResponseEntity
                            .status(404)
                            .body(response);
                });
    }

    // =========================
    // FORGOT PASSWORD
    // =========================

    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, Object>> forgotPassword(
            @RequestBody PasswordResetRequest request) {

        Map<String, Object> response = new HashMap<>();

        String email = request.getEmail();

        // Check whether email is provided
        if (email == null || email.isBlank()) {

            response.put("success", false);
            response.put("message", "Email is required");

            return ResponseEntity
                    .badRequest()
                    .body(response);
        }

        // Check whether beneficiary exists
        return beneficiaryRepository.findByEmail(email)
                .map(beneficiary -> {

                    // Delete old reset token
                    passwordResetTokenRepository
                            .deleteByEmail(email);

                    // Generate new token
                    String token =
                            UUID.randomUUID().toString();

                    // Create reset token object
                    PasswordResetToken resetToken =
                            new PasswordResetToken();

                    resetToken.setEmail(email);
                    resetToken.setToken(token);

                    // Token valid for 15 minutes
                    resetToken.setExpiryTime(
                            LocalDateTime.now()
                                    .plusMinutes(15));

                    // Save token in database
                    passwordResetTokenRepository
                            .save(resetToken);

                    // Response
                    response.put("success", true);
                    response.put("message",
                            "Password reset token generated");

                    // Temporary: return token for Postman testing
                    response.put("token", token);

                    return ResponseEntity
                            .ok(response);
                })
                .orElseGet(() -> {

                    response.put("success", false);
                    response.put("message",
                            "No account found with this email address");

                    return ResponseEntity
                            .status(404)
                            .body(response);
                });
    }

    // =========================
    // RESET PASSWORD
    // =========================

    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, Object>> resetPassword(
            @RequestBody ResetPasswordRequest request) {

        Map<String, Object> response = new HashMap<>();

        String email = request.getEmail();
        String token = request.getToken();
        String newPassword = request.getNewPassword();

        // Check required fields
        if (email == null || email.isBlank()
                || token == null || token.isBlank()
                || newPassword == null || newPassword.isBlank()) {

            response.put("success", false);
            response.put("message",
                    "Email, token and new password are required");

            return ResponseEntity
                    .badRequest()
                    .body(response);
        }

        // Check password length
        if (newPassword.length() < 6) {

            response.put("success", false);
            response.put("message",
                    "Password must contain at least 6 characters");

            return ResponseEntity
                    .badRequest()
                    .body(response);
        }

        // Find reset token
        return passwordResetTokenRepository
                .findByToken(token)
                .map(resetToken -> {

                    // Check email matches token
                    if (!resetToken.getEmail().equals(email)) {

                        response.put("success", false);
                        response.put("message",
                                "Invalid reset token");

                        return ResponseEntity
                                .status(401)
                                .body(response);
                    }

                    // Check token expiry
                    if (resetToken.getExpiryTime()
                            .isBefore(LocalDateTime.now())) {

                        response.put("success", false);
                        response.put("message",
                                "Reset token has expired");

                        return ResponseEntity
                                .status(401)
                                .body(response);
                    }

                    // Find beneficiary
                    return beneficiaryRepository
                            .findByEmail(email)
                            .map(beneficiary -> {

                                // Update password
                                beneficiary
                                        .setPassword(newPassword);

                                // Save beneficiary
                                beneficiaryRepository
                                        .save(beneficiary);

                                // Delete used token
                                passwordResetTokenRepository
                                        .deleteByToken(token);

                                response.put("success", true);
                                response.put("message",
                                        "Password reset successful");

                                return ResponseEntity
                                        .ok(response);
                            })
                            .orElseGet(() -> {

                                response.put("success", false);
                                response.put("message",
                                        "No account found with this email address");

                                return ResponseEntity
                                        .status(404)
                                        .body(response);
                            });
                })
                .orElseGet(() -> {

                    response.put("success", false);
                    response.put("message",
                            "Invalid reset token");

                    return ResponseEntity
                            .status(401)
                            .body(response);
                });
    }
}
