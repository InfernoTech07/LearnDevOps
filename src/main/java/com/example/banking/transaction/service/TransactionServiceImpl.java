package com.example.banking.transaction.service;

import com.example.banking.transaction.dto.TransactionResponse;
import com.example.banking.transaction.entity.BankTransaction;
import com.example.banking.transaction.repository.TransactionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;

    public TransactionServiceImpl(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Override
    public List<TransactionResponse> getTransactionsByAccountId(Long accountId) {

        List<BankTransaction> transactions =
                transactionRepository.findByAccountIdOrderByCreatedAtDesc(accountId);

        List<TransactionResponse> responses = new ArrayList<>();

        for (BankTransaction transaction : transactions) {
            responses.add(convertToResponse(transaction));
        }

        return responses;
    }

    @Override
    public List<TransactionResponse> getTransactionsByPaymentId(Long paymentId) {

        List<BankTransaction> transactions =
                transactionRepository.findByPaymentId(paymentId);

        List<TransactionResponse> responses = new ArrayList<>();

        for (BankTransaction transaction : transactions) {
            responses.add(convertToResponse(transaction));
        }

        return responses;
    }

    private TransactionResponse convertToResponse(BankTransaction transaction) {

        TransactionResponse response = new TransactionResponse();

        response.setId(transaction.getId());
        response.setAccountId(transaction.getAccount().getId());
        response.setPaymentId(transaction.getPayment().getId());
        response.setTransactionReference(
                transaction.getPayment().getTransactionReference());
        response.setTransactionType(transaction.getTransactionType());
        response.setAmount(transaction.getAmount());
        response.setBalanceAfter(transaction.getBalanceAfter());
        response.setStatus(transaction.getStatus());
        response.setDescription(transaction.getDescription());
        response.setCreatedAt(transaction.getCreatedAt());

        return response;
    }
}

