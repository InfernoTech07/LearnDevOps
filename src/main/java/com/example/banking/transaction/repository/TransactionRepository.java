package com.example.banking.transaction.repository;


import com.example.banking.transaction.entity.BankTransaction;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransactionRepository extends JpaRepository<BankTransaction, Long> {

    // Find all transactions for an account
    List<BankTransaction> findByAccountIdOrderByCreatedAtDesc(
            Long accountId);

    // Find debit transactions
    List<BankTransaction> findByAccountIdAndTransactionType(
            Long accountId, String transactionType);

    // Find transactions related to a payment
    List<BankTransaction> findByPaymentId(Long paymentId);
}

