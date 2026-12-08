
package com.transactive.service;

import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OtpService {

    private final SecureRandom random = new SecureRandom();

    private final Map<String, String> otpStorage =
            new ConcurrentHashMap<>();

    public String generateOtp(String email) {

        String otp = String.format("%06d", random.nextInt(1000000));

        otpStorage.put(email, otp);

        return otp;
    }

    public boolean verifyOtp(String email, String otp) {

        String savedOtp = otpStorage.get(email);

        if (savedOtp != null && savedOtp.equals(otp)) {
            otpStorage.remove(email);
            return true;
        }

        return false;
    }
}
