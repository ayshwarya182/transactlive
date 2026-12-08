
package com.transactive.service;

import com.transactive.entity.BankAccount;
import com.transactive.entity.Transaction;
import com.transactive.repository.BankAccountRepository;
import com.transactive.repository.TransactionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class TransactionService {

    private final BankAccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public TransactionService(
            BankAccountRepository accountRepository,
            TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    // Money Transfer
    @Transactional
    public Transaction transfer(
            String senderNumber,
            String receiverNumber,
            BigDecimal amount) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Enter a valid amount");
        }

        if (senderNumber.equals(receiverNumber)) {
            throw new IllegalArgumentException(
                    "Cannot transfer to the same account");
        }

        BankAccount sender = accountRepository
                .findByAccountNumber(senderNumber)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Sender account not found"));

        BankAccount receiver = accountRepository
                .findByAccountNumber(receiverNumber)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Receiver account not found"));

        if (!"ACTIVE".equals(sender.getStatus())
                || !"ACTIVE".equals(receiver.getStatus())) {
            throw new IllegalArgumentException(
                    "Both accounts must be active");
        }

        if (sender.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient balance");
        }

        sender.setBalance(sender.getBalance().subtract(amount));
        receiver.setBalance(receiver.getBalance().add(amount));

        accountRepository.save(sender);
        accountRepository.save(receiver);

        Transaction transaction = new Transaction();
        transaction.setSenderAccount(sender);
        transaction.setReceiverAccount(receiver);
        transaction.setAmount(amount);
        transaction.setTransactionType("TRANSFER");
        transaction.setStatus("SUCCESS");
        transaction.setReferenceNumber(UUID.randomUUID().toString());

        return transactionRepository.save(transaction);
    }

    // Money Deposit
    @Transactional
    public Transaction deposit(
            String accountNumber,
            BigDecimal amount) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Enter a valid deposit amount");
        }

        BankAccount account = accountRepository
                .findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Account not found"));

        if (!"ACTIVE".equals(account.getStatus())) {
            throw new IllegalArgumentException("Account is not active");
        }

        account.setBalance(account.getBalance().add(amount));
        accountRepository.save(account);

        Transaction transaction = new Transaction();
        transaction.setSenderAccount(account);
        transaction.setReceiverAccount(account);
        transaction.setAmount(amount);
        transaction.setTransactionType("DEPOSIT");
        transaction.setStatus("SUCCESS");
        transaction.setReferenceNumber(UUID.randomUUID().toString());

        return transactionRepository.save(transaction);
    }

    // Money Withdrawal
    @Transactional
    public Transaction withdraw(
            String accountNumber,
            BigDecimal amount) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Enter a valid withdrawal amount");
        }

        BankAccount account = accountRepository
                .findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Account not found"));

        if (!"ACTIVE".equals(account.getStatus())) {
            throw new IllegalArgumentException("Account is not active");
        }

        if (account.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient balance");
        }

        account.setBalance(account.getBalance().subtract(amount));
        accountRepository.save(account);

        Transaction transaction = new Transaction();
        transaction.setSenderAccount(account);
        transaction.setReceiverAccount(account);
        transaction.setAmount(amount);
        transaction.setTransactionType("WITHDRAWAL");
        transaction.setStatus("SUCCESS");
        transaction.setReferenceNumber(UUID.randomUUID().toString());

        return transactionRepository.save(transaction);
    }

    // Transaction History
    public List<Transaction> getTransactionHistory(String accountNumber) {

        return transactionRepository
                .findBySenderAccount_AccountNumberOrReceiverAccount_AccountNumberOrderByCreatedAtDesc(
                        accountNumber, accountNumber);
    }
}
