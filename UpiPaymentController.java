
package com.transactive.controller;

import com.transactive.entity.Transaction;
import com.transactive.service.UpiPaymentService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/upi")
@CrossOrigin(origins = "*")
public class UpiPaymentController {

    private final UpiPaymentService upiPaymentService;

    public UpiPaymentController(UpiPaymentService upiPaymentService) {
        this.upiPaymentService = upiPaymentService;
    }

    @PostMapping("/pay")
    public ResponseEntity<?> makePayment(
            @RequestParam String senderAccountNumber,
            @RequestParam String receiverUpiId,
            @RequestParam BigDecimal amount) {

        try {
            Transaction transaction = upiPaymentService.makePayment(
                    senderAccountNumber,
                    receiverUpiId,
                    amount
            );

            return ResponseEntity.ok(transaction);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
