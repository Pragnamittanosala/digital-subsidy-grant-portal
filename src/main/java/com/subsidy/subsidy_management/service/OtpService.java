
package com.subsidy.subsidy_management.service;

import com.subsidy.subsidy_management.entity.OtpChallenge;
import com.subsidy.subsidy_management.repository.OtpChallengeRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class OtpService {

    private final OtpChallengeRepository repository;
    private final JavaMailSender mailSender;
    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();
    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${spring.mail.username:}")
    private String emailSender;

    @Value("${otp.expiry-minutes:5}")
    private int expiryMinutes;

    @Value("${otp.max-attempts:5}")
    private int maxAttempts;

    public OtpService(
            OtpChallengeRepository repository,
            JavaMailSender mailSender) {
        this.repository = repository;
        this.mailSender = mailSender;
    }

    public String sendOtp(String email) {
        email = email.trim().toLowerCase();

        if (emailSender == null || emailSender.isBlank()) {
            throw new IllegalStateException(
                    "Email sender is not configured.");
        }

        String otp = generateOtp();
        String challengeId = UUID.randomUUID().toString();

        OtpChallenge challenge = new OtpChallenge();
        challenge.setChallengeId(challengeId);
        challenge.setEmail(email);

        // Keep legacy database columns populated.
        // SMS is not used for this email-only flow.
        challenge.setPhone("");
        challenge.setSmsOtpHash("");

        // Store only the hashed email OTP.
        challenge.setEmailOtpHash(passwordEncoder.encode(otp));
        challenge.setCreatedAt(LocalDateTime.now());
        challenge.setExpiresAt(
                LocalDateTime.now().plusMinutes(expiryMinutes));
        challenge.setAttempts(0);
        challenge.setVerified(false);

        repository.save(challenge);

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(emailSender);
            message.setTo(email);
            message.setSubject(
                    "Government Digital Services - Email Verification");
            message.setText(
                    "Your email verification OTP is: " + otp
                            + "\n\nThis code expires in " + expiryMinutes
                            + " minutes.\nDo not share this code with anyone.");

            mailSender.send(message);
        } catch (Exception ex) {
            repository.delete(challenge);
            throw new IllegalStateException(
                    "Email delivery failed. Check email configuration.");
        }

        return challengeId;
    }

    public boolean verifyOtp(String challengeId, String emailOtp) {
        OtpChallenge challenge = repository
                .findByChallengeId(challengeId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invalid OTP challenge."));

        if (challenge.isVerified()) {
            return true;
        }

        if (!LocalDateTime.now().isBefore(challenge.getExpiresAt())) {
            throw new IllegalArgumentException(
                    "OTP expired. Please request a new OTP.");
        }

        if (challenge.getAttempts() >= maxAttempts) {
            throw new IllegalArgumentException(
                    "Maximum attempts exceeded. Request a new OTP.");
        }

        if (!passwordEncoder.matches(
                emailOtp, challenge.getEmailOtpHash())) {
            challenge.setAttempts(challenge.getAttempts() + 1);
            repository.save(challenge);

            throw new IllegalArgumentException(
                    "Incorrect OTP. Please try again.");
        }

        challenge.setVerified(true);
        repository.save(challenge);
        return true;
    }

    private String generateOtp() {
        return String.format(
                "%06d", secureRandom.nextInt(1_000_000));
    }
}