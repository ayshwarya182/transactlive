
package com.transactive.controller;

import com.transactive.entity.Transaction;
import com.transactive.service.TransactionService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@CrossOrigin(origins = "*")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    // Money Transfer
    @PostMapping("/transfer")
    public ResponseEntity<?> transfer(
            @RequestParam String senderAccount,
            @RequestParam String receiverAccount,
            @RequestParam BigDecimal amount) {
        try {
            Transaction transaction = transactionService.transfer(
                    senderAccount, receiverAccount, amount);
            return ResponseEntity.ok(transaction);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Money Deposit
    @PostMapping("/deposit")
    public ResponseEntity<?> deposit(
            @RequestParam String accountNumber,
            @RequestParam BigDecimal amount) {
        try {
            Transaction transaction = transactionService.deposit(
                    accountNumber, amount);
            return ResponseEntity.ok(transaction);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Money Withdrawal
    @PostMapping("/withdraw")
    public ResponseEntity<?> withdraw(
            @RequestParam String accountNumber,
            @RequestParam BigDecimal amount) {
        try {
            Transaction transaction = transactionService.withdraw(
                    accountNumber, amount);
            return ResponseEntity.ok(transaction);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Transaction History
    @GetMapping("/history/{accountNumber}")
    public ResponseEntity<List<Transaction>> getTransactionHistory(
            @PathVariable String accountNumber) {

        List<Transaction> transactions =
                transactionService.getTransactionHistory(accountNumber);

        return ResponseEntity.ok(transactions);
    }
}
