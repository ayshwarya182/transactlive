
package com.transactive.service;

import com.transactive.entity.Transaction;
import com.transactive.repository.TransactionRepository;

import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class ReceiptService {

    private final TransactionRepository transactionRepository;

    public ReceiptService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public Map<String, Object> generateReceipt(Long transactionId) {

        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Transaction not found"));

        Map<String, Object> receipt = new LinkedHashMap<>();

        receipt.put("transactionId", transaction.getId());
        receipt.put("referenceNumber", transaction.getReferenceNumber());
        receipt.put("transactionType", transaction.getTransactionType());

        receipt.put("senderAccount",
                transaction.getSenderAccount() != null
                        ? transaction.getSenderAccount().getAccountNumber()
                        : "N/A");

        receipt.put("receiverAccount",
                transaction.getReceiverAccount() != null
                        ? transaction.getReceiverAccount().getAccountNumber()
                        : "N/A");

        receipt.put("amount", transaction.getAmount());
        receipt.put("date", transaction.getCreatedAt());
        receipt.put("status", transaction.getStatus());

        return receipt;
    }
}
