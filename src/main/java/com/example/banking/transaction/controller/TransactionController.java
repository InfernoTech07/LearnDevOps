package com.example.banking.transaction.controller;

import com.example.banking.transaction.dto.TransactionResponse;
import com.example.banking.transaction.service.TransactionService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    // Get all transactions of an account
    @GetMapping("/account/{accountId}")
    public ResponseEntity<List<TransactionResponse>> getTransactionsByAccountId(
            @PathVariable Long accountId) {

        List<TransactionResponse> transactions =
                transactionService.getTransactionsByAccountId(accountId);

        return ResponseEntity.ok(transactions);
    }

    // Get transactions related to a payment
    @GetMapping("/payment/{paymentId}")
    public ResponseEntity<List<TransactionResponse>> getTransactionsByPaymentId(
            @PathVariable Long paymentId) {

        List<TransactionResponse> transactions =
                transactionService.getTransactionsByPaymentId(paymentId);

        return ResponseEntity.ok(transactions);
    }
}

