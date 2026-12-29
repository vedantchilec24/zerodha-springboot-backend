package com.zerodha.zerodha_backend;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.crypto.password.PasswordEncoder;

import com.zerodha.zerodha_backend.entity.User;
import com.zerodha.zerodha_backend.entity.PasswordResetOtp;
import com.zerodha.zerodha_backend.repository.UserRepository;
import com.zerodha.zerodha_backend.repository.PasswordResetOtpRepository;
import com.zerodha.zerodha_backend.service.EmailService;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://10.32.71.5:5173")
public class PasswordResetController {

    private final UserRepository userRepository;
    private final PasswordResetOtpRepository otpRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    private final SecureRandom random = new SecureRandom();

    public PasswordResetController(
            UserRepository userRepository,
            PasswordResetOtpRepository otpRepository,
            PasswordEncoder passwordEncoder,
            EmailService emailService) {

        this.userRepository = userRepository;
        this.otpRepository = otpRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    // Send OTP

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody OtpRequest request) {

        Optional<User> user = userRepository.findByEmail(request.email);

        if (user.isEmpty()) {
            return ResponseEntity.ok(
                    "If the account exists, an OTP will be sent.");
        }

        String otp = String.format("%06d", random.nextInt(1000000));

        PasswordResetOtp resetOtp = otpRepository.findByEmail(request.email)
                .orElse(new PasswordResetOtp());

        resetOtp.setEmail(request.email);
        resetOtp.setOtp(passwordEncoder.encode(otp));
        resetOtp.setExpiryTime(LocalDateTime.now().plusMinutes(5));
        resetOtp.setVerified(false);

        otpRepository.save(resetOtp);

        try {

            emailService.sendOtpEmail(request.email, otp);

        } catch (Exception e) {

            // Print actual error in Eclipse Console
            e.printStackTrace();

            otpRepository.deleteByEmail(request.email);

            return ResponseEntity.internalServerError()
                    .body("Unable to send OTP. Please try again.");
        }

        return ResponseEntity.ok("OTP sent successfully!");
    }

    // Verify OTP

    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(
            @RequestBody VerifyOtpRequest request) {

        Optional<PasswordResetOtp> otpData =
                otpRepository.findByEmail(request.email);

        if (otpData.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body("Invalid or expired OTP!");
        }

        PasswordResetOtp savedOtp = otpData.get();

        if (savedOtp.getExpiryTime().isBefore(LocalDateTime.now())) {

            otpRepository.deleteByEmail(request.email);

            return ResponseEntity.badRequest().body("OTP expired!");
        }

        if (!passwordEncoder.matches(request.otp, savedOtp.getOtp())) {

            return ResponseEntity.badRequest().body("Invalid OTP!");
        }

        savedOtp.setVerified(true);

        otpRepository.save(savedOtp);

        return ResponseEntity.ok("OTP verified successfully!");
    }

    // Reset Password

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(
            @RequestBody ResetPasswordRequest request) {

        Optional<PasswordResetOtp> otpData =
                otpRepository.findByEmail(request.email);

        if (otpData.isEmpty() || !otpData.get().isVerified()) {

            return ResponseEntity.badRequest()
                    .body("Please verify OTP first!");
        }

        PasswordResetOtp savedOtp = otpData.get();

        if (savedOtp.getExpiryTime().isBefore(LocalDateTime.now())) {

            otpRepository.deleteByEmail(request.email);

            return ResponseEntity.badRequest().body("OTP expired!");
        }

        if (request.newPassword == null ||
                request.newPassword.length() < 8) {

            return ResponseEntity.badRequest()
                    .body("Password must contain at least 8 characters!");
        }

        Optional<User> user =
                userRepository.findByEmail(request.email);

        if (user.isEmpty()) {

            return ResponseEntity.badRequest()
                    .body("User not found!");
        }

        User existingUser = user.get();

        existingUser.setPassword(
                passwordEncoder.encode(request.newPassword));

        userRepository.save(existingUser);

        otpRepository.deleteByEmail(request.email);

        return ResponseEntity.ok("Password reset successfully!");
    }

    // Request Classes

    public static class OtpRequest {
        public String email;
    }

    public static class VerifyOtpRequest {
        public String email;
        public String otp;
    }

    public static class ResetPasswordRequest {
        public String email;
        public String newPassword;
    }
}