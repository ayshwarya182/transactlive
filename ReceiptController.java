
package com.transactive.controller;

import com.transactive.service.ReceiptService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/receipts")
@CrossOrigin(origins = "*")
public class ReceiptController {

    private final ReceiptService receiptService;

    public ReceiptController(ReceiptService receiptService) {
        this.receiptService = receiptService;
    }

    @GetMapping("/{transactionId}")
    public ResponseEntity<?> getReceipt(
            @PathVariable Long transactionId) {

        try {
            return ResponseEntity.ok(
                    receiptService.generateReceipt(transactionId)
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
