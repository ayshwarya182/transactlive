
package com.transactive.controller;

import com.transactive.service.OtpService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/otp")
@CrossOrigin(origins = "*")
public class OtpController {

    private final OtpService otpService;

    public OtpController(OtpService otpService) {
        this.otpService = otpService;
    }

    @PostMapping("/generate")
    public ResponseEntity<?> generateOtp(
            @RequestParam String email) {

        String otp = otpService.generateOtp(email);

        return ResponseEntity.ok(
                Map.of(
                        "message", "OTP generated successfully",
                        "otp", otp
                )
        );
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verifyOtp(
            @RequestParam String email,
            @RequestParam String otp) {

        boolean verified = otpService.verifyOtp(email, otp);

        if (verified) {
            return ResponseEntity.ok(
                    Map.of("message", "OTP verified successfully")
            );
        }

        return ResponseEntity.badRequest().body(
                Map.of("message", "Invalid OTP")
        );
    }
}
