
package com.transactive.service;

import com.transactive.entity.BankAccount;
import com.transactive.entity.Transaction;
import com.transactive.repository.BankAccountRepository;
import com.transactive.repository.TransactionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class UpiPaymentService {

    private final BankAccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public UpiPaymentService(
            BankAccountRepository accountRepository,
            TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public Transaction makePayment(
            String senderAccountNumber,
            String receiverUpiId,
            BigDecimal amount) {

        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Enter a valid amount");
        }

        BankAccount sender = accountRepository
                .findByAccountNumber(senderAccountNumber)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Sender account not found"));

        BankAccount receiver = accountRepository
                .findByUpiId(receiverUpiId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Receiver UPI ID not found"));

        if (sender.getAccountNumber().equals(receiver.getAccountNumber())) {
            throw new IllegalArgumentException(
                    "Cannot pay to your own account");
        }

        if (!"ACTIVE".equals(sender.getStatus()) ||
                !"ACTIVE".equals(receiver.getStatus())) {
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
        transaction.setTransactionType("UPI_PAYMENT");
        transaction.setStatus("SUCCESS");
        transaction.setReferenceNumber(UUID.randomUUID().toString());

        return transactionRepository.save(transaction);
    }
}
