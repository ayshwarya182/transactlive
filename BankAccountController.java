
package com.transactive.controller;

import com.transactive.entity.BankAccount;
import com.transactive.entity.User;
import com.transactive.repository.UserRepository;
import com.transactive.service.BankAccountService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/accounts")
@CrossOrigin(origins = "*")
public class BankAccountController {

    private final BankAccountService accountService;
    private final UserRepository userRepository;

    public BankAccountController(
            BankAccountService accountService,
            UserRepository userRepository) {
        this.accountService = accountService;
        this.userRepository = userRepository;
    }

    @PostMapping("/create/{userId}")
    public ResponseEntity<?> createAccount(@PathVariable Long userId) {

        User user = userRepository.findById(userId).orElse(null);

        if (user == null) {
            return ResponseEntity.badRequest().body("User not found");
        }

        BankAccount account = accountService.createAccount(user);

        return ResponseEntity.ok(account);
    }

    @GetMapping("/{accountNumber}")
    public ResponseEntity<?> getAccount(
            @PathVariable String accountNumber) {

        return accountService.getAccount(accountNumber)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() ->
                        ResponseEntity.notFound().build());
    }
}

