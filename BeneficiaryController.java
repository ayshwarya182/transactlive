
package com.transactive.controller;

import com.transactive.entity.Beneficiary;
import com.transactive.entity.User;
import com.transactive.repository.UserRepository;
import com.transactive.service.BeneficiaryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/beneficiaries")
@CrossOrigin(origins = "*")
public class BeneficiaryController {

    private final BeneficiaryService beneficiaryService;
    private final UserRepository userRepository;

    public BeneficiaryController(
            BeneficiaryService beneficiaryService,
            UserRepository userRepository) {
        this.beneficiaryService = beneficiaryService;
        this.userRepository = userRepository;
    }

    @PostMapping("/add/{userId}")
    public ResponseEntity<?> addBeneficiary(
            @PathVariable Long userId,
            @RequestBody Beneficiary beneficiary) {

        User user = userRepository.findById(userId).orElse(null);

        if (user == null) {
            return ResponseEntity.badRequest().body("User not found");
        }

        beneficiary.setUser(user);

        return ResponseEntity.ok(
                beneficiaryService.addBeneficiary(beneficiary));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getBeneficiaries(
            @PathVariable Long userId) {

        User user = userRepository.findById(userId).orElse(null);

        if (user == null) {
            return ResponseEntity.badRequest().body("User not found");
        }

        return ResponseEntity.ok(
                beneficiaryService.getBeneficiaries(user));
    }
}
