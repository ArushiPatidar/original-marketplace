package com.marketplace.controllers;

import com.marketplace.entity.Authentication;
import com.marketplace.repository.AuthenticationRepo;
import com.marketplace.repository.UserRepo;
import com.marketplace.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.sql.Timestamp;
import java.util.Optional;

@RestController
public class GenerateOtp {

    // Constants for better maintainability
    private static final int OTP_MIN = 1000;
    private static final int OTP_MAX = 9999;
    private static final long OTP_COOLDOWN_SECONDS = 60;
    private static final int MAX_OTP_GENERATION_ATTEMPTS = 5;
    private static final long BLOCK_DURATION_MINUTES = 15;

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private AuthenticationRepo authenticationRepo;

    @Autowired
    private EmailService emailService;

    /**
     * Main endpoint to generate and send OTP
     * @param authType either "signup" or "login"
     * @param email user's email address
     * @return response message with appropriate status
     */
    @PostMapping("/generate-otp")
    public ResponseEntity<String> generateOtp(
            @RequestParam String authType,
            @RequestParam String email) {

        Optional<Integer> userId = userRepo.findByEmail(email);

        if ("signup".equals(authType)) {
            return handleSignup(email, userId);
        } else if ("login".equals(authType)) {
            return handleLogin(email, userId);
        }

        return ResponseEntity.badRequest().body("Invalid authentication type");
    }

    /**
     * Handle signup flow
     */
    private ResponseEntity<String> handleSignup(String email, Optional<Integer> userId) {
        if (userId.isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Email already exists");
        }
        return processOtpGeneration(email);
    }

    /**
     * Handle login flow
     */
    private ResponseEntity<String> handleLogin(String email, Optional<Integer> userId) {
        if (userId.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Email not found");
        }
        return processOtpGeneration(email);
    }

    /**
     * Process OTP generation with rate limiting and blocking logic
     */
    private ResponseEntity<String> processOtpGeneration(String email) {
        Optional<Authentication> authRecord = authenticationRepo.findByEmail(email);

        if (authRecord.isPresent()) {
            return handleExistingAuthRecord(email, authRecord.get());
        } else {
            return createNewAuthRecordAndSendOtp(email);
        }
    }

    /**
     * Handle OTP generation for existing authentication record
     */
    private ResponseEntity<String> handleExistingAuthRecord(String email, Authentication auth) {
        // Check if account is blocked
        if (auth.getBlockedAt() != null) {
            return handleBlockedAccount(email, auth);
        }

        // Check OTP cooldown period
        if (auth.getLatestOtpCreatedAt() != null) {
            long secondsSinceLastOtp = calculateSecondsSince(auth.getLatestOtpCreatedAt());

            if (secondsSinceLastOtp < OTP_COOLDOWN_SECONDS) {
                long remainingSeconds = OTP_COOLDOWN_SECONDS - secondsSinceLastOtp;
                return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                        .body(String.format("OTP already sent. Please try again after %d seconds.", remainingSeconds));
            }
        }

        // Check if max attempts reached
        Integer currentCount = auth.getOtpGeneratedCount();
        if (currentCount != null && currentCount >= MAX_OTP_GENERATION_ATTEMPTS) {
            blockAccount(auth);
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(String.format("Account blocked due to multiple OTP requests. Please try again after %d minutes.", BLOCK_DURATION_MINUTES));
        }

        // Generate and send OTP
        int newCount = (currentCount == null ? 0 : currentCount) + 1;
        return generateAndSendOtp(email, auth, newCount);
    }

    /**
     * Handle blocked account - check if block period has expired
     */
    private ResponseEntity<String> handleBlockedAccount(String email, Authentication auth) {
        long minutesSinceBlocked = calculateMinutesSince(auth.getBlockedAt());

        if (minutesSinceBlocked < BLOCK_DURATION_MINUTES) {
            long remainingMinutes = BLOCK_DURATION_MINUTES - minutesSinceBlocked;
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(String.format("Account is blocked. Please try again after %d minutes.", remainingMinutes));
        }

        // Unblock account and reset counter
        unblockAccount(auth);
        return generateAndSendOtp(email, auth, 1);
    }

    /**
     * Create new authentication record and send OTP
     */
    private ResponseEntity<String> createNewAuthRecordAndSendOtp(String email) {
        Authentication newAuth = new Authentication(email);
        return generateAndSendOtp(email, newAuth, 1);
    }

    /**
     * Generate OTP, send email, and save authentication record
     */
    private ResponseEntity<String> generateAndSendOtp(String email, Authentication auth, int otpCount) {
        String otp = generateRandomOtp();

        boolean emailSent = emailService.sendOtpEmail(email, otp);
        if (!emailSent) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to send OTP. Please try again.");
        }

        // Update authentication record
        auth.setOtp(otp);
        auth.setOtpDeleteNull();
        auth.setOtpGeneratedCount(otpCount);
        auth.setLatestOtpCreatedAt(new Timestamp(System.currentTimeMillis()));
        authenticationRepo.save(auth);

        return ResponseEntity.ok("OTP sent successfully.");
    }

    /**
     * Generate a random 4-digit OTP
     */
    private String generateRandomOtp() {
        int otp = (int) (Math.random() * (OTP_MAX - OTP_MIN + 1)) + OTP_MIN;
        return String.valueOf(otp);
    }

    /**
     * Block an account by setting blocked timestamp
     */
    private void blockAccount(Authentication auth) {
        auth.setBlockedAt();
        authenticationRepo.save(auth);
    }

    /**
     * Unblock an account and reset generation count
     */
    private void unblockAccount(Authentication auth) {
        auth.setBlockedAtNull();
        auth.setOtpGeneratedCount(0);
        auth.setOtpVerificationCount(0);
    }

    /**
     * Calculate seconds elapsed since given timestamp
     */
    private long calculateSecondsSince(Timestamp timestamp) {
        Timestamp now = new Timestamp(System.currentTimeMillis());
        return (now.getTime() - timestamp.getTime()) / 1000;
    }

    /**
     * Calculate minutes elapsed since given timestamp
     */
    private long calculateMinutesSince(Timestamp timestamp) {
        Timestamp now = new Timestamp(System.currentTimeMillis());
        return (now.getTime() - timestamp.getTime()) / (60 * 1000);
    }
}
